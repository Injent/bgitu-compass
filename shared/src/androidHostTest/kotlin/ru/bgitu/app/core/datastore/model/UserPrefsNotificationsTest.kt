package ru.bgitu.app.core.datastore.model

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Instant

class UserPrefsNotificationsTest {
    @Test
    fun readsLegacyNotificationsAndDropsObsoleteFieldsOnWrite() = runTest {
        val input = """
            {
                "cachedNews": [{
                    "id": 42,
                    "source": "Compass",
                    "title": "Расписание",
                    "body": "https://compass.bgitu.ru",
                    "url": "https://compass.bgitu.ru/details",
                    "read": true,
                    "postedAt": "2026-11-10T12:00:00Z"
                }]
            }
        """.trimIndent()

        val prefs = UserPrefsSerializer.readFrom(input.byteInputStream())
        assertEquals(
            CachedInAppNotification(
                id = 42,
                title = "Расписание",
                body = "https://compass.bgitu.ru",
                read = true,
                postedAt = Instant.parse("2026-11-10T12:00:00Z")
            ),
            prefs.cachedNews.single()
        )

        val output = ByteArrayOutputStream()
        UserPrefsSerializer.writeTo(prefs, output)
        val saved = output.toByteArray().decodeToString()
        assertFalse("\"source\":" in saved)
        assertFalse("\"url\":" in saved)
    }
}
