package ru.bgitu.app.core.data.liveupdate

import android.app.AlarmManager
import android.app.PendingIntent

class InExactLiveUpdateAlarmScheduler : LiveUpdateAlarmScheduler {
    override fun canSchedule(alarmManager: AlarmManager) = true

    override fun schedule(alarmManager: AlarmManager, triggerAtMillis: Long, operation: PendingIntent) {
        // Inexact delivery may be delayed by Android, including while idle.
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerAtMillis, operation)
    }
}
