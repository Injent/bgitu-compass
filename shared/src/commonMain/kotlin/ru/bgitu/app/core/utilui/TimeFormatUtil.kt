package ru.bgitu.app.core.utilui
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.pluralStringResource
import ru.bgitu.app.resources.*
import kotlin.time.Instant
@Composable fun Instant.formatTimePassed(from: Instant): String {
    val duration = from - this
    return when {
        duration.inWholeSeconds < 60 -> stringResource(Res.string.time_now)
        duration.inWholeMinutes < 60 -> pluralStringResource(Res.plurals.minutes_ago, duration.inWholeMinutes.toInt(), duration.inWholeMinutes)
        duration.inWholeHours < 24 -> pluralStringResource(Res.plurals.hours_ago, duration.inWholeHours.toInt(), duration.inWholeHours)
        else -> pluralStringResource(Res.plurals.days_ago, duration.inWholeDays.toInt(), duration.inWholeDays)
    }
}
