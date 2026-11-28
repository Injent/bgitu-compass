package ru.bgitu.app.core.data.notifications

import android.os.Build
import androidx.work.WorkManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import ru.bgitu.app.core.datastore.model.CachedInAppNotification
import ru.bgitu.app.platform.AppLog
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Instant

class FirebasePushService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.data["title"] ?: message.notification?.title.orEmpty()
        val body = message.data["body"] ?: message.notification?.body.orEmpty()
        if (title.isBlank() && body.isBlank()) return

        val notification = CachedInAppNotification(
            id = message.data["id"]?.toIntOrNull() ?: message.messageId?.hashCode() ?: Random.nextInt(),
            title = title,
            body = body,
            read = false,
            postedAt = message.data["postedAt"]?.let(Instant::parseOrNull) ?: Clock.System.now()
        )
        WorkManager.getInstance(applicationContext).enqueue(
            FirebasePushWorker.request(
                notification = notification,
                notificationType = message.data["notificationType"],
                expedited = message.priority == RemoteMessage.PRIORITY_HIGH &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            )
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        AppLog.d("FirebasePushService", "FCM registration token: $token")
    }
}
