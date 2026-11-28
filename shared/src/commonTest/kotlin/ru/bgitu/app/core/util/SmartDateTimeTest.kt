package ru.bgitu.app.core.util

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class SmartDateTimeTest {
    @Test
    fun formatsAllDateRangesInRussianAndEnglish() {
        val now = Instant.parse("2026-11-28T12:00:00Z")
        val examples = listOf(
            Triple("2026-11-28T00:05:00Z", "сегодня 00:05", "today 00:05"),
            Triple("2026-11-27T09:07:00Z", "вчера 09:07", "yesterday 09:07"),
            Triple("2026-11-26T18:30:00Z", "чт 18:30", "Thu 18:30"),
            Triple("2026-10-23T12:00:00Z", "23 окт", "23 Oct"),
            Triple("2025-01-08T12:00:00Z", "янв 2025", "Jan 2025")
        )

        examples.forEach { (timestamp, russian, english) ->
            val instant = Instant.parse(timestamp)
            assertEquals(russian, instant.formatSmartDateTime(Locale("ru"), now, TimeZone.UTC))
            assertEquals(english, instant.formatSmartDateTime(Locale("en"), now, TimeZone.UTC))
        }
    }

    @Test
    fun usesCalendarDaysAndMondayWeekBoundaryInLocalTimeZone() {
        val now = Instant.parse("2026-11-29T22:00:00Z")
        val zone = TimeZone.of("Europe/Moscow")
        val locale = Locale("ru")
        assertEquals(
            "сегодня 00:00",
            Instant.parse("2026-11-29T21:00:00Z").formatSmartDateTime(locale, now, zone)
        )
        assertEquals(
            "вчера 23:59",
            Instant.parse("2026-11-29T20:59:00Z").formatSmartDateTime(locale, now, zone)
        )
        assertEquals(
            "28 ноя",
            Instant.parse("2026-11-28T12:00:00Z").formatSmartDateTime(locale, now, zone)
        )
    }

    @Test
    fun keepsYesterdayAcrossYearBoundaryAndIncludesYearForOlderDates() {
        val now = Instant.parse("2026-01-01T12:00:00Z")
        val locale = Locale("ru")
        assertEquals(
            "вчера 23:59",
            Instant.parse("2025-12-31T23:59:00Z").formatSmartDateTime(locale, now, TimeZone.UTC)
        )
        assertEquals(
            "дек 2025",
            Instant.parse("2025-12-30T12:00:00Z").formatSmartDateTime(locale, now, TimeZone.UTC)
        )
    }
}
