package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Button
import ru.bgitu.app.core.designsystem.theme.AppStyleSheet
import ru.bgitu.app.core.designsystem.theme.WebTheme

@Composable
fun AppContentButtonWeb(
    onClick: () -> Unit,
    type: ButtonType = ButtonType.PRIMARY,
    enabled: Boolean = true,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val bgColor = when (type) {
        ButtonType.PRIMARY -> if (darkTheme) WebTheme.brandDark else WebTheme.brandLight
        else -> if (darkTheme) WebTheme.background1Dark else WebTheme.background2Light
    }
    val fgColor = when (type) {
        ButtonType.PRIMARY -> Color.white
        ButtonType.SECONDARY -> if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light
        ButtonType.DESTRUCTIVE -> WebTheme.destructive
    }

    Button(
        attrs = {
            classes(AppStyleSheet.buttonBase)
            style {
                backgroundColor(bgColor)
                color(fgColor)
                padding(13.px, 20.px)
                if (!enabled) {
                    opacity(0.75)
                    cursor("not-allowed")
                }
            }
            if (enabled) {
                onClick { onClick() }
            }
        }
    ) {
        content()
    }
}
