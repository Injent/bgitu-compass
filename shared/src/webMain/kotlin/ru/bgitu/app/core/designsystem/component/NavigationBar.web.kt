@file:OptIn(org.jetbrains.compose.web.ExperimentalComposeWebApi::class)

package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Nav
import org.jetbrains.compose.web.dom.Span
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.boxShadow
import ru.bgitu.app.core.designsystem.theme.transition
import ru.bgitu.app.core.designsystem.theme.userSelect
import ru.bgitu.app.core.designsystem.theme.zIndex

@Composable
fun AppNavigationBarWeb(
    darkTheme: Boolean = false,
    tabs: @Composable () -> Unit
) {
    val bg = if (darkTheme) WebTheme.background1Dark else WebTheme.background1Light
    val border = if (darkTheme) WebTheme.stroke1Dark else WebTheme.stroke1Light

    Nav(
        attrs = {
            style {
                position(Position.Fixed)
                bottom(16.px)
                left(50.percent)
                transform { translateX((-50).percent) }
                display(DisplayStyle.Flex)
                flexDirection(FlexDirection.Row)
                alignItems(AlignItems.Center)
                justifyContent(JustifyContent.SpaceAround)
                backgroundColor(bg)
                borderRadius(50.px)
                padding(4.px, 16.px)
                border(1.px, LineStyle.Solid, border)
                boxShadow("0 4px 16px rgba(0,0,0,0.15)")
                zIndex(200)
            }
        }
    ) {
        tabs()
    }
}

@Composable
fun AppNavItemWeb(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    darkTheme: Boolean = false,
    icon: (@Composable () -> Unit)? = null
) {
    val activeColor = if (darkTheme) WebTheme.brandDark else WebTheme.brandLight
    val inactiveColor = if (darkTheme) WebTheme.foreground2Dark else WebTheme.foreground2Light

    Div(
        attrs = {
            style {
                display(DisplayStyle.Flex)
                flexDirection(FlexDirection.Column)
                alignItems(AlignItems.Center)
                justifyContent(JustifyContent.Center)
                padding(8.px, 12.px)
                cursor("pointer")
                color(if (selected) activeColor else inactiveColor)
                transition("color 0.2s, transform 0.2s")
                userSelect("none")
            }
            onClick { onClick() }
        }
    ) {
        icon?.invoke()
        Span(
            attrs = {
                style {
                    fontSize(11.px)
                    fontWeight(if (selected) "600" else "400")
                    marginTop(2.px)
                }
            }
        ) {
            org.jetbrains.compose.web.dom.Text(label)
        }
    }
}
