package ru.bgitu.app.core.data.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

class AndroidTimeMonitor(
    private val context: Context,
) : TimeMonitor {

    private val timeProvider: Clock = Clock.System

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val resetSignal = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val systemEventsFlow: Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
            }
        }
    }.shareIn(
        scope = coroutineScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        replay = 0
    )

    override fun monitor(interval: (Instant) -> Duration): Flow<Instant> {
        return flow {
            val combinedReset = merge(resetSignal, systemEventsFlow)
            while (currentCoroutineContext().isActive) {
                val now = timeProvider.now()
                emit(now)
                val nextDelay = interval(now)
                withTimeoutOrNull(nextDelay) { combinedReset.first() }
            }
        }.distinctUntilChanged()
    }

    override fun refresh() {
        resetSignal.tryEmit(Unit)
    }
}