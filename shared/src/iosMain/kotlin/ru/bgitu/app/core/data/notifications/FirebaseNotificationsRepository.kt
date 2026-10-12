package ru.bgitu.app.core.data.notifications
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.*
import ru.bgitu.app.core.datastore.SettingsRepository
import ru.bgitu.app.core.datastore.model.*
import ru.bgitu.app.core.model.*

actual class FirebaseNotificationsRepository(
    dataStore: DataStore<UserPrefs>, private val settingsRepository: SettingsRepository
) {
    actual val subscribedTopics: Flow<Set<SubscribeTopic>> = flowOf(emptySet())
    actual val isNotificationsEnabled = MutableStateFlow(false)
    actual val cachedNews: Flow<List<News>> = dataStore.data.map { it.cachedNews.map { news -> news.toExternalModel() } }
    actual suspend fun markAsRead(notificationId: Int) = settingsRepository.markAsRead(notificationId)
    actual suspend fun markAllAsRead() = settingsRepository.markAllAsRead()
    actual fun enableNotifications() = Unit
    actual fun disableNotifications() = Unit
    actual suspend fun subscribeToTopic(topic: SubscribeTopic): Boolean = false
    actual suspend fun unsubscribeFromTopic(topic: SubscribeTopic): Boolean = false
}
