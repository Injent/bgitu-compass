@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package ru.bgitu.app.core.data.util

expect class NetworkMonitor {
    val isOnline: kotlinx.coroutines.flow.Flow<Boolean>
}
