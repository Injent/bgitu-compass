package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Header
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.zIndex

@Composable
fun AppToolbarWeb(
    title: @Composable () -> Unit,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    darkTheme: Boolean = false
) {
    val bg = if (darkTheme) WebTheme.background2Dark else WebTheme.background2Light
    val fg = if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light

    Header(
        attrs = {
            style {
                display(DisplayStyle.Flex)
                flexDirection(FlexDirection.Row)
                alignItems(AlignItems.Center)
                justifyContent(JustifyContent.SpaceBetween)
                height(56.px)
                backgroundColor(bg)
                color(fg)
                padding(0.px, 16.px)
                boxSizing("border-box")
                position(Position.Sticky)
                top(0.px)
                zIndex(100)
            }
        }
    ) {
        Div(
            attrs = {
                style {
                    display(DisplayStyle.Flex)
                    alignItems(AlignItems.Center)
                    gap(12.px)
                }
            }
        ) {
            navigationIcon?.invoke()
            title()
        }

        Div(
            attrs = {
                style {
                    display(DisplayStyle.Flex)
                    alignItems(AlignItems.Center)
                    gap(8.px)
                }
            }
        ) {
            actions?.invoke()
        }
    }
}
