package ru.bgitu.app.core.data.notifications

import android.content.Context
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkerParameters
import androidx.work.hasKeyWithValueOfType
import androidx.work.workDataOf
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import ru.bgitu.app.core.datastore.SettingsRepository
import ru.bgitu.app.core.datastore.model.CachedInAppNotification
import ru.bgitu.app.core.model.SubscribeTopic
import java.io.IOException
import kotlin.time.Instant

class FirebasePushWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params), KoinComponent {

    override suspend fun doWork(): Result {
        if (!inputData.hasKeyWithValueOfType<Int>(ID)) return Result.failure()
        val postedAt = inputData.getString(POSTED_AT)?.let(Instant::parseOrNull) ?: return Result.failure()
        val notification = CachedInAppNotification(
            id = inputData.getInt(ID, 0),
            title = inputData.getString(TITLE).orEmpty(),
            body = inputData.getString(BODY).orEmpty(),
            read = false,
            postedAt = postedAt
        )

        try {
            get<SettingsRepository>().cacheNotifications(listOf(notification))
        } catch (error: IOException) {
            Log.w("FirebasePushWorker", "Could not save notification", error)
            return Result.retry()
        }

        val notificationManager = NotificationManagerCompat.from(applicationContext)
        if (notificationManager.areNotificationsEnabled()) {
            val notificationType = inputData.getString(TYPE)
            val topic = SubscribeTopic.entries.firstOrNull { it.name == notificationType }
                ?: SubscribeTopic.BROADCAST
            notificationManager.notify(
                notification.id,
                AppNotifications.basicPushNotification(topic, notification.title, notification.body)
            )
        }
        return Result.success()
    }

    companion object {
        private const val ID = "id"
        private const val TITLE = "title"
        private const val BODY = "body"
        private const val POSTED_AT = "postedAt"
        private const val TYPE = "notificationType"

        fun request(
            notification: CachedInAppNotification,
            notificationType: String?,
            expedited: Boolean
        ): OneTimeWorkRequest = OneTimeWorkRequestBuilder<FirebasePushWorker>()
            .setInputData(
                workDataOf(
                    ID to notification.id,
                    TITLE to notification.title,
                    BODY to notification.body,
                    POSTED_AT to notification.postedAt.toString(),
                    TYPE to notificationType
                )
            )
            .apply {
                if (expedited) setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            }
            .build()
    }
}
