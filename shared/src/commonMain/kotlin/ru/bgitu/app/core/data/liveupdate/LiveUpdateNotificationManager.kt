@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package ru.bgitu.app.core.data.liveupdate

expect class LiveUpdateNotificationManager {
    suspend fun enable(): Boolean
    suspend fun disable(forever: Boolean = true)
    suspend fun restart()
}
