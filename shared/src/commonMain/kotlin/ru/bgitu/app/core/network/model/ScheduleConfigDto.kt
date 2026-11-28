package ru.bgitu.app.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ScheduleConfigDto(
    val schemaVersion: Int,
    val timeZone: String,
    val schedules: SchedulesDto,
)

@Serializable
data class SchedulesDto(val materialAid: MaterialAidScheduleDto)

@Serializable
data class MaterialAidScheduleDto(
    val default: DefaultScheduleDto,
    val overrides: Map<String, MonthOverrideDto>,
)

@Serializable
data class DefaultScheduleDto(
    val enabled: Boolean,
    val months: Map<String, ReceptionMonthDto>,
    val hours: WeeklyHoursDto,
    val excludedDates: List<String>,
    val comment: String? = null,
    val detailsUrl: String? = null,
)

@Serializable
data class ReceptionMonthDto(val enabled: Boolean, val dayRange: DayRangeDto)

@Serializable
data class DayRangeDto(val from: Int, val to: Int)

@Serializable
data class WeeklyHoursDto(val days: Map<String, WorkingDayDto>)

@Serializable
data class WorkingDayDto(val enabled: Boolean, val from: String, val to: String)

@Serializable
data class MonthOverrideDto(
    val enabled: Boolean,
    val dayRange: DayRangeDto,
    val hours: WeeklyHoursDto,
    val excludedDates: List<String>,
    val createdAt: String? = null,
    val comment: String? = null,
)
