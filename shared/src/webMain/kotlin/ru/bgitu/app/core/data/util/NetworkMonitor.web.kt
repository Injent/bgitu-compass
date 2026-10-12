package ru.bgitu.app.core.data.util

import kotlinx.browser.window
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

actual class NetworkMonitor {
    actual val isOnline: Flow<Boolean> = callbackFlow {
        val onOnline: (dynamic) -> Unit = { trySend(true) }
        val onOffline: (dynamic) -> Unit = { trySend(false) }

        trySend(window.navigator.onLine)

        window.addEventListener("online", onOnline)
        window.addEventListener("offline", onOffline)

        awaitClose {
            window.removeEventListener("online", onOnline)
            window.removeEventListener("offline", onOffline)
        }
    }.distinctUntilChanged()
}
