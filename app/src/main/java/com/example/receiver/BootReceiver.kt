package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.alarm.RadioAlarmScheduler
import com.example.data.RadioPreferencesRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = RadioPreferencesRepository(context)
            val scheduler = RadioAlarmScheduler(context)
            val alarms = prefs.getAlarms()
            for (alarm in alarms) {
                if (alarm.isEnabled) {
                    scheduler.scheduleAlarm(alarm)
                }
            }
        }
    }
}
