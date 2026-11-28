package ru.bgitu.app.core.utilui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink

internal fun formatTextWithLinks(
    text: String,
    linkColor: Color,
    openBrowser: (String) -> Unit,
): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    UrlPattern.findAll(text).forEach { match ->
        val link = match.value.trimUrlPunctuation()
        val url = if (link.startsWith("http://", ignoreCase = true) ||
            link.startsWith("https://", ignoreCase = true)) {
            link
        } else {
            "https://$link"
        }
        append(text.substring(cursor, match.range.first))
        withLink(
            LinkAnnotation.Url(
                url = url,
                styles = TextLinkStyles(style = SpanStyle(color = linkColor)),
                linkInteractionListener = { openBrowser(url) },
            )
        ) {
            append(if (link.startsWith("https://", ignoreCase = true)) link.drop(8) else link)
        }
        cursor = match.range.first + link.length
    }
    append(text.substring(cursor))
}

private fun String.trimUrlPunctuation(): String {
    var link = trimEnd('.', ',', ';', ':', '!', '?', '…')
    while (link.isNotEmpty()) {
        val closing = link.last()
        val opening = when (closing) {
            ')' -> '('
            ']' -> '['
            '}' -> '{'
            else -> break
        }
        if (link.count { it == closing } <= link.count { it == opening }) break
        link = link.dropLast(1).trimEnd('.', ',', ';', ':', '!', '?', '…')
    }
    return link
}

private val UrlPattern = Regex(
    """(?<![\w@./-])(?:https?://[^\s<>"'«»]+|(?:[\p{L}\d](?:[\p{L}\d-]*[\p{L}\d])?\.)+[\p{L}]{2,}(?::\d+)?(?:[/?#][^\s<>"'«»]*)?)""",
    RegexOption.IGNORE_CASE,
)
