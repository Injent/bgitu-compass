package ru.bgitu.app.core.data.profkom

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import ru.bgitu.app.core.network.model.DayRangeDto
import ru.bgitu.app.core.network.model.DefaultScheduleDto
import ru.bgitu.app.core.network.model.MaterialAidScheduleDto
import ru.bgitu.app.core.network.model.MonthOverrideDto
import ru.bgitu.app.core.network.model.ReceptionMonthDto
import ru.bgitu.app.core.network.model.ScheduleConfigDto
import ru.bgitu.app.core.network.model.SchedulesDto
import ru.bgitu.app.core.network.model.WeeklyHoursDto
import ru.bgitu.app.core.network.model.WorkingDayDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

class MaterialAidScheduleTest {
    @Test
    fun rangeIncludesBothBoundaries() {
        val config = scheduleConfig()
        assertClosed(config, "2026-11-09")
        assertOpen(config, "2026-11-10")
        assertOpen(config, "2026-11-20")
        assertClosed(config, "2026-11-21")
    }

    @Test
    fun disabledDefaultOrMonthClosesReception() {
        val base = scheduleConfig().schedules.materialAid.default
        assertClosed(scheduleConfig(base.copy(enabled = false)), "2026-11-10")
        assertClosed(
            scheduleConfig(base.copy(months = base.months + ("NOVEMBER" to ReceptionMonthDto(false, DayRangeDto(10, 20))))),
            "2026-11-10"
        )
    }

    @Test
    fun disabledWeekdayClosesReception() {
        val base = scheduleConfig().schedules.materialAid.default
        val hours = base.hours.copy(days = base.hours.days + ("TUESDAY" to WorkingDayDto(false, "00:00", "00:00")))
        assertClosed(scheduleConfig(base.copy(hours = hours)), "2026-11-10")
    }

    @Test
    fun overrideCanEnableDisabledDefaultAndMonthAndReplaceRangeAndHours() {
        val base = scheduleConfig().schedules.materialAid.default
        val hours = WeeklyHoursDto(DayOfWeek.entries.associate { it.name to WorkingDayDto(true, "12:30", "16:45") })
        val override = MonthOverrideDto(true, DayRangeDto(1, 5), hours, emptyList(), "ignored")
        val config = scheduleConfig(
            base.copy(enabled = false, months = base.months.mapValues { it.value.copy(enabled = false) }),
            mapOf("2026-11" to override)
        )
        assertOpen(config, "2026-11-01", "12:30", "16:45")
        assertOpen(config, "2026-11-05", "12:30", "16:45")
        assertClosed(config, "2026-11-10")
        assertClosed(config, "2026-12-10")
    }

    @Test
    fun disabledOverrideClosesEnabledDefault() {
        val base = scheduleConfig().schedules.materialAid.default
        val override = MonthOverrideDto(false, DayRangeDto(1, 30), base.hours, emptyList())
        assertClosed(scheduleConfig(base, mapOf("2026-11" to override)), "2026-11-10")
    }

    @Test
    fun annualExclusionBlocksAnActiveOverrideEveryYear() {
        val base = scheduleConfig().schedules.materialAid.default.copy(excludedDates = listOf("11-10"))
        val override = MonthOverrideDto(true, DayRangeDto(1, 30), base.hours, emptyList())
        val config = scheduleConfig(base, mapOf("2026-11" to override))
        assertClosed(config, "2026-11-10")
        assertClosed(config, "2027-11-10")
        assertOpen(config, "2026-11-11")
    }

    @Test
    fun oneOffExclusionOnlyAppliesInsideItsOverride() {
        val base = scheduleConfig().schedules.materialAid.default
        val override = MonthOverrideDto(true, DayRangeDto(1, 30), base.hours, listOf("2026-11-10", "2026-12-10"))
        val config = scheduleConfig(base, mapOf("2026-11" to override))
        assertClosed(config, "2026-11-10")
        assertOpen(config, "2026-11-11")
        assertOpen(config, "2026-12-10")
        assertOpen(config, "2027-11-10")
    }

    @Test
    fun overrideUsesItsOwnWeekdays() {
        val base = scheduleConfig().schedules.materialAid.default
        val hours = base.hours.copy(days = base.hours.days + ("TUESDAY" to WorkingDayDto(false, "09:00", "17:00")))
        val override = MonthOverrideDto(true, DayRangeDto(1, 30), hours, emptyList())
        assertClosed(scheduleConfig(base, mapOf("2026-11" to override)), "2026-11-10")
    }

    @Test
    fun instantUsesConfigTimeZoneAndReceptionDoesNotDependOnCurrentHour() {
        val config = scheduleConfig()
        assertEquals(
            config.receptionOn(LocalDate.parse("2026-11-10")),
            config.receptionOn(Instant.parse("2026-11-09T21:30:00Z"))
        )
        assertEquals(true, config.receptionOn(Instant.parse("2026-11-09T21:30:00Z")).enabled)
    }

    @Test
    fun invalidConfigFailsInsteadOfReturningClosed() {
        val config = scheduleConfig()
        val base = config.schedules.materialAid.default
        val date = LocalDate.parse("2026-11-10")
        assertFailsWith<IllegalArgumentException> { config.copy(schemaVersion = 2).receptionOn(date) }
        assertFailsWith<IllegalArgumentException> { config.copy(timeZone = "invalid").receptionOn(date) }
        assertFailsWith<IllegalArgumentException> {
            scheduleConfig(base.copy(months = base.months - "NOVEMBER")).receptionOn(date)
        }
        assertFailsWith<IllegalArgumentException> {
            scheduleConfig(base.copy(hours = WeeklyHoursDto(emptyMap()))).receptionOn(date)
        }
        for ((from, to) in listOf("17:00" to "09:00", "09:00" to "09:00", "25:00" to "26:00", "9:00" to "17:00")) {
            assertFailsWith<IllegalArgumentException> {
                scheduleConfig(base.copy(hours = WeeklyHoursDto(DayOfWeek.entries.associate {
                    it.name to WorkingDayDto(true, from, to)
                }))).receptionOn(date)
            }
        }
        assertFailsWith<IllegalArgumentException> {
            scheduleConfig(base.copy(months = base.months + ("NOVEMBER" to ReceptionMonthDto(true, DayRangeDto(20, 10))))).receptionOn(date)
        }
        assertFailsWith<IllegalArgumentException> {
            scheduleConfig(base.copy(excludedDates = listOf("02-30"))).receptionOn(date)
        }
    }

    private fun assertClosed(config: ScheduleConfigDto, date: String) {
        val localDate = LocalDate.parse(date)
        assertEquals(ReceptionOnDate(localDate, false, null, null), config.receptionOn(localDate))
    }

    private fun assertOpen(config: ScheduleConfigDto, date: String, from: String = "09:00", to: String = "17:00") {
        val localDate = LocalDate.parse(date)
        assertEquals(
            ReceptionOnDate(localDate, true, LocalTime.parse(from), LocalTime.parse(to)),
            config.receptionOn(localDate)
        )
    }
}

internal fun scheduleConfig(
    base: DefaultScheduleDto = DefaultScheduleDto(
        enabled = true,
        months = Month.entries.associate { it.name to ReceptionMonthDto(true, DayRangeDto(10, 20)) },
        hours = WeeklyHoursDto(DayOfWeek.entries.associate { it.name to WorkingDayDto(true, "09:00", "17:00") }),
        excludedDates = emptyList(),
    ),
    overrides: Map<String, MonthOverrideDto> = emptyMap(),
) = ScheduleConfigDto(3, "Europe/Moscow", SchedulesDto(MaterialAidScheduleDto(base, overrides)))
