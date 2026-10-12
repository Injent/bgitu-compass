package ru.bgitu.app.core.data.util
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import platform.Foundation.*
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import kotlin.time.*

class IosTimeMonitor : TimeMonitor {
    private val reset = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override fun refresh() { reset.tryEmit(Unit) }
    override fun monitor(interval: (Instant) -> Duration): Flow<Instant> = flow {
        val center = NSNotificationCenter.defaultCenter
        val observers = listOf(NSSystemClockDidChangeNotification, NSSystemTimeZoneDidChangeNotification, UIApplicationDidBecomeActiveNotification).map {
            center.addObserverForName(it, null, NSOperationQueue.mainQueue) { refresh() }
        }
        try {
            while (currentCoroutineContext().isActive) {
                val now = Clock.System.now()
                emit(now)
                withTimeoutOrNull(interval(now)) { reset.first() }
            }
        } finally {
            observers.forEach { center.removeObserver(it) }
        }
    }
}
