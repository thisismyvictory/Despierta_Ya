package com.personal.despiertaya.ui.ringing

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.personal.despiertaya.alarm.AlarmForegroundService
import com.personal.despiertaya.alarm.AlarmScheduler
import com.personal.despiertaya.data.local.BarcodeSettings
import com.personal.despiertaya.data.model.AlarmEntity
import com.personal.despiertaya.data.model.ChallengeType
import com.personal.despiertaya.data.repository.AlarmRepository
import com.personal.despiertaya.ui.ringing.challenges.BarcodeChallengeView
import com.personal.despiertaya.ui.ringing.challenges.MathChallengeView
import com.personal.despiertaya.ui.ringing.challenges.MemoryChallengeView
import com.personal.despiertaya.ui.ringing.challenges.ShakeChallengeView
import com.personal.despiertaya.ui.theme.AccentPalette
import com.personal.despiertaya.ui.theme.CardBorder
import com.personal.despiertaya.ui.theme.CoralRed
import com.personal.despiertaya.ui.theme.DespiertaYaTheme
import com.personal.despiertaya.ui.theme.MidnightBg
import com.personal.despiertaya.ui.theme.MintGreen
import com.personal.despiertaya.ui.theme.SurfaceElevated
import com.personal.despiertaya.ui.theme.TabularTimeHero
import com.personal.despiertaya.ui.theme.TextPrimary
import com.personal.despiertaya.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class AlarmRingingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenFlags()

        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)

        setContent {
            val repo = remember { AlarmRepository(applicationContext) }
            val accentPalette by repo.accentPaletteFlow.collectAsState(initial = AccentPalette.Default)

            DespiertaYaTheme(accentColor = accentPalette.color) {
                AlarmRingingScreen(
                    alarmId = alarmId,
                    onPause10s = {
                        val pauseIntent = Intent(this, AlarmForegroundService::class.java).apply {
                            action = AlarmForegroundService.ACTION_PAUSE_10S
                        }
                        startService(pauseIntent)
                    },
                    onAllChallengesCompleted = {
                        val dismissIntent = Intent(this, AlarmForegroundService::class.java).apply {
                            action = AlarmForegroundService.ACTION_DISMISS
                        }
                        startService(dismissIntent)
                        finish()
                    }
                )
            }
        }
    }

    private fun configureLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}

@Composable
private fun AlarmRingingScreen(
    alarmId: Long,
    onPause10s: () -> Unit,
    onAllChallengesCompleted: () -> Unit
) {
    // Block the back button while alarm is active
    BackHandler(enabled = true) { }

    val context = androidx.compose.ui.platform.LocalContext.current
    var alarm by remember { mutableStateOf<AlarmEntity?>(null) }
    var barcodeSettings by remember { mutableStateOf(BarcodeSettings()) }
    var currentExercise by remember { mutableIntStateOf(1) }
    var currentTimeText by remember { mutableStateOf("") }

    val pauseSecondsRemaining by AlarmForegroundService.pauseSecondsRemaining.collectAsState()

    LaunchedEffect(alarmId) {
        val repo = AlarmRepository(context.applicationContext)
        alarm = repo.getAlarmById(alarmId) ?: AlarmEntity(
            hour = LocalTime.now().hour,
            minute = LocalTime.now().minute,
            label = "¡DespiertaYa!"
        )
        barcodeSettings = repo.getSavedBarcode()
    }

    LaunchedEffect(Unit) {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        while (true) {
            currentTimeText = LocalTime.now().format(formatter)
            delay(1000L)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "coralPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.70f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val activeAlarm = alarm ?: return
    val totalExercises = activeAlarm.repetitions.coerceIn(1, 5)

    fun onExerciseSolved() {
        if (currentExercise >= totalExercises) {
            onAllChallengesCompleted()
        } else {
            currentExercise++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBg)
    ) {
        // Pulsating Coral Red header glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CoralRed.copy(alpha = pulseAlpha),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CoralRed.copy(alpha = pulseAlpha.coerceAtLeast(0.35f)))
                    .border(1.dp, CoralRed, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "ALARMA ACTIVA",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = currentTimeText,
                style = TabularTimeHero,
                color = TextPrimary
            )

            if (activeAlarm.label.isNotBlank()) {
                Text(
                    text = activeAlarm.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            // Progress header
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ejercicio $currentExercise de $totalExercises",
                    style = MaterialTheme.typography.titleMedium,
                    color = MintGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (currentExercise - 1).toFloat() / totalExercises.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = SurfaceElevated
                )
            }

            // Active Challenge
            when (activeAlarm.challengeType) {
                ChallengeType.MATH -> {
                    MathChallengeView(
                        difficulty = activeAlarm.mathDifficulty,
                        exerciseIndex = currentExercise,
                        onSolved = ::onExerciseSolved
                    )
                }
                ChallengeType.MEMORY -> {
                    MemoryChallengeView(
                        exerciseIndex = currentExercise,
                        onSolved = ::onExerciseSolved
                    )
                }
                ChallengeType.SHAKE -> {
                    ShakeChallengeView(
                        exerciseIndex = currentExercise,
                        onSolved = ::onExerciseSolved
                    )
                }
                ChallengeType.BARCODE -> {
                    BarcodeChallengeView(
                        expectedBarcode = barcodeSettings.codeValue,
                        expectedLabel = barcodeSettings.label,
                        exerciseIndex = currentExercise,
                        onSolved = ::onExerciseSolved
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 10-second temporary pause button
            OutlinedButton(
                onClick = onPause10s,
                enabled = pauseSecondsRemaining == 0,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeOff,
                    contentDescription = null,
                    tint = if (pauseSecondsRemaining > 0) MintGreen else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = if (pauseSecondsRemaining > 0) {
                        "Sonido pausado: $pauseSecondsRemaining s"
                    } else {
                        "Pausar sonido 10 segundos mientras resuelvo"
                    },
                    color = if (pauseSecondsRemaining > 0) MintGreen else TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
