package ru.bgitu.app.core.data.liveupdate

actual class LiveUpdateNotificationManager {
    actual suspend fun enable(): Boolean = false
    actual suspend fun disable(forever: Boolean) = Unit
    actual suspend fun restart() = Unit
}
