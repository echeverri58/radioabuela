package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.model.RadioAlarm
import com.example.model.RadioStation
import com.example.receiver.AlarmReceiver
import java.util.Calendar

class RadioAlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(alarm: RadioAlarm) {
        if (!alarm.isEnabled) {
            cancelAlarm(alarm)
            return
        }

        val triggerTime = calculateNextTriggerTime(alarm.hour, alarm.minute, alarm.daysOfWeek)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarm.id)
            putExtra(AlarmReceiver.EXTRA_ALARM_LABEL, alarm.label)
            putExtra(AlarmReceiver.EXTRA_STATION_ID, alarm.stationId)
            putExtra(AlarmReceiver.EXTRA_STATION_NAME, alarm.stationName)
            putExtra(AlarmReceiver.EXTRA_STATION_URL, alarm.streamUrl)
            putExtra(AlarmReceiver.EXTRA_AUTO_OFF_MINUTES, alarm.autoOffMinutes)
            putExtra(AlarmReceiver.EXTRA_WAKE_SCREEN, alarm.wakeScreen)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = Intent(context, MainActivity::class.java)
        val showPendingIntent = PendingIntent.getActivity(
            context,
            alarm.id.hashCode() + 1,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val clockInfo = AlarmManager.AlarmClockInfo(triggerTime, showPendingIntent)
        alarmManager.setAlarmClock(clockInfo, pendingIntent)
    }

    fun cancelAlarm(alarm: RadioAlarm) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun scheduleTestAlarm(delaySeconds: Int, station: RadioStation, autoOffMinutes: Int) {
        val triggerTime = System.currentTimeMillis() + (delaySeconds * 1000L)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, "test_alarm_${System.currentTimeMillis()}")
            putExtra(AlarmReceiver.EXTRA_ALARM_LABEL, "Prueba de Alarma (10s)")
            putExtra(AlarmReceiver.EXTRA_STATION_ID, station.id)
            putExtra(AlarmReceiver.EXTRA_STATION_NAME, station.name)
            putExtra(AlarmReceiver.EXTRA_STATION_URL, station.streamUrl)
            putExtra(AlarmReceiver.EXTRA_AUTO_OFF_MINUTES, autoOffMinutes)
            putExtra(AlarmReceiver.EXTRA_WAKE_SCREEN, true)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            99999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = Intent(context, MainActivity::class.java)
        val showPendingIntent = PendingIntent.getActivity(
            context,
            99998,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val clockInfo = AlarmManager.AlarmClockInfo(triggerTime, showPendingIntent)
        alarmManager.setAlarmClock(clockInfo, pendingIntent)
    }

    private fun calculateNextTriggerTime(hour: Int, minute: Int, daysOfWeek: Set<Int>): Long {
        val now = Calendar.getInstance()
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (daysOfWeek.isEmpty()) {
            // Run once: if time passed today, schedule tomorrow
            if (calendar.before(now)) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            return calendar.timeInMillis
        }

        // Days mapping: 1=Monday, 2=Tuesday, ..., 7=Sunday
        // Java Calendar: Calendar.SUNDAY=1, Calendar.MONDAY=2, ..., Calendar.SATURDAY=7
        fun calendarDayToAppDay(calDay: Int): Int {
            return when (calDay) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                Calendar.SUNDAY -> 7
                else -> 1
            }
        }

        for (i in 0..7) {
            val checkCal = Calendar.getInstance().apply {
                timeInMillis = calendar.timeInMillis
                add(Calendar.DAY_OF_YEAR, i)
            }
            val appDay = calendarDayToAppDay(checkCal.get(Calendar.DAY_OF_WEEK))
            if (daysOfWeek.contains(appDay)) {
                if (checkCal.after(now)) {
                    return checkCal.timeInMillis
                }
            }
        }

        // Fallback: 24h later
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        return calendar.timeInMillis
    }
}
