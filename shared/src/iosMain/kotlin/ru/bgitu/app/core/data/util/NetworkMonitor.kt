package ru.bgitu.app.core.data.util
import dev.jordond.connectivity.Connectivity
import kotlinx.coroutines.flow.*
actual class NetworkMonitor {
    private val connectivity = Connectivity { autoStart = true }
    actual val isOnline: Flow<Boolean> = connectivity.statusUpdates.map { it is Connectivity.Status.Connected }.distinctUntilChanged()
}
