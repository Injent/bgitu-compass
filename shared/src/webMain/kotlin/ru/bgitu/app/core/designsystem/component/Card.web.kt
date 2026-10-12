package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import ru.bgitu.app.core.designsystem.theme.AppStyleSheet
import ru.bgitu.app.core.designsystem.theme.WebTheme

data class WebCardShape(
    val topStart: CSSNumeric = 24.px,
    val topEnd: CSSNumeric = 24.px,
    val bottomStart: CSSNumeric = 24.px,
    val bottomEnd: CSSNumeric = 24.px
)

object AppWebCardDefaults {
    val SingleCard = WebCardShape(24.px, 24.px, 24.px, 24.px)
    val TopCard = WebCardShape(24.px, 24.px, 4.px, 4.px)
    val MiddleCard = WebCardShape(4.px, 4.px, 4.px, 4.px)
    val BottomCard = WebCardShape(4.px, 4.px, 24.px, 24.px)

    fun getVerticalListShape(index: Int, size: Int, inverted: Boolean = false): WebCardShape = when {
        size == 1 -> SingleCard
        index == 0 -> if (inverted) BottomCard else TopCard
        index == size - 1 -> if (inverted) TopCard else BottomCard
        else -> MiddleCard
    }
}

@Composable
fun AppCardWeb(
    shape: WebCardShape = AppWebCardDefaults.SingleCard,
    onClick: (() -> Unit)? = null,
    backgroundColor: CSSColorValue? = null,
    darkTheme: Boolean = false,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val bg = backgroundColor ?: if (darkTheme) WebTheme.background1Dark else WebTheme.background1Light
    val fg = if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light

    Div(
        attrs = {
            classes(AppStyleSheet.cardBase)
            style {
                backgroundColor(bg)
                color(fg)
                borderRadius(shape.topStart, shape.topEnd, shape.bottomEnd, shape.bottomStart)
                if (onClick != null && enabled) {
                    cursor("pointer")
                }
                if (!enabled) {
                    opacity(0.6)
                }
            }
            if (onClick != null && enabled) {
                onClick { onClick() }
            }
        }
    ) {
        content()
    }
}
