package ru.bgitu.app.core.util

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AcademicWeekTest {

    private val mondayStart = LocalDate(2026, 8, 31) // понедельник
    private val tuesdayStart = LocalDate(2026, 9, 1) // вторник

    @Test
    fun termStartDateIsFirstWeek() {
        assertEquals(1, mondayStart.getAcademicWeek(mondayStart))
        assertEquals(1, tuesdayStart.getAcademicWeek(tuesdayStart))
    }

    @Test
    fun mondayOct19IsEvenWeekWhenTermStartsOnTuesdaySep1() {
        assertEquals(8, LocalDate(2026, 10, 19).getAcademicWeek(tuesdayStart))
        assertTrue(LocalDate(2026, 10, 19).isEvenAcademicWeek(tuesdayStart))
        assertFalse(LocalDate(2026, 10, 18).isEvenAcademicWeek(tuesdayStart))
    }

    @Test
    fun lastDayOfFirstWeekIsStillFirstWeek() {
        assertEquals(1, mondayStart.plusDays(6).getAcademicWeek(mondayStart))
    }

    @Test
    fun weekChangesExactlyEverySevenDays() {
        assertEquals(2, mondayStart.plusDays(7).getAcademicWeek(mondayStart))
        assertEquals(2, mondayStart.plusDays(13).getAcademicWeek(mondayStart))
        assertEquals(3, mondayStart.plusDays(14).getAcademicWeek(mondayStart))
    }

    @Test
    fun everyDayMapsToExpectedWeekWithinTerm() {
        repeat(20 * 7) { offset ->
            assertEquals(
                expected = offset / 7 + 1,
                actual = mondayStart.plusDays(offset).getAcademicWeek(mondayStart),
                message = "offset=$offset"
            )
        }
    }

    @Test
    fun countsAcrossMonthBoundaryInLeapYear() {
        val start = LocalDate(2028, 2, 21) // понедельник, 2028 — високосный
        assertEquals(2, LocalDate(2028, 2, 28).getAcademicWeek(start))
        assertEquals(2, LocalDate(2028, 3, 5).getAcademicWeek(start))
        assertEquals(3, LocalDate(2028, 3, 6).getAcademicWeek(start))
    }

    @Test
    fun countsAcrossYearBoundary() {
        val start = LocalDate(2025, 9, 1) // понедельник
        // 2025-12-29 — через 119 дней (17 полных недель) после начала семестра
        assertEquals(18, LocalDate(2025, 12, 29).getAcademicWeek(start))
        assertEquals(18, LocalDate(2026, 1, 4).getAcademicWeek(start))
        assertEquals(19, LocalDate(2026, 1, 5).getAcademicWeek(start))
    }

    @Test
    fun termStartInMiddleOfWeekSwitchesWeekOnMonday() {
        val start = LocalDate(2026, 9, 3) // четверг
        assertEquals(1, LocalDate(2026, 9, 6).getAcademicWeek(start)) // воскресенье
        assertEquals(2, LocalDate(2026, 9, 7).getAcademicWeek(start)) // понедельник
    }

    @Test
    fun datesBeforeTermStartGetNonPositiveWeeks() {
        assertEquals(0, mondayStart.plusDays(-1).getAcademicWeek(mondayStart))
        assertEquals(0, mondayStart.plusDays(-7).getAcademicWeek(mondayStart))
        assertEquals(-1, mondayStart.plusDays(-8).getAcademicWeek(mondayStart))
    }

    private fun LocalDate.plusDays(days: Int): LocalDate = plus(days, DateTimeUnit.DAY)
}
