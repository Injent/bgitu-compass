package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Button
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.transition
import ru.bgitu.app.core.designsystem.theme.userSelect

@Composable
fun AppSelectableChipWeb(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    darkTheme: Boolean = false
) {
    val bg = if (selected) {
        if (darkTheme) WebTheme.brandDark else WebTheme.brandLight
    } else {
        if (darkTheme) WebTheme.background1Dark else WebTheme.background2Light
    }

    val fg = if (selected) Color.white else if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light

    Button(
        attrs = {
            style {
                backgroundColor(bg)
                color(fg)
                border(0.px)
                borderRadius(if (selected) 8.px else 16.px)
                padding(6.px, 14.px)
                fontSize(13.px)
                fontWeight(if (selected) "600" else "400")
                cursor("pointer")
                transition("all 0.2s ease")
                userSelect("none")
            }
            onClick { onClick() }
        }
    ) {
        org.jetbrains.compose.web.dom.Text(label)
    }
}
