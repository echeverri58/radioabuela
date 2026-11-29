package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.alarm.RadioAlarmScheduler
import com.example.data.RadioPreferencesRepository
import com.example.model.RadioStation
import com.example.service.RadioPlaybackController
import com.example.ui.alarm.AlarmWakeActivity

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        @Suppress("DEPRECATION")
        val wakeLock = powerManager?.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
            "RadioAlarma:AlarmReceiverWakeLock"
        ) ?: powerManager?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "RadioAlarma:AlarmReceiverWakeLock"
        )
        wakeLock?.acquire(60000L) // 1 minute

        val alarmId = intent?.getStringExtra(EXTRA_ALARM_ID) ?: ""
        val alarmLabel = intent?.getStringExtra(EXTRA_ALARM_LABEL) ?: "Alarma de Radio"
        val stationId = intent?.getStringExtra(EXTRA_STATION_ID) ?: ""
        val stationName = intent?.getStringExtra(EXTRA_STATION_NAME) ?: RadioStation.RADIO_AUTENTICA_MEDELLIN.name
        val stationUrl = intent?.getStringExtra(EXTRA_STATION_URL) ?: RadioStation.RADIO_AUTENTICA_MEDELLIN.streamUrl
        val autoOffMinutes = intent?.getIntExtra(EXTRA_AUTO_OFF_MINUTES, 60) ?: 60
        val wakeScreen = intent?.getBooleanExtra(EXTRA_WAKE_SCREEN, true) ?: true

        val station = RadioStation(
            id = stationId,
            name = stationName,
            streamUrl = stationUrl,
            city = "Alarma Programada"
        )

        // Start radio playback with auto-off timer
        RadioPlaybackController.playStation(context, station, autoOffMinutes)

        // Ensure alarm notification channel exists
        createAlarmNotificationChannel(context)

        // Prepare wake intent
        val wakeIntent = Intent(context, AlarmWakeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            putExtra(AlarmWakeActivity.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmWakeActivity.EXTRA_ALARM_LABEL, alarmLabel)
            putExtra(AlarmWakeActivity.EXTRA_STATION_NAME, stationName)
            putExtra(AlarmWakeActivity.EXTRA_AUTO_OFF_MINUTES, autoOffMinutes)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            alarmId.hashCode() + 200,
            wakeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Post high-priority full-screen alarm notification (wakes up lock screen on Android 10-16)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val autoOffDesc = if (autoOffMinutes > 0) " (Se apagará en $autoOffMinutes min)" else ""
        val notification = NotificationCompat.Builder(context, ALARM_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("⏰ $alarmLabel")
            .setContentText("Sintonizando $stationName$autoOffDesc")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true)
            .build()

        nm.notify(ALARM_NOTIFICATION_ID, notification)

        // Also directly launch the Activity if wakeScreen is enabled
        if (wakeScreen) {
            try {
                context.startActivity(wakeIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Reschedule recurring alarm if needed
        val prefs = RadioPreferencesRepository(context)
        val alarm = prefs.getAlarmById(alarmId)
        if (alarm != null) {
            if (alarm.daysOfWeek.isNotEmpty()) {
                val scheduler = RadioAlarmScheduler(context)
                scheduler.scheduleAlarm(alarm)
            } else {
                // One-time alarm: disable after firing
                prefs.addOrUpdateAlarm(alarm.copy(isEnabled = false))
            }
        }
    }

    private fun createAlarmNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ALARM_CHANNEL_ID,
                "Alarmas de Radio",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Dispara y muestra la alarma de radio sobre la pantalla bloqueada"
                setBypassDnd(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                enableVibration(true)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ALARM_CHANNEL_ID = "radio_alarm_wake_channel"
        const val ALARM_NOTIFICATION_ID = 2002

        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_ALARM_LABEL = "extra_alarm_label"
        const val EXTRA_STATION_ID = "extra_station_id"
        const val EXTRA_STATION_NAME = "extra_station_name"
        const val EXTRA_STATION_URL = "extra_station_url"
        const val EXTRA_AUTO_OFF_MINUTES = "extra_auto_off_minutes"
        const val EXTRA_WAKE_SCREEN = "extra_wake_screen"
    }
}
