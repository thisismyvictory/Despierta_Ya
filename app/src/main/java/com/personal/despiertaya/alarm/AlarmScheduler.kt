package com.personal.despiertaya.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.personal.despiertaya.MainActivity
import com.personal.despiertaya.data.model.AlarmEntity
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.max

object AlarmScheduler {
    const val EXTRA_ALARM_ID = "extra_alarm_id"

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun computeNextTriggerMillis(
        alarm: AlarmEntity,
        now: LocalDateTime = LocalDateTime.now()
    ): Long {
        val zone = ZoneId.systemDefault()
        if (!alarm.isRepeating()) {
            var candidate = now.withHour(alarm.hour).withMinute(alarm.minute).withSecond(0).withNano(0)
            if (!candidate.isAfter(now)) {
                candidate = candidate.plusDays(1)
            }
            return candidate.atZone(zone).toInstant().toEpochMilli()
        }

        for (offsetDays in 0..7) {
            val candidate = now.plusDays(offsetDays.toLong())
                .withHour(alarm.hour)
                .withMinute(alarm.minute)
                .withSecond(0)
                .withNano(0)
            if (alarm.isDaySelected(candidate.dayOfWeek) && candidate.isAfter(now)) {
                return candidate.atZone(zone).toInstant().toEpochMilli()
            }
        }

        // Fallback (should not happen if daysOfWeekMask != 0)
        return now.plusDays(1).withHour(alarm.hour).withMinute(alarm.minute)
            .withSecond(0).withNano(0).atZone(zone).toInstant().toEpochMilli()
    }

    fun formatTimeUntil(triggerMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMinutes = max(0L, (triggerMillis - nowMillis) / 60_000L)
        if (diffMinutes < 1L) return "Suena en menos de 1 min"
        val days = diffMinutes / (60 * 24)
        val hours = (diffMinutes % (60 * 24)) / 60
        val mins = diffMinutes % 60
        return buildString {
            append("Suena en ")
            if (days > 0) append("$days d ")
            if (hours > 0 || days > 0) append("$hours h ")
            append("$mins min")
        }.trim()
    }

    fun formatTimeUntilDetailed(triggerMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMinutes = max(0L, (triggerMillis - nowMillis) / 60_000L)
        if (diffMinutes < 1L) return "Sonará en menos de 1 min."
        val days = diffMinutes / (60 * 24)
        val hours = (diffMinutes % (60 * 24)) / 60
        val mins = diffMinutes % 60
        return buildString {
            append("Sonará en ")
            if (days > 0) {
                append(if (days == 1L) "1 día " else "$days días ")
            }
            if (hours > 0 || days > 0) {
                append("$hours hr. ")
            }
            append("$mins min.")
        }.trim()
    }

    fun schedule(context: Context, alarm: AlarmEntity) {
        if (!alarm.isEnabled) {
            cancel(context, alarm.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (!canScheduleExactAlarms(context)) {
            return
        }

        val triggerAtMillis = computeNextTriggerMillis(alarm)
        val operationIntent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarm.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.toInt(),
            operationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showAppIntent = Intent(context, MainActivity::class.java)
        val showPendingIntent = PendingIntent.getActivity(
            context,
            alarm.id.toInt(),
            showAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent)
        alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
    }

    fun cancel(context: Context, alarmId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val operationIntent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            operationIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun rescheduleAllEnabled(context: Context, alarms: List<AlarmEntity>) {
        alarms.forEach { alarm ->
            if (alarm.isEnabled) {
                schedule(context, alarm)
            } else {
                cancel(context, alarm.id)
            }
        }
    }
}
