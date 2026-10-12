package ru.bgitu.app.core.datastore

import kotlinx.browser.window
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import org.mobilenativefoundation.store.store5.*
import ru.bgitu.app.core.datastore.model.UserPrefs

actual interface AppDataStore<T> {
    actual val data: Flow<T>
    actual suspend fun updateData(transform: suspend (T) -> T): T
}

/** Store5 supplies the observable source of truth; browser storage survives page reloads. */
class BrowserDataStore : AppDataStore<UserPrefs> {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private fun read(): UserPrefs = window.localStorage.getItem(KEY)?.let {
        json.decodeFromString<UserPrefs>(it)
    } ?: UserPrefs()
    private val state = MutableStateFlow(read())
    private val mutex = Mutex()
    private val store = StoreBuilder.from(
        fetcher = Fetcher.of<Unit, UserPrefs> { read() },
        sourceOfTruth = SourceOfTruth.of<Unit, UserPrefs, UserPrefs>(
            reader = { state },
            writer = { _, value -> persist(value) },
        ),
    ).disableCache().build()

    override val data: Flow<UserPrefs> = store.stream(StoreReadRequest.cached(Unit, refresh = false))
        .mapNotNull { response ->
            when (response) {
                is StoreReadResponse.Data -> response.value
                is StoreReadResponse.Error.Exception -> throw response.error
                is StoreReadResponse.Error.Message -> error(response.message)
                else -> null
            }
        }.distinctUntilChanged()

    override suspend fun updateData(transform: suspend (UserPrefs) -> UserPrefs): UserPrefs = mutex.withLock {
        val updated = transform(state.value)
        persist(updated)
        updated
    }

    private fun persist(value: UserPrefs) {
        window.localStorage.setItem(KEY, json.encodeToString(value))
        state.value = value
    }
    private companion object { const val KEY = "compass.settings" }
}
