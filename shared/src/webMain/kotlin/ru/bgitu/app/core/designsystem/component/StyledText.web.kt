package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.textTransform
import ru.bgitu.app.core.designsystem.theme.userSelect

@Composable
fun GroupStyledTextWeb(
    text: String,
    darkTheme: Boolean = false,
    topPadding: CSSNumeric = 24.px,
    bottomPadding: CSSNumeric = 10.px,
    startPadding: CSSNumeric = 8.px
) {
    val color = if (darkTheme) WebTheme.foreground2Dark else WebTheme.foreground2Light

    Div(
        attrs = {
            style {
                color(color)
                fontSize(14.px)
                fontWeight("600")
                padding(topPadding, 20.px, bottomPadding, startPadding)
                textTransform("uppercase")
                letterSpacing(0.5.px)
                userSelect("none")
            }
        }
    ) {
        org.jetbrains.compose.web.dom.Text(text)
    }
}
