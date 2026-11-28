package ru.bgitu.app.core.data.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import ru.bgitu.app.MainActivity
import ru.bgitu.app.R
import ru.bgitu.app.core.model.SubscribeTopic

const val CHANNEL_GENERAL_ID = "general"
const val CHANNEL_LIVE_UPDATE_ID = "pinned_schedule_channel"
internal const val NOTIFICATIONS_DEEP_LINK = "app://notifications"

object AppNotifications : KoinComponent {

    fun basicPushNotification(
        topic: SubscribeTopic,
        title: String,
        body: String
    ): Notification {
        val context = get<Context>()
        createGeneralChannel(context)

        return NotificationCompat.Builder(context, CHANNEL_GENERAL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(
                when (topic) {
                    SubscribeTopic.BROADCAST,
                    SubscribeTopic.SCHEDULE_CHANGE -> NotificationCompat.PRIORITY_DEFAULT
                    SubscribeTopic.SEVERE -> NotificationCompat.PRIORITY_HIGH
                }
            )
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(
                        Intent.ACTION_VIEW,
                        NOTIFICATIONS_DEEP_LINK.toUri(),
                        context,
                        MainActivity::class.java
                    ).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setContentTitle(title)
            .setContentText(body)
            .build()
    }

    private fun createGeneralChannel(context: Context) {
        val channel = NotificationChannelCompat.Builder(
            CHANNEL_GENERAL_ID,
            NotificationManager.IMPORTANCE_HIGH
        )
            .setName(context.getString(R.string.core_data_channel_general))
            .setShowBadge(true)
            .setLightsEnabled(true)
            .build()

        NotificationManagerCompat.from(context).createNotificationChannel(channel)
    }
}
