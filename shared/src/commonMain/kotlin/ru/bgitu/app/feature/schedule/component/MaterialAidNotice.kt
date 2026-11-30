package ru.bgitu.app.feature.schedule.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import ru.bgitu.app.core.data.profkom.ReceptionOnDate
import ru.bgitu.app.core.data.profkom.materialAidCommentOn
import ru.bgitu.app.core.designsystem.icon.Calendar16
import ru.bgitu.app.core.designsystem.icon.Icons
import ru.bgitu.app.core.designsystem.icon.MaterialSupport
import ru.bgitu.app.core.designsystem.icon.Time16
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.core.network.model.DayRangeDto
import ru.bgitu.app.core.network.model.ScheduleConfigDto
import ru.bgitu.app.core.utilui.formatTextWithLinks
import ru.bgitu.app.platform.rememberOpenBrowser
import ru.bgitu.app.resources.Res
import ru.bgitu.app.resources.feature_notifications_moreDetails
import ru.bgitu.app.resources.feature_schedule_materialAid

@Composable
fun MaterialAidNotice(
    config: ScheduleConfigDto,
    reception: ReceptionOnDate,
    modifier: Modifier = Modifier,
) {
    val schedule = config.schedules.materialAid
    val date = reception.date
    val comment = config.materialAidCommentOn(date)
    val detailsUrl = schedule.default.detailsUrl?.trim()?.takeIf { it.isNotEmpty() }
    val openBrowser = rememberOpenBrowser()
    val brandColor = AppTheme.colorScheme.brand
    val commentText = remember(comment, brandColor, openBrowser) {
        comment?.let { formatTextWithLinks(it, brandColor, openBrowser) }
    }
    val range = schedule.overrides[date.toString().dropLast(3)]?.dayRange
        ?: schedule.default.months.getValue(date.month.name).dayRange
    val text = buildAnnotatedString {
        appendInlineContent("calendar", " ")
        append(' ')
        append(formatReceptionDateRange(date, range, Locale.current))
        append('\n')
        appendInlineContent("time", " ")
        append(" ${requireNotNull(reception.from)} – ${requireNotNull(reception.to)}")
    }
    Column(
        modifier = modifier
            .border(
                width = 1.2.dp,
                color = AppTheme.colorScheme.stroke2,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(
                top = 12.dp,
                start = 16.dp,
                bottom = 12.dp
            ),
    ) {
        Row {
            Icon(
                imageVector = Icons.MaterialSupport,
                tint = AppTheme.colorScheme.foreground1,
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.CenterVertically)
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                BasicText(
                    text = stringResource(Res.string.feature_schedule_materialAid),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colorScheme.foreground1
                    ),
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 10.sp,
                        maxFontSize = MaterialTheme.typography.bodyMedium.fontSize
                    )
                )
                Text(
                    text = text,
                    inlineContent = materialAidInlineContent,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppTheme.colorScheme.foreground1
                )
            }
            if (detailsUrl != null) {
                TextButton(
                    onClick = { openBrowser(detailsUrl) },
                    colors = ButtonDefaults.textButtonColors(contentColor = brandColor),
                    modifier = Modifier
                        .sizeIn(minWidth = 104.dp, minHeight = 48.dp)
                        .align(Alignment.CenterVertically)
                ) {
                    BasicText(
                        text = stringResource(Res.string.feature_notifications_moreDetails),
                        style = LocalTextStyle.current.copy(color = LocalContentColor.current),
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 10.sp,
                            maxFontSize = LocalTextStyle.current.fontSize,
                        ),
                    )
                }
            }
        }
        if (commentText != null) {
            Text(
                text = commentText,
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.colorScheme.foreground1,
                maxLines = 4,
                modifier = Modifier.padding(start = 40.dp, end = 16.dp)
            )
        }
    }
}

internal fun formatReceptionDateRange(date: LocalDate, range: DayRangeDto, locale: Locale): String {
    val month = if (locale.language == "ru") {
        listOf(
            "января", "февраля", "марта", "апреля", "мая", "июня",
            "июля", "августа", "сентября", "октября", "ноября", "декабря"
        )[date.month.ordinal]
    } else {
        listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )[date.month.ordinal]
    }
    return "${range.from} – ${range.to.toString().padStart(2, '0')} $month"
}

private val materialAidInlineContent = mapOf(
    "calendar" to Icons.Calendar16,
    "time" to Icons.Time16,
).mapValues { (_, icon) ->
    InlineTextContent(
        Placeholder(16.sp, 16.sp, PlaceholderVerticalAlign.Center)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppTheme.colorScheme.foreground1,
        )
    }
}
