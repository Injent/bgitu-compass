package ru.bgitu.app.feature.schedule.component

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atDate
import kotlinx.datetime.toInstant
import ru.bgitu.app.resources.*
import ru.bgitu.app.core.model.Lesson
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

sealed interface LessonBreakStatus {
    data class Waiting(val timeLeft: Duration) : LessonBreakStatus
    data class Ongoing(val timeLeft: Duration) : LessonBreakStatus
    data class Finished(val timeSince: Duration) : LessonBreakStatus
}

sealed interface LessonStartStatus {
    data class Future(val timeLeft: Duration) : LessonStartStatus
    data class Past(val timeSince: Duration) : LessonStartStatus
    data class Finished(val timeSince: Duration) : LessonStartStatus
}

fun calculateLessonStatus(
    lessonStart: LocalDateTime,
    lessonEnd: LocalDateTime,
    now: LocalDateTime,
    timeZone: TimeZone
): LessonStartStatus {
    val nowInstant = now.toInstant(timeZone)
    val startInstant = lessonStart.toInstant(timeZone)
    val endInstant = lessonEnd.toInstant(timeZone)

    return when {
        nowInstant < startInstant -> LessonStartStatus.Future(startInstant - nowInstant)
        nowInstant in startInstant..endInstant -> LessonStartStatus.Past(nowInstant - startInstant)
        else -> LessonStartStatus.Finished(timeSince = nowInstant - endInstant)
    }
}

fun calculateBreakStatus(
    lessonStart: LocalDateTime,
    now: LocalDateTime,
    timeZone: TimeZone
): LessonBreakStatus {
    val nowInstant = now.toInstant(timeZone)
    val startInstant = lessonStart.toInstant(timeZone)

    val breakStartInstant = startInstant.plus(45.minutes)
    val breakEndInstant = breakStartInstant.plus(5.minutes)

    val breakStatus = when {
        nowInstant < breakStartInstant -> {
            LessonBreakStatus.Waiting(breakStartInstant - nowInstant)
        }
        nowInstant < breakEndInstant -> {
            LessonBreakStatus.Ongoing(breakEndInstant - nowInstant)
        }
        else -> {
            LessonBreakStatus.Finished(nowInstant - breakEndInstant)
        }
    }
    return breakStatus
}

fun getScheduleStatus(
    lessons: List<Lesson>,
    now: LocalDateTime,
    scheduleDate: LocalDate,
    timeZone: TimeZone
): Pair<org.jetbrains.compose.resources.StringResource, Duration>? {
    if (lessons.isEmpty()) return null

    val nowInstant = now.toInstant(timeZone)
    val firstLesson = lessons.first()
    val firstLessonStart = firstLesson.startAt.atDate(scheduleDate).toInstant(timeZone)

    if (nowInstant < firstLessonStart) {
        return Res.string.feature_schedule_status_before_start to (firstLessonStart - nowInstant)
    }

    lessons.forEachIndexed { index, lesson ->
        val lessonStart = lesson.startAt.atDate(scheduleDate).toInstant(timeZone)
        val lessonEnd = lesson.endAt.atDate(scheduleDate).toInstant(timeZone)
        val isLast = index == lessons.lastIndex

        if (nowInstant in lessonStart..lessonEnd) {
            val breakStart = lessonStart.plus(45.minutes)
            val breakEnd = breakStart.plus(5.minutes)

            return when {
                nowInstant < breakStart -> {
                    Res.string.feature_schedule_status_break_in to (breakStart - nowInstant)
                }
                nowInstant < breakEnd -> {
                    Res.string.feature_schedule_status_break_end_in to (breakEnd - nowInstant)
                }
                nowInstant > breakEnd -> {
                    Res.string.feature_schedule_status_lesson_end_in to (lessonEnd - nowInstant)
                }
                else -> null
            }
        }

        // Check gap between lessons
        if (!isLast) {
            val nextLesson = lessons[index + 1]
            val nextLessonStart = nextLesson.startAt.atDate(scheduleDate).toInstant(timeZone)
            if (nowInstant in lessonEnd..nextLessonStart) {
                return Res.string.feature_schedule_status_next_lesson_in to (nextLessonStart - nowInstant)
            }
        }
    }

    return null
}

fun formatDuration(duration: Duration, locale: Locale): String {
    val totalSeconds = duration.inWholeSeconds.coerceAtLeast(0)
    if (totalSeconds == 0L) return "0"
    val hours = totalSeconds / 3600
    val minutes = totalSeconds % 3600 / 60
    val seconds = totalSeconds % 60
    return buildList {
        if (hours >= 24) {
            add(formatTimeUnit(hours / 24, "д", "d", locale))
        } else {
            if (hours > 0) add(formatTimeUnit(hours, "ч", "h", locale))
            if (minutes > 0) add(formatTimeUnit(minutes, "мин", "m", locale))
            if (seconds > 0) add(formatTimeUnit(seconds, "с", "s", locale))
        }
    }.joinToString(" ")
}

fun formatStatusDuration(duration: Duration, locale: Locale): String {
    val totalSeconds = duration.inWholeSeconds.coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = totalSeconds % 3600 / 60
    val seconds = totalSeconds % 60
    return buildList {
        if (hours > 0) add(formatTimeUnit(hours, "ч", "h", locale))
        if (minutes > 0) add(formatTimeUnit(minutes, "мин", "m", locale))
        else add(formatTimeUnit(seconds, "с", "s", locale))
    }.joinToString(" ")
}

private fun formatTimeUnit(value: Long, russian: String, english: String, locale: Locale) =
    if (locale.language == "ru") "$value $russian" else "$value$english"
