package ru.bgitu.app.core.data.profkom

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import ru.bgitu.app.core.datastore.AppDataStore
import ru.bgitu.app.core.datastore.model.UserPrefs
import ru.bgitu.app.core.network.service.CompassApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfkomRepositoryTest {
    @Test
    fun fetchesOnEveryRefreshAndPersistsForNextRepository() = runTest {
        val store = MemoryPrefsStore()
        var requests = 0
        val config = scheduleConfig()
        val client = HttpClient(MockEngine { request ->
            assertEquals("/profkom/config", request.url.encodedPath)
            requests++
            respond(Json.encodeToString(config), headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }) { install(ContentNegotiation) { json() } }
        try {
            val repository = ProfkomRepository(store, CompassApi(client))
            assertNull(repository.config.first())
            assertTrue(repository.refresh().isSuccess)
            assertEquals(config, store.data.value.profkomConfig)
            assertEquals(config, repository.config.first())
            val nextLaunch = ProfkomRepository(store, CompassApi(client))
            assertEquals(config, nextLaunch.config.first())
            assertTrue(nextLaunch.refresh().isSuccess)
            assertEquals(2, requests)
        } finally {
            client.close()
        }
    }

    @Test
    fun offlineRefreshKeepsCacheAndSettings() = runTest {
        val cached = scheduleConfig()
        val store = MemoryPrefsStore(UserPrefs(profkomConfig = cached, showMaterialAid = false))
        val client = HttpClient(MockEngine { error("Offline") })
        try {
            val repository = ProfkomRepository(store, CompassApi(client))
            assertEquals(cached, repository.config.first())
            assertTrue(repository.refresh().isFailure)
            assertEquals(cached, repository.config.first())
            assertEquals(false, store.data.value.showMaterialAid)
            assertIs<IllegalStateException>(repository.refreshError.value)
        } finally {
            client.close()
        }
    }

    @Test
    fun invalidResponseIsAnErrorAndDoesNotOverwriteCache() = runTest {
        val cached = scheduleConfig()
        val store = MemoryPrefsStore(UserPrefs(profkomConfig = cached))
        val client = HttpClient(MockEngine {
            respond(
                Json.encodeToString(cached.copy(schemaVersion = 99)),
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }) { install(ContentNegotiation) { json() } }
        try {
            val repository = ProfkomRepository(store, CompassApi(client))
            assertIs<IllegalArgumentException>(repository.refresh().exceptionOrNull())
            assertIs<IllegalArgumentException>(repository.refreshError.value)
            assertEquals(cached, repository.config.first())
        } finally {
            client.close()
        }
    }

    @Test
    fun cancellationIsPropagated() = runTest {
        val client = HttpClient(MockEngine { throw CancellationException("Cancelled") })
        try {
            val repository = ProfkomRepository(MemoryPrefsStore(), CompassApi(client))
            assertFailsWith<CancellationException> { repository.refresh() }
            assertNull(repository.refreshError.value)
        } finally {
            client.close()
        }
    }

    @Test
    fun preferenceIsEnabledForExistingUsersAndConfigSurvivesSerialization() {
        assertTrue(Json.decodeFromString<UserPrefs>("{}").showMaterialAid)
        val prefs = UserPrefs(profkomConfig = scheduleConfig(), showMaterialAid = false)
        assertEquals(prefs, Json.decodeFromString<UserPrefs>(Json.encodeToString(prefs)))
    }
}

private class MemoryPrefsStore(initial: UserPrefs = UserPrefs()) : AppDataStore<UserPrefs> {
    override val data = MutableStateFlow(initial)

    override suspend fun updateData(transform: suspend (UserPrefs) -> UserPrefs): UserPrefs {
        return transform(data.value).also { data.value = it }
    }
}
