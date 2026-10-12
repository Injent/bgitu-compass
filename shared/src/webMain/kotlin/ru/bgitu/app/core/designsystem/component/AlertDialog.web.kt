package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.P
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.zIndex

@Composable
fun AppAlertDialogWeb(
    title: String,
    onDismissRequest: () -> Unit,
    description: String? = null,
    darkTheme: Boolean = false,
    buttons: @Composable () -> Unit
) {
    val bg = if (darkTheme) WebTheme.background1Dark else WebTheme.background1Light
    val fg = if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light

    // Modal Backdrop Overlay
    Div(
        attrs = {
            style {
                position(Position.Fixed)
                top(0.px)
                left(0.px)
                width(100.vw)
                height(100.vh)
                backgroundColor(rgba(0, 0, 0, 0.5))
                display(DisplayStyle.Flex)
                alignItems(AlignItems.Center)
                justifyContent(JustifyContent.Center)
                zIndex(1000)
            }
            onClick { onDismissRequest() }
        }
    ) {
        // Modal Content Box
        Div(
            attrs = {
                style {
                    backgroundColor(bg)
                    color(fg)
                    borderRadius(34.px)
                    padding(24.px)
                    maxWidth(400.px)
                    width(90.percent)
                    boxSizing("border-box")
                    display(DisplayStyle.Flex)
                    flexDirection(FlexDirection.Column)
                    gap(16.px)
                }
                onClick { event -> event.stopPropagation() }
            }
        ) {
            H3(
                attrs = {
                    style {
                        margin(0.px)
                        fontSize(18.px)
                        fontWeight("600")
                    }
                }
            ) {
                org.jetbrains.compose.web.dom.Text(title)
            }

            description?.let {
                P(
                    attrs = {
                        style {
                            margin(0.px)
                            fontSize(14.px)
                            opacity(0.8)
                        }
                    }
                ) {
                    org.jetbrains.compose.web.dom.Text(it)
                }
            }

            Div(
                attrs = {
                    style {
                        display(DisplayStyle.Flex)
                        justifyContent(JustifyContent.FlexEnd)
                        gap(8.px)
                        marginTop(12.px)
                    }
                }
            ) {
                buttons()
            }
        }
    }
}
