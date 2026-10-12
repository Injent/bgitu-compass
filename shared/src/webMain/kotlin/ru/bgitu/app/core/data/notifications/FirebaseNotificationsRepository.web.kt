package ru.bgitu.app.core.data.notifications

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import ru.bgitu.app.core.model.News
import ru.bgitu.app.core.model.SubscribeTopic

actual class FirebaseNotificationsRepository {
    actual val subscribedTopics: Flow<Set<SubscribeTopic>> = flowOf(emptySet())
    actual val isNotificationsEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    actual val cachedNews: Flow<List<News>> = flowOf(emptyList())

    actual suspend fun markAsRead(notificationId: Int) = Unit
    actual suspend fun markAllAsRead() = Unit
    actual fun enableNotifications() = Unit
    actual fun disableNotifications() = Unit
    actual suspend fun subscribeToTopic(topic: SubscribeTopic): Boolean = false
    actual suspend fun unsubscribeFromTopic(topic: SubscribeTopic): Boolean = false
}
