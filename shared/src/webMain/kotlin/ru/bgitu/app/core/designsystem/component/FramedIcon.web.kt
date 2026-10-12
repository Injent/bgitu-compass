package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div

@Composable
fun FramedIconWeb(
    containerColor: CSSColorValue,
    borderRadiusValue: CSSNumeric = 50.percent,
    icon: @Composable () -> Unit
) {
    Div(
        attrs = {
            style {
                width(48.px)
                height(48.px)
                borderRadius(borderRadiusValue)
                backgroundColor(containerColor)
                display(DisplayStyle.Flex)
                alignItems(AlignItems.Center)
                justifyContent(JustifyContent.Center)
                boxSizing("border-box")
            }
        }
    ) {
        icon()
    }
}
