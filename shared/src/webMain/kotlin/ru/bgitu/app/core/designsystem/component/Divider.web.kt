package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.borderTop

@Composable
fun AppDividerWeb(
    darkTheme: Boolean = false,
    thickness: CSSNumeric = 1.px
) {
    val color = if (darkTheme) WebTheme.stroke1Dark else WebTheme.stroke1Light
    Div(
        attrs = {
            style {
                width(100.percent)
                height(thickness)
                backgroundColor(color)
            }
        }
    )
}

@Composable
fun AppVerticalDividerWeb(
    darkTheme: Boolean = false,
    thickness: CSSNumeric = 1.px
) {
    val color = if (darkTheme) WebTheme.stroke1Dark else WebTheme.stroke1Light
    Div(
        attrs = {
            style {
                height(100.percent)
                width(thickness)
                backgroundColor(color)
            }
        }
    )
}

@Composable
fun PerfectDashedDividerWeb(
    dashColor: CSSColorValue,
    backgroundColor: CSSColorValue,
    thickness: CSSNumeric = 2.px
) {
    Div(
        attrs = {
            style {
                width(100.percent)
                height(thickness)
                backgroundColor(backgroundColor)
                borderTop(thickness, LineStyle.Dashed, dashColor)
            }
        }
    )
}
