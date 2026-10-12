package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import ru.bgitu.app.core.designsystem.theme.WebTheme

@Composable
fun StatusCardWeb(
    title: String,
    description: String? = null,
    darkTheme: Boolean = false,
    icon: (@Composable () -> Unit)? = null
) {
    AppCardWeb(
        shape = AppWebCardDefaults.SingleCard,
        darkTheme = darkTheme
    ) {
        Div(
            attrs = {
                style {
                    display(DisplayStyle.Flex)
                    flexDirection(FlexDirection.Column)
                    alignItems(AlignItems.Center)
                    justifyContent(JustifyContent.Center)
                    padding(24.px)
                    minHeight(200.px)
                    gap(12.px)
                    textAlign("center")
                }
            }
        ) {
            icon?.invoke()

            P(
                attrs = {
                    style {
                        margin(0.px)
                        fontSize(16.px)
                        fontWeight("500")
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
                            fontSize(12.px)
                            opacity(0.7)
                            fontFamily("monospace")
                            backgroundColor(if (darkTheme) WebTheme.background2Dark else WebTheme.background2Light)
                            padding(8.px)
                            borderRadius(12.px)
                        }
                    }
                ) {
                    org.jetbrains.compose.web.dom.Text(it)
                }
            }
        }
    }
}
