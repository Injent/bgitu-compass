package ru.bgitu.app.feature.schedule.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalTime
import kotlinx.datetime.format.char
import org.jetbrains.compose.resources.stringResource
import ru.bgitu.app.core.designsystem.icon.ArrowSmall
import ru.bgitu.app.core.designsystem.icon.Icons
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.core.utilui.observeTime
import ru.bgitu.app.resources.*
import kotlin.time.Duration.Companion.seconds

@Composable
fun BellSchedule(
    listState: LazyListState,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibilityState = remember { MutableTransitionState(expanded) }
    visibilityState.targetState = expanded
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) -90f else 90f,
        label = "bellScheduleArrowRotation"
    )

    LaunchedEffect(expanded, listState) {
        if (expanded) {
            listState.scroll {
                snapshotFlow {
                    listState.layoutInfo to (visibilityState.isIdle && visibilityState.currentState)
                }.first { (layout, finished) ->
                    val item = layout.visibleItemsInfo.lastOrNull {
                        it.index == layout.totalItemsCount - 1
                    }
                    if (item != null) {
                        val visibleBottom = layout.viewportEndOffset - layout.afterContentPadding
                        val overflow = item.offset + item.size - visibleBottom
                        if (overflow > 0) {
                            scrollBy(overflow.toFloat())
                        }
                    }
                    finished
                }
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        TextButton(
            onClick = { onExpandedChange(!expanded) }
        ) {
            Text(
                text = buildAnnotatedString {
                    append(stringResource(Res.string.feature_schedule_bellSchedule))
                    append(" ")
                    appendInlineContent(BELL_SCHEDULE_ARROW_ID, " ")
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = AppTheme.colorScheme.foreground2,
                textAlign = TextAlign.Center,
                inlineContent = mapOf(
                    BELL_SCHEDULE_ARROW_ID to InlineTextContent(
                        placeholder = Placeholder(
                            width = 1.5.em,
                            height = 1.5.em,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        )
                    ) {
                        Icon(
                            imageVector = Icons.ArrowSmall,
                            contentDescription = null,
                            tint = AppTheme.colorScheme.foreground2,
                            modifier = Modifier.fillMaxSize().graphicsLayer {
                                rotationZ = arrowRotation
                            }
                        )
                    }
                )
            )
        }
        AnimatedVisibility(
            visibleState = visibilityState,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
        ) {
            val now by observeTime { 1.seconds }
            val firstHighlightedIndex = bellSchedule.indexOfFirst { now.time < it.first.endAt }
            val secondHighlightedIndex = bellSchedule.indexOfFirst { now.time < it.second.endAt }
            val tableShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .widthIn(max = 280.dp)
                    .fillMaxWidth()
                    .border(1.dp, AppTheme.colorScheme.stroke2, tableShape)
                    .clip(tableShape)
                    .background(
                        lerp(
                            AppTheme.colorScheme.background2,
                            AppTheme.colorScheme.background1,
                            0.5f
                        )
                    )
            ) {
                BellScheduleRow(
                    first = stringResource(Res.string.feature_schedule_bellSchedule_building, 1),
                    second = stringResource(Res.string.feature_schedule_bellSchedule_building, 2),
                    bold = true,
                    modifier = Modifier.background(AppTheme.colorScheme.background1)
                )
                HorizontalDivider(color = AppTheme.colorScheme.stroke2)
                bellSchedule.forEachIndexed { index, (first, second) ->
                    if (index == 0) {
                        VerticalDivider(
                            color = AppTheme.colorScheme.stroke2,
                            modifier = Modifier.height(4.dp).align(Alignment.CenterHorizontally),
                        )
                    }

                    BellScheduleRow(
                        first = first.label,
                        second = second.label,
                        firstHighlighted = index == firstHighlightedIndex,
                        secondHighlighted = index == secondHighlightedIndex
                    )

                    if (index == bellSchedule.lastIndex) {
                        VerticalDivider(
                            color = AppTheme.colorScheme.stroke2,
                            modifier = Modifier.height(4.dp).align(Alignment.CenterHorizontally),
                        )
                    }
                }
            }
        }
    }
}

private const val BELL_SCHEDULE_ARROW_ID = "bell_schedule_arrow"

@Composable
private fun BellScheduleRow(
    first: String,
    second: String,
    bold: Boolean = false,
    firstHighlighted: Boolean = false,
    secondHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val textStyle = MaterialTheme.typography.bodyMedium.copy(
        lineHeight = 16.sp
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min)
    ) {
        Text(
            text = first,
            style = textStyle,
            color = if (firstHighlighted) AppTheme.colorScheme.brand else AppTheme.colorScheme.foreground2,
            fontWeight = if (bold || firstHighlighted) FontWeight.Medium else FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 4.dp)
        )

        VerticalDivider(
            color = AppTheme.colorScheme.stroke2,
            modifier = Modifier.fillMaxHeight()
        )

        Text(
            text = second,
            style = textStyle,
            color = if (secondHighlighted) AppTheme.colorScheme.brand else AppTheme.colorScheme.foreground2,
            fontWeight = if (bold || secondHighlighted) FontWeight.Medium else FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 4.dp)
        )
    }
}

private val bellTimeFormat = LocalTime.Format {
    hour()
    char(':')
    minute()
}

private data class BellPeriod(val startAt: LocalTime, val endAt: LocalTime) {
    val label = "${bellTimeFormat.format(startAt)} – ${bellTimeFormat.format(endAt)}"
}

private val bellSchedule = listOf(
    BellPeriod(LocalTime(8, 20), LocalTime(9, 55)) to BellPeriod(LocalTime(8, 50), LocalTime(10, 25)),
    BellPeriod(LocalTime(10, 5), LocalTime(11, 40)) to BellPeriod(LocalTime(10, 35), LocalTime(12, 10)),
    BellPeriod(LocalTime(11, 50), LocalTime(13, 25)) to BellPeriod(LocalTime(12, 20), LocalTime(13, 55)),
    BellPeriod(LocalTime(14, 0), LocalTime(15, 35)) to BellPeriod(LocalTime(14, 30), LocalTime(16, 5)),
    BellPeriod(LocalTime(15, 45), LocalTime(17, 20)) to BellPeriod(LocalTime(16, 15), LocalTime(17, 50)),
    BellPeriod(LocalTime(17, 30), LocalTime(19, 5)) to BellPeriod(LocalTime(18, 0), LocalTime(19, 35))
)
