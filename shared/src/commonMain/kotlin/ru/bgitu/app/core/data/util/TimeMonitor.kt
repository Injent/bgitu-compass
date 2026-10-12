package ru.bgitu.app.core.data.util
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration
import kotlin.time.Instant

interface TimeMonitor {

    fun monitor(interval: (Instant) -> Duration): Flow<Instant>

    fun refresh()
}

