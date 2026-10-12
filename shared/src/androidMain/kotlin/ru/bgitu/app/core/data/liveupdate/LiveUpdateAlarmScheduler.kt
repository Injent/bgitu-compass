package ru.bgitu.app.core.data.liveupdate

import android.app.AlarmManager
import android.app.PendingIntent
import androidx.core.app.AlarmManagerCompat

interface LiveUpdateAlarmScheduler {
    fun canSchedule(alarmManager: AlarmManager): Boolean
    fun schedule(alarmManager: AlarmManager, triggerAtMillis: Long, operation: PendingIntent)
}

class ExactLiveUpdateAlarmScheduler : LiveUpdateAlarmScheduler {
    override fun canSchedule(alarmManager: AlarmManager) =
        AlarmManagerCompat.canScheduleExactAlarms(alarmManager)

    override fun schedule(alarmManager: AlarmManager, triggerAtMillis: Long, operation: PendingIntent) {
        AlarmManagerCompat.setExactAndAllowWhileIdle(
            alarmManager, AlarmManager.RTC, triggerAtMillis, operation
        )
    }
}
