package ru.bgitu.app.feature.schedule

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class ScheduleWebTest {
    @Test fun skipsSundayAcrossMonthAndYearBoundaries() {
        assertEquals(LocalDate(2026, 9, 14), nextScheduleDay(LocalDate(2026, 9, 12)))
        assertEquals(LocalDate(2026, 9, 12), previousScheduleDay(LocalDate(2026, 9, 14)))
        assertEquals(LocalDate(2027, 1, 4), scheduleDay(LocalDate(2027, 1, 3)))
        assertEquals(LocalDate(2027, 1, 1), nextScheduleDay(LocalDate(2026, 12, 31)))
        assertEquals("0 сек", durationText((-1).seconds))
        assertEquals("1 ч 1 мин", durationText(3661.seconds))
    }
}
