package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Button
import ru.bgitu.app.core.designsystem.theme.WebTheme

@Composable
fun BackButtonWeb(
    onClick: () -> Unit,
    darkTheme: Boolean = false
) {
    val fg = if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light

    Button(
        attrs = {
            style {
                border(0.px)
                backgroundColor(Color.transparent)
                color(fg)
                cursor("pointer")
                padding(8.px)
                borderRadius(50.percent)
                property("display", "inline-flex")
                alignItems(AlignItems.Center)
                justifyContent(JustifyContent.Center)
            }
            onClick { onClick() }
        }
    ) {
        org.jetbrains.compose.web.dom.Text("←")
    }
}
