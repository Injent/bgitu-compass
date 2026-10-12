package ru.bgitu.app.feature.teachers.schedule.model

import kotlinx.datetime.LocalDate
import ru.bgitu.app.core.model.TeacherLesson

data class LessonsGroupedByDay(
    val date: LocalDate,
    val lessons: List<TeacherLesson>
)
