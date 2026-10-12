package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.transition
import ru.bgitu.app.core.designsystem.theme.userSelect

@Composable
fun AppTabWeb(
    selected: Boolean,
    onClick: () -> Unit,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val fgColor = if (selected) {
        if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light
    } else {
        if (darkTheme) WebTheme.foreground2Dark else WebTheme.foreground2Light
    }

    Div(
        attrs = {
            style {
                property("display", "inline-flex")
                alignItems(AlignItems.Center)
                justifyContent(JustifyContent.Center)
                padding(8.px, 16.px)
                height(44.px)
                borderRadius(16.px)
                cursor("pointer")
                color(fgColor)
                fontWeight(if (selected) "600" else "400")
                userSelect("none")
                transition("color 0.2s, background-color 0.2s")
            }
            onClick { onClick() }
        }
    ) {
        content()
    }
}

@Composable
fun AppTabRowWeb(
    content: @Composable () -> Unit
) {
    Div(
        attrs = {
            style {
                display(DisplayStyle.Flex)
                flexDirection(FlexDirection.Row)
                alignItems(AlignItems.Center)
                gap(8.px)
                overflowX("auto")
            }
        }
    ) {
        content()
    }
}
