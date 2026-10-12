package ru.bgitu.app.core.datastore.model

import androidx.datastore.core.Serializer
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

object UserPrefsSerializer : Serializer<UserPrefs> {

    private val format = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    override val defaultValue: UserPrefs = UserPrefs()

    override suspend fun readFrom(input: InputStream): UserPrefs {
        return format.decodeFromString(input.readBytes().decodeToString())
    }

    override suspend fun writeTo(
        t: UserPrefs,
        output: OutputStream
    ) {
        output.write(format.encodeToString(t).encodeToByteArray())
    }
}