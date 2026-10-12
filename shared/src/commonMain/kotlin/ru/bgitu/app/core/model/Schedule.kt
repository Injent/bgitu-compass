package ru.bgitu.app.core.model

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import ru.bgitu.app.core.util.isEvenAcademicWeek

data class Schedule(
    val oddWeek: Map<DayOfWeek, List<Lesson>>,
    val evenWeek: Map<DayOfWeek, List<Lesson>>,
) {
    fun getDaySchedule(date: LocalDate, termStartDate: LocalDate): List<Lesson> {
        val isEvenAcademicWeek = date.isEvenAcademicWeek(termStartDate)
        return if (isEvenAcademicWeek) {
            evenWeek
        } else {
            oddWeek
        }[date.dayOfWeek] ?: emptyList()
    }
}