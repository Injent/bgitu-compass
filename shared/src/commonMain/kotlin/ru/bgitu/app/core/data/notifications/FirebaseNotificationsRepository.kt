@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package ru.bgitu.app.core.data.notifications

expect class FirebaseNotificationsRepository {
    val subscribedTopics: kotlinx.coroutines.flow.Flow<Set<ru.bgitu.app.core.model.SubscribeTopic>>
    val isNotificationsEnabled: kotlinx.coroutines.flow.MutableStateFlow<Boolean>
    val cachedNews: kotlinx.coroutines.flow.Flow<List<ru.bgitu.app.core.model.News>>
    suspend fun markAsRead(notificationId: Int)
    suspend fun markAllAsRead()
    fun enableNotifications()
    fun disableNotifications()
    suspend fun subscribeToTopic(topic: ru.bgitu.app.core.model.SubscribeTopic): Boolean
    suspend fun unsubscribeFromTopic(topic: ru.bgitu.app.core.model.SubscribeTopic): Boolean
}
