package ru.bgitu.app.core.model

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import ru.bgitu.app.core.util.isEvenAcademicWeek

data class TeacherSchedule(
    val oddWeek: Map<DayOfWeek, List<TeacherLesson>>,
    val evenWeek: Map<DayOfWeek, List<TeacherLesson>>,
) {
    fun getDaySchedule(date: LocalDate, termStartDate: LocalDate): List<TeacherLesson> {
        return if (date.isEvenAcademicWeek(termStartDate)) {
            evenWeek
        } else {
            oddWeek
        }[date.dayOfWeek] ?: emptyList()
    }
}