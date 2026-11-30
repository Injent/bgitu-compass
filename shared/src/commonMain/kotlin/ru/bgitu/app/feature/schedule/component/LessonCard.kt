package ru.bgitu.app.feature.schedule.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.SubcomposeLayout
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import ru.bgitu.app.resources.*
import ru.bgitu.app.core.designsystem.component.AppCard
import ru.bgitu.app.core.designsystem.component.PerfectDashedDivider
import ru.bgitu.app.core.designsystem.icon.ArrowSmall
import ru.bgitu.app.core.designsystem.icon.Building
import ru.bgitu.app.core.designsystem.icon.Flask
import ru.bgitu.app.core.designsystem.icon.Icons
import ru.bgitu.app.core.designsystem.icon.OpenBook
import ru.bgitu.app.core.designsystem.icon.Pc
import ru.bgitu.app.core.designsystem.icon.Person
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.core.model.LessonItem
import ru.bgitu.app.core.util.now
import ru.bgitu.app.core.utilui.localizedLocation
import ru.bgitu.app.core.utilui.nonScaledSp
import ru.bgitu.app.core.utilui.observeTime
import ru.bgitu.app.feature.teachers.schedule.component.GroupName
import kotlin.time.Duration.Companion.seconds

@Composable
fun LessonCard(
    lesson: LessonItem,
    date: LocalDate,
    shape: RoundedCornerShape,
    isFirst: Boolean,
    isOngoing: Boolean,
    onNavigateToTeacher: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isExpandable = remember {
        when (lesson) {
            is LessonItem.Student -> lesson.lesson.teacher.isNotEmpty() || isOngoing
            is LessonItem.Teacher -> lesson.lesson.groupNames.isNotEmpty() || isOngoing
        }
    }
    var expanded by rememberSaveable { mutableStateOf(lesson is LessonItem.Teacher) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val subjectStyle = MaterialTheme.typography.bodyLarge
    val detailsStyle = MaterialTheme.typography.bodyMedium
    val subjectDetailsSpacing = 2.sp.nonScaledSp
    val subjectSpaceWidth = textMeasurer.measure(" ", subjectStyle).getHorizontalPosition(1, true)
    val detailsSpaceWidth = textMeasurer.measure(" ", detailsStyle).getHorizontalPosition(1, true)
    val detailsTextIndent = with(density) {
        (detailsStyle.fontSize.toPx() + detailsSpaceWidth).toSp()
    }
    val subjectTextIndent = with(density) {
        (detailsTextIndent.toPx() - (subjectStyle.fontSize * 1.1f).toPx() - subjectSpaceWidth).toSp()
    }
    val numberOffset = with(density) {
        ((detailsStyle.fontSize.toPx() - (subjectStyle.fontSize * 1.1f).toPx()) / 2 -
            subjectTextIndent.toPx()).toDp()
    }
    val numberShape = remember(shape.topStart) {
        LessonBadgeShape.copy(topStart = LessonBadgeOuterCorner(shape.topStart))
    }
    val typeShape = remember(shape.topEnd) {
        LessonBadgeShape.copy(topEnd = LessonBadgeOuterCorner(shape.topEnd))
    }
    val inlineContent = remember(numberOffset, numberShape) {
        createLessonInlineContent(numberOffset, numberShape)
    }

    AppCard(
        onClick = {
            if (!isExpandable) return@AppCard
            expanded = !expanded
        },
        shape = shape,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .padding(top = if (isFirst) 9.dp else 8.dp, bottom = 8.dp)
        ) {
            val lessonNumberId = when (lesson.startAt) {
                LocalTime(8, 20), LocalTime(8, 50) -> LESSON_1
                LocalTime(10, 5), LocalTime(10, 35) -> LESSON_2
                LocalTime(11, 50), LocalTime(12, 20) -> LESSON_3
                LocalTime(14, 0), LocalTime(14, 30) -> LESSON_4
                LocalTime(15, 45), LocalTime(16, 15) -> LESSON_5
                LocalTime(17, 30), LocalTime(18, 0) -> LESSON_6
                else -> null
            }
            LessonSubject(
                text = buildAnnotatedString {
                    lessonNumberId?.let {
                        appendInlineContent(it)
                        append('\u00A0')
                    }
                    append(lesson.subjectName)
                },
                style = subjectStyle.copy(
                    lineHeight = 20.sp,
                    textIndent = TextIndent(
                        firstLine = if (lessonNumberId != null) subjectTextIndent else detailsTextIndent,
                        restLine = detailsTextIndent,
                    ),
                ),
                placeholders = lessonNumberId?.let {
                    listOf(AnnotatedString.Range(inlineContent.getValue(it).placeholder, 0, 1))
                }.orEmpty(),
                inlineContent = inlineContent,
            ) {
                Text(
                    text = buildAnnotatedString {
                        append(
                            stringResource(
                                if (lesson.isLecture) {
                                    Res.string.feature_schedule_lecture_abbreviation
                                } else {
                                    Res.string.feature_schedule_practice_abbreviation
                                }
                            )
                        )
                        append(" ")
                        appendInlineContent(if (lesson.isLecture) OPEN_BOOK_ID else FLASK_ID)
                    },
                    style = detailsStyle,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = AppTheme.colorScheme.foreground2,
                    lineHeight = 12.sp,
                    maxLines = 1,
                    inlineContent = inlineContent,
                    modifier = Modifier
                        .background(AppTheme.colorScheme.background1Container, typeShape)
                        .padding(horizontal = 5.dp, vertical = 3.dp)
                )
            }

            Spacer(Modifier.height(with(density) { subjectDetailsSpacing.toDp() }))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = buildAnnotatedString {
                        if (lesson is LessonItem.Student) {
                            lesson.lesson.teacher.takeIf { it.isNotEmpty() }?.let { teacherName ->
                                withLink(
                                    LinkAnnotation.Clickable(
                                        tag = "teacher",
                                        linkInteractionListener = { onNavigateToTeacher() },
                                        styles = TextLinkStyles(
                                            style = detailsStyle.toSpanStyle().copy(
                                                color = AppTheme.colorScheme.foreground2,
                                                textDecoration = TextDecoration.None
                                            )
                                        )
                                    )
                                ) {
                                    appendInlineContent(PERSON_CARD_ID)
                                    append(" ")
                                    append(teacherName)
                                }
                                appendLine()
                            }
                        }
                        if (lesson.building.equals("ДОТ", true)) {
                            appendInlineContent(PC_ID)
                        } else {
                            appendInlineContent(BUILDING_ID)
                        }
                        append(" ")
                        append(localizedLocation(
                            building = lesson.building,
                            classroom = lesson.classroom
                        ))
                    },
                    lineHeight = 20.sp,
                    style = detailsStyle,
                    color = AppTheme.colorScheme.foreground2,
                    modifier = Modifier.weight(1f),
                    inlineContent = inlineContent
                )

                if (isExpandable) {
                    val rotation by animateFloatAsState(
                        if (expanded) -90f else 90f
                    )
                    Icon(
                        imageVector = Icons.ArrowSmall,
                        contentDescription = null,
                        tint = AppTheme.colorScheme.foreground2,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .rotate(rotation)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ),
            exit = shrinkVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
        ) {
            Column(
                Modifier
                    .padding(bottom = 12.dp)
            ) {
                PerfectDashedDivider(
                    dashColor = AppTheme.colorScheme.background2,
                    backgroundColor = AppTheme.colorScheme.background1
                )
                when (lesson) {
                    is LessonItem.Student -> {
                        lesson.lesson.teacherFullName?.let { teacherName ->
                            Spacer(Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(CircleShape)
                                    .clickable { onNavigateToTeacher() }
                                    .padding(horizontal = 12.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = teacherName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppTheme.colorScheme.foreground1,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.ArrowSmall,
                                    contentDescription = null,
                                    tint = AppTheme.colorScheme.foreground3,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    is LessonItem.Teacher -> {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            maxLines = if (expanded) Int.MAX_VALUE else 2,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .padding(horizontal = 12.dp)
                        ) {
                            lesson.lesson.groupNames.forEach { groupName ->
                                GroupName(name = groupName)
                            }
                        }
                    }
                }

                var showProgressBar by remember(date) {
                    val now = LocalDateTime.now()
                    val startTime = date.atTime(lesson.startAt)
                    val endTime = date.atTime(lesson.endAt)
                    mutableStateOf(now in startTime..endTime)
                }

                AnimatedVisibility(
                    visible = showProgressBar,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val now by observeTime { 1.seconds }
                    val startTime = date.atTime(lesson.startAt)
                    val endTime = date.atTime(lesson.endAt)

                    LaunchedEffect(now) {
                        if (now !in startTime..endTime) {
                            showProgressBar = false
                        }
                    }

                    TimeProgressBar(
                        startTime = startTime,
                        endTime = endTime,
                        currentTime = now,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .padding(horizontal = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonSubject(
    text: AnnotatedString,
    style: TextStyle,
    placeholders: List<AnnotatedString.Range<Placeholder>>,
    inlineContent: Map<String, InlineTextContent>,
    badge: @Composable () -> Unit,
) {
    val textMeasurer = rememberTextMeasurer()
    val color = AppTheme.colorScheme.foreground1
    SubcomposeLayout(Modifier.fillMaxWidth()) { constraints ->
        val badgePlaceable = subcompose("badge", badge).single().measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val firstLineWidth = (constraints.maxWidth - badgePlaceable.width - 8.dp.roundToPx())
            .coerceAtLeast(1)
        val firstLineConstraints = Constraints(maxWidth = firstLineWidth)
        val firstLineLayout = textMeasurer.measure(
            text = text,
            style = style,
            placeholders = placeholders,
            constraints = firstLineConstraints,
        )
        val lineEnd = firstLineLayout.getLineEnd(0)
        val visibleLineEnd = text.text.substring(0, lineEnd).trimEnd().length
        val firstLine = subcompose("firstLine") {
            Text(
                text = text.subSequence(0, visibleLineEnd),
                style = style,
                color = color,
                maxLines = 1,
                inlineContent = inlineContent,
            )
        }.single().measure(firstLineConstraints)
        val firstLineHeight = maxOf(firstLine.height, badgePlaceable.height)
        val continuation = if (lineEnd < text.length) {
            subcompose("continuation") {
                val indent = style.textIndent?.restLine ?: 0.sp
                Text(
                    text = text.subSequence(lineEnd, text.length),
                    style = style.copy(textIndent = TextIndent(indent, indent)),
                    color = color,
                    inlineContent = inlineContent,
                )
            }.single().measure(Constraints(maxWidth = constraints.maxWidth))
        } else {
            null
        }
        layout(constraints.maxWidth, firstLineHeight + (continuation?.height ?: 0)) {
            firstLine.placeRelative(0, 0)
            badgePlaceable.placeRelative(constraints.maxWidth - badgePlaceable.width, 0)
            continuation?.placeRelative(0, firstLineHeight)
        }
    }
}

@Composable
private fun LessonNumberSymbol(
    number: Int,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(
                color = AppTheme.colorScheme.background1Container,
                shape = shape
            )
    ) {
        Text(
            text = "$number",
            fontWeight = FontWeight.Medium,
            fontSize = 3.em,
            lineHeight = 1.em,
            maxLines = 1,
            color = AppTheme.colorScheme.foreground2
        )
    }
}

private val LessonBadgeShape = RoundedCornerShape(7.dp)

private data class LessonBadgeOuterCorner(val cardCorner: CornerSize) : CornerSize {
    override fun toPx(shapeSize: Size, density: Density): Float {
        val defaultRadius = LessonBadgeShape.topStart.toPx(shapeSize, density)
        val maxRadius = (shapeSize.minDimension - defaultRadius).coerceAtLeast(defaultRadius)
        val inset = with(density) { 10.dp.toPx() }
        return (cardCorner.toPx(shapeSize, density) - inset).coerceIn(defaultRadius, maxRadius)
    }
}

private const val BUILDING_ID = "building"
private const val PERSON_CARD_ID = "person_card"
private const val FLASK_ID = "flask"
private const val OPEN_BOOK_ID = "book"
private const val PC_ID = "devices"
private const val LESSON_1 = "lesson1"
private const val LESSON_2 = "lesson2"
private const val LESSON_3 = "lesson3"
private const val LESSON_4 = "lesson4"
private const val LESSON_5 = "lesson5"
private const val LESSON_6 = "lesson6"

private fun createLessonInlineContent(numberOffset: Dp, numberShape: RoundedCornerShape) = mapOf(
    BUILDING_ID to InlineTextContent(
        placeholder = Placeholder(
            width = 1.em,
            height = 1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        Icon(
            imageVector = Icons.Building,
            contentDescription = null,
            tint = AppTheme.colorScheme.foreground2,
            modifier = Modifier
        )
    },
    PERSON_CARD_ID to InlineTextContent(
        placeholder = Placeholder(
            width = 1.em,
            height = 1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        Icon(
            imageVector = Icons.Person,
            contentDescription = null,
            tint = AppTheme.colorScheme.foreground2,
            modifier = Modifier
        )
    },
    FLASK_ID to InlineTextContent(
        placeholder = Placeholder(
            width = .75.em,
            height = .75.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
        )
    ) {
        Icon(
            imageVector = Icons.Flask,
            contentDescription = null,
            tint = AppTheme.colorScheme.foreground2,
            modifier = Modifier
        )
    },
    OPEN_BOOK_ID to InlineTextContent(
        placeholder = Placeholder(
            width = .9.em,
            height = .9.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
        )
    ) {
        Icon(
            imageVector = Icons.OpenBook,
            contentDescription = null,
            tint = AppTheme.colorScheme.foreground2,
            modifier = Modifier
        )
    },
    PC_ID to InlineTextContent(
        placeholder = Placeholder(
            width = 1.em,
            height = 1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextBottom
        )
    ) {
        Icon(
            imageVector = Icons.Pc,
            contentDescription = null,
            tint = AppTheme.colorScheme.foreground2,
            modifier = Modifier
        )
    },
    LESSON_1 to InlineTextContent(
        placeholder = Placeholder(
            width = 1.1.em,
            height = 1.1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        LessonNumberSymbol(1, numberShape, Modifier.offset(x = numberOffset))
    },
    LESSON_2 to InlineTextContent(
        placeholder = Placeholder(
            width = 1.1.em,
            height = 1.1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        LessonNumberSymbol(2, numberShape, Modifier.offset(x = numberOffset))
    },
    LESSON_3 to InlineTextContent(
        placeholder = Placeholder(
            width = 1.1.em,
            height = 1.1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        LessonNumberSymbol(3, numberShape, Modifier.offset(x = numberOffset))
    },
    LESSON_4 to InlineTextContent(
        placeholder = Placeholder(
            width = 1.1.em,
            height = 1.1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        LessonNumberSymbol(4, numberShape, Modifier.offset(x = numberOffset))
    },
    LESSON_5 to InlineTextContent(
        placeholder = Placeholder(
            width = 1.1.em,
            height = 1.1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        LessonNumberSymbol(5, numberShape, Modifier.offset(x = numberOffset))
    },
    LESSON_6 to InlineTextContent(
        placeholder = Placeholder(
            width = 1.1.em,
            height = 1.1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        LessonNumberSymbol(6, numberShape, Modifier.offset(x = numberOffset))
    },
)
