package ru.bgitu.app.feature.schedule.component

import androidx.compose.ui.text.intl.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class DurationFormattingTest {
    @Test
    fun formatsDurationBoundariesInBothLanguages() {
        val ru = Locale("ru")
        val en = Locale("en")
        assertEquals("0", formatDuration((-1).seconds, ru))
        assertEquals("0", formatDuration(999.milliseconds, en))
        assertEquals("59 с", formatDuration(59.seconds, ru))
        assertEquals("1m", formatDuration(60.seconds, en))
        assertEquals("1 ч 1 мин 1 с", formatDuration(3661.seconds, ru))
        assertEquals("1d", formatDuration(24.hours, en))
        assertEquals("2 д", formatDuration(2.days + 3.hours, ru))
        assertEquals("0s", formatStatusDuration((-1).seconds, en))
        assertEquals("1h 0s", formatStatusDuration(1.hours, en))
        assertEquals("1 ч 1 мин", formatStatusDuration(1.hours + 1.minutes + 59.seconds, ru))
    }
}
