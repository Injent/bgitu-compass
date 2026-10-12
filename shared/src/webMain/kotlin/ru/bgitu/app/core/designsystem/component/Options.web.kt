package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.max
import org.jetbrains.compose.web.attributes.min
import org.jetbrains.compose.web.attributes.step
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Span
import ru.bgitu.app.core.designsystem.theme.WebTheme

@Composable
fun SwitchableOptionWeb(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: WebCardShape = AppWebCardDefaults.SingleCard,
    darkTheme: Boolean = false,
    description: String? = null,
    enabled: Boolean = true
) {
    AppCardWeb(
        shape = shape,
        onClick = { if (enabled) onCheckedChange(!checked) },
        darkTheme = darkTheme,
        enabled = enabled
    ) {
        Div(
            attrs = {
                style {
                    display(DisplayStyle.Flex)
                    flexDirection(FlexDirection.Row)
                    alignItems(AlignItems.Center)
                    justifyContent(JustifyContent.SpaceBetween)
                    padding(16.px)
                    width(100.percent)
                    boxSizing("border-box")
                }
            }
        ) {
            Div(
                attrs = {
                    style {
                        display(DisplayStyle.Flex)
                        flexDirection(FlexDirection.Column)
                        gap(4.px)
                    }
                }
            ) {
                Span(
                    attrs = {
                        style {
                            fontWeight("500")
                            fontSize(16.px)
                        }
                    }
                ) {
                    org.jetbrains.compose.web.dom.Text(title)
                }
                description?.let {
                    Span(
                        attrs = {
                            style {
                                fontSize(13.px)
                                opacity(0.7)
                            }
                        }
                    ) {
                        org.jetbrains.compose.web.dom.Text(it)
                    }
                }
            }

            AppSwitchWeb(
                checked = checked,
                onCheckedChange = onCheckedChange,
                darkTheme = darkTheme,
                enabled = enabled
            )
        }
    }
}

@Composable
fun SliderOptionWeb(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    min: Float = 0f,
    max: Float = 100f,
    step: Float = 1f,
    darkTheme: Boolean = false,
    shape: WebCardShape = AppWebCardDefaults.SingleCard
) {
    AppCardWeb(
        shape = shape,
        darkTheme = darkTheme
    ) {
        Div(
            attrs = {
                style {
                    display(DisplayStyle.Flex)
                    flexDirection(FlexDirection.Column)
                    padding(16.px)
                    gap(8.px)
                    width(100.percent)
                    boxSizing("border-box")
                }
            }
        ) {
            Span(
                attrs = {
                    style {
                        fontWeight("500")
                        fontSize(16.px)
                    }
                }
            ) {
                org.jetbrains.compose.web.dom.Text(title)
            }

            Input(
                type = InputType.Range,
                attrs = {
                    value(value.toString())
                    min(min.toString())
                    max(max.toString())
                    step(step)
                    style {
                        width(100.percent)
                        cursor("pointer")
                    }
                    onInput { event ->
                        event.value?.toString()?.toFloatOrNull()?.let(onValueChange)
                    }
                }
            )
        }
    }
}
