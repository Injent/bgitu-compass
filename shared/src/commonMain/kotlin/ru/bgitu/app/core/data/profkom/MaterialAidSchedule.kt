package ru.bgitu.app.core.data.profkom

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import ru.bgitu.app.core.network.model.DayRangeDto
import ru.bgitu.app.core.network.model.ScheduleConfigDto
import ru.bgitu.app.core.network.model.WeeklyHoursDto
import kotlin.time.Instant

data class ReceptionOnDate(
    val date: LocalDate,
    val enabled: Boolean,
    val from: LocalTime?,
    val to: LocalTime?,
)

fun ScheduleConfigDto.materialAidCommentOn(date: LocalDate): String? {
    val schedule = schedules.materialAid
    return (schedule.overrides[date.toString().dropLast(3)]?.comment ?: schedule.default.comment)
        ?.takeIf { it.isNotBlank() }
}

fun ScheduleConfigDto.receptionOn(instant: Instant): ReceptionOnDate =
    receptionOn(instant.toLocalDateTime(TimeZone.of(timeZone)).date)

fun ScheduleConfigDto.receptionOn(date: LocalDate): ReceptionOnDate {
    validate()

    fun closed() = ReceptionOnDate(date, enabled = false, from = null, to = null)

    val base = schedules.materialAid.default
    val override = schedules.materialAid.overrides[date.toString().dropLast(3)]
    val month = base.months.getValue(date.month.name)
    val enabled = override?.enabled ?: (base.enabled && month.enabled)
    val range = override?.dayRange ?: month.dayRange
    val hours = override?.hours ?: base.hours

    if (!enabled || date.day !in range.from..range.to) return closed()
    if (date.toString().takeLast(5) in base.excludedDates) return closed()
    if (date.toString() in override?.excludedDates.orEmpty()) return closed()

    val day = hours.days.getValue(date.dayOfWeek.name)
    if (!day.enabled) return closed()

    return ReceptionOnDate(
        date = date,
        enabled = true,
        from = LocalTime.parse(day.from),
        to = LocalTime.parse(day.to),
    )
}

fun ScheduleConfigDto.validate() {
    require(schemaVersion == 3) { "Unsupported schedule schema: $schemaVersion" }
    TimeZone.of(timeZone)
    val base = schedules.materialAid.default
    require(base.months.keys == Month.entries.map { it.name }.toSet()) {
        "Reception schedule must contain all months"
    }
    base.months.values.forEach { it.dayRange.validate() }
    base.hours.validate()
    base.excludedDates.forEach {
        require(it.matches(Regex("[0-9]{2}-[0-9]{2}"))) { "Invalid annual excluded date: $it" }
        LocalDate.parse("2000-$it")
    }
    schedules.materialAid.overrides.forEach { (month, override) ->
        require(month.matches(Regex("[0-9]{4}-[0-9]{2}"))) { "Invalid override month: $month" }
        LocalDate.parse("$month-01")
        override.dayRange.validate()
        override.hours.validate()
        override.excludedDates.forEach {
            require(it.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}"))) { "Invalid excluded date: $it" }
            LocalDate.parse(it)
        }
    }
}

private fun DayRangeDto.validate() {
    require(from in 1..31 && to in from..31) { "Invalid reception day range: $from–$to" }
}

private fun WeeklyHoursDto.validate() {
    require(days.keys == DayOfWeek.entries.map { it.name }.toSet()) {
        "Reception hours must contain all weekdays"
    }
    days.values.forEach { day ->
        require(day.from.matches(Regex("[0-9]{2}:[0-9]{2}")) &&
            day.to.matches(Regex("[0-9]{2}:[0-9]{2}"))) {
            "Invalid reception time format: ${day.from}–${day.to}"
        }
        val from = LocalTime.parse(day.from)
        val to = LocalTime.parse(day.to)
        require(!day.enabled || from < to) { "Invalid reception interval: ${day.from}–${day.to}" }
    }
}
