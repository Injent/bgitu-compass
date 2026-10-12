package ru.bgitu.app.feature.schedule

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.web.css.Color
import org.jetbrains.compose.web.css.color
import org.jetbrains.compose.web.css.height
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.width
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Footer
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Header
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Small
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import ru.bgitu.app.core.data.remoteconfig.RemoteConfigRepository
import ru.bgitu.app.core.data.schedule.ScheduleRepository
import ru.bgitu.app.core.data.schedule.ScheduleSource
import ru.bgitu.app.core.data.util.AcademicWeekProvider
import ru.bgitu.app.core.datastore.SettingsRepository
import ru.bgitu.app.core.designsystem.component.AppAlertDialogWeb
import ru.bgitu.app.core.designsystem.component.AppContentButtonWeb
import ru.bgitu.app.core.designsystem.component.DateSelectorPagerWeb
import ru.bgitu.app.core.designsystem.theme.AppWebThemeStyle
import ru.bgitu.app.core.model.Lesson
import ru.bgitu.app.core.util.atStartOfWeek
import ru.bgitu.app.core.util.isEvenAcademicWeek
import ru.bgitu.app.core.util.now
import ru.bgitu.app.feature.schedule.component.getScheduleStatus
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

/** Standalone HTML entry. The group is supplied by ?groupId=123. */
@Composable
fun ScheduleScreenWeb(
    schedules: ScheduleRepository,
    config: RemoteConfigRepository,
    academicWeek: AcademicWeekProvider,
    settings: SettingsRepository,
) {
    val scope = rememberCoroutineScope()
    val groupId = remember { window.location.search.removePrefix("?").split('&')
        .firstOrNull { it.substringBefore('=') == "groupId" }?.substringAfter('=')?.toIntOrNull()?.takeIf { it > 0 } }
    var touchX by remember { mutableStateOf<Double?>(null) }
    var source by remember { mutableStateOf<ScheduleSource>(ScheduleSource.Loading) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var date by remember { mutableStateOf(scheduleDay(now.date)) }
    val term by academicWeek.termStartDate.collectAsState(LocalDate(now.year, 9, 1))
    var calendar by remember { mutableStateOf(false) }
    var showUpdated by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var previousUpdate by remember { mutableStateOf<kotlin.time.Instant?>(null) }
    val updatedAt = (source as? ScheduleSource.Success)?.updatedAt
    LaunchedEffect(updatedAt) {
        if (updatedAt != null) {
            val previous = previousUpdate
            previousUpdate = updatedAt
            if ((previous != null) && (updatedAt > previous)) {
                showUpdated = true
                delay(2.seconds)
                showUpdated = false
            }
        }
    }
    var refreshing by remember { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }
    var dateChosen by remember { mutableStateOf(false) }
    val select: (LocalDate) -> Unit = { date = scheduleDay(it); dateChosen = true }
    LaunchedEffect(Unit) { while (true) { now = LocalDateTime.now(); delay(1.seconds) } }
    LaunchedEffect(groupId, reload) {
        if (groupId == null) return@LaunchedEffect
        settings.setSyncAllGroups(false)
        config.fetch()
        schedules.getScheduleFlow(groupId).collect { result ->
            source = result
            if (result is ScheduleSource.Success && !dateChosen) {
                val lessons = result.schedule.getDaySchedule(now.date, term)
                if (settings.data.first().shouldShowTomorrowSchedule &&
                    (lessons.isEmpty() || now.toInstant(TimeZone.currentSystemDefault()) - 1.hours >
                        now.date.atTime(lessons.last().endAt).toInstant(TimeZone.currentSystemDefault()))) {
                    date = scheduleDay(now.date.plus(1, DateTimeUnit.DAY))
                }
                dateChosen = true
            }
        }
    }
    DisposableEffect(Unit) {
        val online: (org.w3c.dom.events.Event) -> Unit = { reload++ }
        window.addEventListener("online", online)
        onDispose { window.removeEventListener("online", online) }
    }
    fun refresh() {
        if (refreshing || groupId == null) return
        scope.launch {
            refreshing = true
            try {
                config.fetch()
                if (!schedules.sync(groupId)) error = "Не удалось обновить расписание"
                reload++
            } catch (cancelled: CancellationException) { throw cancelled
            } catch (_: Exception) { error = "Не удалось обновить расписание" }
            finally { refreshing = false }
        }
    }
    AppWebThemeStyle()
    DisposableEffect(Unit) {
        val styleElement = document.createElement("style").apply {
            textContent = scheduleCss
        }
        document.head?.appendChild(styleElement)
        onDispose {
            document.head?.removeChild(styleElement)
        }
    }
    Div({ classes("schedule"); attr("tabindex", "0"); onKeyDown {
        if (it.target == it.currentTarget) when (it.key) {
            "ArrowLeft" -> select(previousScheduleDay(date))
            "ArrowRight" -> select(nextScheduleDay(date))
            "Home" -> select(now.date)
            "PageUp" -> select(date.minus(7, DateTimeUnit.DAY))
            "PageDown" -> select(date.plus(7, DateTimeUnit.DAY))
        }
    } }) {
        Header({ classes("schedule-header") }) {
            Div({ classes("toolbar") }) {
                Div {
                    if (date != scheduleDay(now.date)) PlainButton(if (now.dayOfWeek == DayOfWeek.SUNDAY) "На завтра" else "На сегодня") {
                        select(
                            now.date
                        )
                    }
                }
                Button({ classes("month-title"); onClick { showUpdated = !showUpdated } }) {
                    val updated = (source as? ScheduleSource.Success)?.updatedAt
                    Text(if (showUpdated) "Обновлено" else months[date.month.ordinal])
                    Small { Text(if (showUpdated) updated?.let { durationText(Clock.System.now() - it) + " назад" } ?: "…"
                        else if (date.isEvenAcademicWeek(term)) "Четная неделя" else "Нечетная неделя") }
                }
                IconButtonWeb("Календарь", "CalendarDay", { calendar = true })
            }
            Div({ classes("week"); onTouchStart { touchX = it.touches.item(0)?.clientX?.toDouble() }
                onTouchEnd { event ->
                    val start = touchX
                    val end = event.changedTouches.item(0)?.clientX?.toDouble()
                    if (start != null && end != null && kotlin.math.abs(end - start) > 45) select(date.plus(if (end < start) 7 else -7, DateTimeUnit.DAY))
                    touchX = null
                }
            }) {
                DateSelectorPagerWeb(List(6) { date.atStartOfWeek().plus(it, DateTimeUnit.DAY) }, date, select, now.date, darkTheme = isDark())
            }
        }
        Main({ classes("schedule-content")
            onTouchStart { touchX = it.touches.item(0)?.clientX?.toDouble() }
            onTouchEnd { event ->
                val start = touchX
                val end = event.changedTouches.item(0)?.clientX?.toDouble()
                if (start != null && end != null && kotlin.math.abs(end - start) > 45) {
                    select(if (end < start) nextScheduleDay(date) else previousScheduleDay(date))
                }
                touchX = null
            }
            attr("aria-busy", (source is ScheduleSource.Loading || refreshing).toString()) }) {
            when {
                groupId == null -> EmptyState("WonderingCat", "Выберите группу", "Откройте расписание по ссылке с параметром groupId, например ?groupId=123")
                source is ScheduleSource.Loading -> Div({ classes("loading"); attr("role", "status"); attr("aria-label", "Загрузка расписания") }) { Div({ classes("spinner") }) }
                source is ScheduleSource.Failed -> {
                    EmptyState("CatInBox", "Не удалось загрузить расписание")
                    Div({ classes("center-actions") }) { PlainButton("Повторить") { reload++ } }
                }
                source is ScheduleSource.GroupDeleted -> EmptyState("WonderingCat", "Группа удалена", "Расписание этой группы больше недоступно")
                source is ScheduleSource.Dropped -> {
                    EmptyState("WonderingCat", "Новое расписание", "Расписание было обновлено")
                    Div({ classes("center-actions") }) { PlainButton("Обновить") { refresh() } }
                }
                source is ScheduleSource.Success -> {
                    val lessons = (source as ScheduleSource.Success).schedule.getDaySchedule(date, term)
                    if (lessons.isEmpty()) EmptyState("SleepingCat", "Выходной!", fire = date.isVictoryDay() || now.date.isVictoryDay())
                    else {
                        if (date == now.date) getScheduleStatus(lessons, now, date, TimeZone.currentSystemDefault())?.let { (message, duration) ->
                            Div({ classes("schedule-status") }) { Text(stringResource(message, durationText(duration))) }
                        }
                        Div({ classes("lessons") }) {
                            lessons.forEachIndexed { index, lesson -> key(date, index, lesson) {
                                LessonWeb(lesson, date, now, index, lessons.size)
                            } }
                        }
                        if (date.isVictoryDay() || now.date.isVictoryDay()) EmptyState("SleepingCat", "", fire = true)
                    }
                }
            }
        }
        if (groupId != null) Footer({ classes("group-bar") }) {
            Span({ classes("group-name") }) { Text("Группа $groupId") }
            IconButtonWeb(if (refreshing) "Обновление…" else "Обновить расписание", "Sync", { refresh() }, refreshing)
        }
    }
    if (calendar) CalendarWeb(date, now.date, { select(it); calendar = false }, { calendar = false })
    error?.let { message -> AppAlertDialogWeb("Не удалось обновить", { error = null }, message, isDark()) {
        AppContentButtonWeb({ error = null }, darkTheme = isDark()) { Text("ОК") }
    } }
}

internal fun scheduleDay(date: LocalDate) = if (date.dayOfWeek == DayOfWeek.SUNDAY) date.plus(1, DateTimeUnit.DAY) else date
internal fun nextScheduleDay(date: LocalDate) = scheduleDay(date.plus(1, DateTimeUnit.DAY))
internal fun previousScheduleDay(date: LocalDate): LocalDate = date.minus(if (date.dayOfWeek == DayOfWeek.MONDAY) 2 else 1, DateTimeUnit.DAY)
private fun LocalDate.isVictoryDay() = month == Month.MAY && day == 9
private fun isDark() = window.matchMedia("(prefers-color-scheme: dark)").matches
internal fun durationText(duration: Duration): String {
    val seconds = duration.inWholeSeconds.coerceAtLeast(0)
    return when { seconds >= 3600 -> "${seconds / 3600} ч ${seconds % 3600 / 60} мин"
        seconds >= 60 -> "${seconds / 60} мин"; else -> "$seconds сек" }
}

@Composable
private fun LessonWeb(lesson: Lesson, date: LocalDate, now: LocalDateTime, index: Int, count: Int) {
    var expanded by remember { mutableStateOf(false) }
    var remaining by remember { mutableStateOf(true) }
    val start = date.atTime(lesson.startAt).toInstant(TimeZone.currentSystemDefault())
    val end = date.atTime(lesson.endAt).toInstant(TimeZone.currentSystemDefault())
    val current = now.toInstant(TimeZone.currentSystemDefault())
    val ongoing = current in start..<end
    val expandable = lesson.teacher.isNotEmpty() || ongoing
    val passed = current >= end
    val progress = if (end > start) ((current - start).inWholeSeconds.toDouble() / (end - start).inWholeSeconds).coerceIn(0.0, 1.0) else 1.0
    Div({ classes("lesson-row") }) {
        Div({ classes("lesson-time") }) { Text(lesson.startAt.toString().take(5)); Small { Text(lesson.endAt.toString().take(5)) } }
        Div({ classes("timeline", if (ongoing || passed) "active" else "pending"); attr("title", when {
            ongoing -> "Пара началась ${durationText(current - start)} назад"
            passed -> "Пара закончилась ${durationText(current - end)} назад"
            else -> "Пара начнется через ${durationText(start - current)}"
        }); style { property("--progress", "${progress * 100}%") } }) {
            Span({ classes("timeline-dot") })
            if (ongoing) Span({
                classes("timeline-dot", "short-break")
                attr("title", when (val status = ru.bgitu.app.feature.schedule.component.calculateBreakStatus(date.atTime(lesson.startAt), now, TimeZone.currentSystemDefault())) {
                    is ru.bgitu.app.feature.schedule.component.LessonBreakStatus.Waiting -> "Перерыв через ${durationText(status.timeLeft)}"
                    is ru.bgitu.app.feature.schedule.component.LessonBreakStatus.Ongoing -> "Конец перерыва через ${durationText(status.timeLeft)}"
                    is ru.bgitu.app.feature.schedule.component.LessonBreakStatus.Finished -> "Перерыв закончился ${durationText(status.timeSince)} назад"
                })
            })
        }
        Div({ classes("lesson-card"); if (index == 0) classes("first"); if (index == count - 1) classes("last") }) {
            Button({ classes("lesson-summary"); attr("aria-expanded", expanded.toString()); if (!expandable) attr("disabled", ""); onClick { expanded = !expanded } }) {
                Div({ classes("lesson-main") }) {
                    Div({ classes("subject") }) { Text(lesson.subjectName) }
                    if (lesson.teacher.isNotEmpty()) Div({ classes("lesson-detail") }) { WebIcon("PersonCard", 16); Text(lesson.teacher) }
                    Div({ classes("lesson-detail") }) {
                        WebIcon(if (lesson.building.equals("ДОТ", true)) "PcOutline" else "Building", 16)
                        Text(ru.bgitu.app.core.utilui.localizedLocation(lesson.building, lesson.classroom))
                    }
                }
                Div({ classes("lesson-aside") }) {
                    Span({ classes("lesson-type") }) { Text(if (lesson.isLecture) "Лек" else "Пр"); WebIcon(if (lesson.isLecture) "OpenBook" else "Flask", 12) }
                    if (expandable) Span({ classes("expand-arrow"); style { property("transform", "rotate(${if (expanded) -90 else 90}deg)") } }) { WebIcon("ArrowSmall", 20) }
                }
            }
            if (expanded) Div({ classes("lesson-expanded") }) {
                lesson.teacherFullName?.let { Div({ classes("teacher-full") }) { Text(it) } }
                if (ongoing) {
                    Div({ classes("progress-label") }) {
                        Text(durationText(if (remaining) end - current else current - start))
                        IconButtonWeb(if (remaining) "Показать прошедшее время" else "Показать оставшееся время", "TimeOrder", { remaining = !remaining })
                    }
                    Div({ classes("time-progress"); attr("role", "progressbar"); attr("aria-label", "Прогресс пары"); attr("aria-valuenow", (progress * 100).toInt().toString()); attr("aria-valuemin", "0"); attr("aria-valuemax", "100") }) {
                        Div({ style { width((progress * 100).percent) } })
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(icon: String, title: String, description: String? = null, fire: Boolean = false) {
    Div({ classes("empty-state") }) {
        Div({ classes(if (icon == "SleepingCat") "sleeping-cat" else "illustration") }) {
            WebIcon(icon, if (icon == "SleepingCat") 170 else 192)
            if (icon == "SleepingCat") repeat(3) { index -> Span({ classes("sleep-z"); style {
                property("animation-delay", "${index}s"); if (fire) color(Color("#ef6524"))
            } }) { if (fire) Img("fire_z.webp", "") { style { width(30.px); height(30.px) } } else Text("Z") } }
        }
        if (title.isNotEmpty()) H2 { Text(title) }
        description?.let { P { Text(it) } }
    }
}

@Composable
internal fun WebIcon(name: String, size: Int = 24) {
    Span({ attr("aria-hidden", "true"); classes("web-icon"); style {
        width(size.px); height(size.px); property("mask", "url(icons/$name.svg) center / contain no-repeat")
        property("-webkit-mask", "url(icons/$name.svg) center / contain no-repeat")
    } })
}

@Composable
private fun IconButtonWeb(label: String, icon: String, action: () -> Unit, disabled: Boolean = false) {
    Button({ classes("icon-button"); attr("aria-label", label); attr("title", label); if (disabled) attr("disabled", ""); onClick { action() } }) { WebIcon(icon) }
}

@Composable
private fun PlainButton(label: String, action: () -> Unit) {
    Button({ classes("text-button"); onClick { action() } }) { Text(label) }
}

private val months = listOf("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь")

@Composable
private fun CalendarWeb(selected: LocalDate, today: LocalDate, onSelect: (LocalDate) -> Unit, dismiss: () -> Unit) {
    var month by remember { mutableStateOf(LocalDate(selected.year, selected.month, 1)) }
    var choice by remember { mutableStateOf(selected) }
    Div({ classes("modal-backdrop"); onClick { dismiss() }; onKeyDown { if (it.key == "Escape") dismiss() } }) {
        Div({ classes("calendar-dialog"); attr("role", "dialog"); attr("aria-modal", "true"); attr("aria-label", "Выберите дату"); attr("tabindex", "-1")
            ref { element ->
                val previous = document.activeElement as? org.w3c.dom.HTMLElement
                element.focus()
                onDispose { previous?.focus() }
            }
            onKeyDown { event ->
                if (event.key == "Tab") {
                    val buttons = (event.currentTarget as org.w3c.dom.HTMLElement).querySelectorAll("button:not([disabled])")
                    val first = buttons.item(0) as? org.w3c.dom.HTMLElement
                    val last = buttons.item(buttons.length - 1) as? org.w3c.dom.HTMLElement
                    if (event.shiftKey && (document.activeElement == first || document.activeElement == event.currentTarget)) {
                        event.preventDefault(); last?.focus()
                    } else if (!event.shiftKey && document.activeElement == last) {
                        event.preventDefault(); first?.focus()
                    }
                }
            }
            onClick { it.stopPropagation() } }) {
            H2 { Text("Выберите дату") }
            Div({ classes("calendar-heading") }) {
                PlainButton("‹") { month = month.minus(1, DateTimeUnit.MONTH) }
                Text("${months[month.month.ordinal]} ${month.year}")
                PlainButton("›") { month = month.plus(1, DateTimeUnit.MONTH) }
            }
            Div({ classes("calendar-grid") }) {
                listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach { Small { Text(it) } }
                repeat(month.dayOfWeek.ordinal) { Span {} }
                val days = month.daysUntil(month.plus(1, DateTimeUnit.MONTH))
                repeat(days) { index ->
                    val day = month.plus(index, DateTimeUnit.DAY)
                    Button({ classes("calendar-day"); if (choice == day) classes("selected"); if (day == today) classes("today")
                        if (day.dayOfWeek == DayOfWeek.SUNDAY || day.year !in today.year..today.year + 1) attr("disabled", "")
                        attr("aria-label", day.toString()); attr("aria-pressed", (choice == day).toString()); onClick { choice = day }
                    }) { Text(day.day.toString()) }
                }
            }
            Div({ classes("calendar-actions") }) { PlainButton("Отмена", dismiss); PlainButton("Выбрать") {
                onSelect(
                    choice
                )
            }
            }
        }
    }
}
