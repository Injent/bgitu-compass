package ru.bgitu.app.core.datastore.model

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertSame

class UserPrefsSerializerTest {
    @Test
    fun reportsInvalidSettingsAsCorruption() = runTest {
        for (json in listOf("", "{", """{"userGroups":42}""", """{"cachedNews":[{}]}""")) {
            val exception = assertFailsWith<CorruptionException> {
                UserPrefsSerializer.readFrom(json.byteInputStream())
            }
            assertIs<SerializationException>(exception.cause)
        }
    }

    @Test
    fun restoresAndPersistsDefaultsForCorruptedSettings() = runTest {
        val directory = Files.createTempDirectory("user-prefs-test").toFile()
        try {
            val file = directory.resolve("settings.json").apply { writeText("{") }
            val store = DataStoreFactory.create(
                serializer = UserPrefsSerializer,
                corruptionHandler = ReplaceFileCorruptionHandler { UserPrefs() },
                scope = backgroundScope,
                produceFile = { file }
            )

            assertEquals(UserPrefs(), store.data.first())
            assertEquals(UserPrefs(), file.inputStream().use { UserPrefsSerializer.readFrom(it) })
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun preservesReadFailures() = runTest {
        val failure = IOException("Unable to read settings")
        val input = object : InputStream() {
            override fun read(): Int = throw failure
        }

        assertSame(failure, assertFailsWith<IOException> { UserPrefsSerializer.readFrom(input) })
    }
}
