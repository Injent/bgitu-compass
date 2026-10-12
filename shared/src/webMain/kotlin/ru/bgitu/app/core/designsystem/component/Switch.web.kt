package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.boxShadow
import ru.bgitu.app.core.designsystem.theme.transition
import ru.bgitu.app.core.designsystem.theme.userSelect

@Composable
fun AppSwitchWeb(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    darkTheme: Boolean = false,
    enabled: Boolean = true
) {
    val trackColor = if (checked) {
        if (darkTheme) WebTheme.brandDark else WebTheme.brandLight
    } else {
        if (darkTheme) WebTheme.background2Dark else WebTheme.background2Light
    }
    val thumbColor = if (checked) Color.white else if (darkTheme) WebTheme.stroke1Dark else WebTheme.stroke1Light

    Label(
        attrs = {
            style {
                property("display", "inline-flex")
                alignItems(AlignItems.Center)
                cursor(if (enabled) "pointer" else "not-allowed")
                userSelect("none")
                position(Position.Relative)
                width(52.px)
                height(32.px)
                backgroundColor(trackColor)
                borderRadius(16.px)
                transition("background-color 0.2s")
                if (!enabled) opacity(0.5)
            }
        }
    ) {
        Input(
            type = InputType.Checkbox,
            attrs = {
                checked(checked)
                style {
                    display(DisplayStyle.None)
                }
                onChange { event ->
                    if (enabled) {
                        onCheckedChange(event.value)
                    }
                }
            }
        )
        Div(
            attrs = {
                style {
                    position(Position.Absolute)
                    top(4.px)
                    left(if (checked) 24.px else 4.px)
                    width(24.px)
                    height(24.px)
                    borderRadius(50.percent)
                    backgroundColor(thumbColor)
                    transition("left 0.2s ease, background-color 0.2s")
                    boxShadow("0 2px 4px rgba(0,0,0,0.2)")
                }
            }
        )
    }
}
