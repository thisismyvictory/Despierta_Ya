package com.personal.despiertaya.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.personal.despiertaya.R
import com.personal.despiertaya.data.model.AlarmEntity
import com.personal.despiertaya.data.repository.AlarmRepository
import com.personal.despiertaya.ui.ringing.AlarmRingingActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlarmForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var pauseJob: Job? = null
    private var shouldVibrate: Boolean = true
    private var currentAlarmId: Long = -1L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                if (alarmId != -1L) {
                    startAlarm(alarmId)
                }
            }
            ACTION_PAUSE_10S -> pauseSoundTemporarily()
            ACTION_DISMISS -> dismissAlarm()
        }
        return START_NOT_STICKY
    }

    private fun startAlarm(alarmId: Long) {
        currentAlarmId = alarmId
        createNotificationChannel()

        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            alarmId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("¡Alarma activa! Completa el reto para apagarla")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        // Launch full-screen activity directly as well
        runCatching { startActivity(fullScreenIntent) }

        serviceScope.launch(Dispatchers.IO) {
            val repo = AlarmRepository(applicationContext)
            val alarm = repo.getAlarmById(alarmId)
            if (alarm != null) {
                if (!alarm.isRepeating()) {
                    repo.setAlarmEnabled(alarm.id, false)
                } else {
                    AlarmScheduler.schedule(applicationContext, alarm)
                }
                shouldVibrate = alarm.vibrate
                launch(Dispatchers.Main) {
                    startAudioAndVibration(alarm)
                }
            } else {
                shouldVibrate = true
                launch(Dispatchers.Main) {
                    startAudioAndVibration(null)
                }
            }
        }
    }

    private fun startAudioAndVibration(alarm: AlarmEntity?) {
        stopAudioAndVibration()
        _pauseSecondsRemaining.value = 0

        val alarmUri: Uri = alarm?.ringtoneUri?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        runCatching {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(applicationContext, alarmUri)
                isLooping = true
                prepare()
                setVolume(1.0f, 1.0f)
                start()
            }
        }

        if (shouldVibrate) {
            startVibration()
        }
    }

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val pattern = longArrayOf(0, 600, 350, 600, 350)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    private fun pauseSoundTemporarily() {
        if (pauseJob?.isActive == true) return
        mediaPlayer?.setVolume(0f, 0f)
        vibrator?.cancel()

        pauseJob = serviceScope.launch {
            for (sec in 10 downTo 1) {
                _pauseSecondsRemaining.value = sec
                delay(1000L)
            }
            _pauseSecondsRemaining.value = 0
            mediaPlayer?.setVolume(1.0f, 1.0f)
            if (shouldVibrate) {
                startVibration()
            }
        }
    }

    private fun dismissAlarm() {
        pauseJob?.cancel()
        pauseJob = null
        _pauseSecondsRemaining.value = 0
        stopAudioAndVibration()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopAudioAndVibration() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
        vibrator?.cancel()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarmas activas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificación de pantalla completa cuando suena una alarma"
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        pauseJob?.cancel()
        _pauseSecondsRemaining.value = 0
        stopAudioAndVibration()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "despiertaya_alarm_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.personal.despiertaya.ACTION_START_ALARM"
        const val ACTION_PAUSE_10S = "com.personal.despiertaya.ACTION_PAUSE_10S"
        const val ACTION_DISMISS = "com.personal.despiertaya.ACTION_DISMISS_ALARM"

        private val _pauseSecondsRemaining = MutableStateFlow(0)
        val pauseSecondsRemaining: StateFlow<Int> = _pauseSecondsRemaining.asStateFlow()
    }
}
