package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import ru.bgitu.app.core.designsystem.theme.WebTheme

@Composable
fun AppSearchBarWeb(
    value: String,
    onValueChange: (String) -> Unit,
    placeholderText: String = "",
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
    darkTheme: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val bg = if (darkTheme) WebTheme.background1Dark else WebTheme.background1Light
    val fg = if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light

    Div(
        attrs = {
            style {
                display(DisplayStyle.Flex)
                flexDirection(FlexDirection.Row)
                alignItems(AlignItems.Center)
                height(48.px)
                borderRadius(24.px)
                backgroundColor(bg)
                padding(0.px, 16.px)
                gap(8.px)
                boxSizing("border-box")
                if (readOnly && onClick != null) {
                    cursor("pointer")
                }
            }
            if (readOnly && onClick != null) {
                onClick { onClick() }
            }
        }
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }

        Input(
            type = InputType.Search,
            attrs = {
                value(value)
                placeholder(placeholderText)
                if (readOnly) attr("readonly", "")
                style {
                    flex(1)
                    border(0.px)
                    outline("none")
                    backgroundColor(Color.transparent)
                    color(fg)
                    fontSize(16.px)
                    fontFamily("system-ui", "sans-serif")
                }
                onInput { event ->
                    if (!readOnly) {
                        onValueChange(event.value)
                    }
                }
            }
        )

        if (trailingIcon != null) {
            trailingIcon()
        }
    }
}
