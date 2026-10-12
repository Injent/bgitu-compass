package ru.bgitu.app.core.designsystem.theme

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Style

object WebTheme {
    val brandLight = Color("#007afe")
    val brandDark = Color("#5696fd")
    val background1Light = Color("#ffffff")
    val background1Dark = Color("#25262b")
    val background2Light = Color("#edeef2")
    val background2Dark = Color("#17181c")
    val foreground1Light = Color("#0c0d0f")
    val foreground1Dark = Color("#d1d1d1")
    val foreground2Light = Color("#78797b")
    val foreground2Dark = Color("#ababab")
    val stroke1Light = Color("#808281")
    val stroke1Dark = Color("#414046")
    val destructive = Color("#ea3f48")
}

object AppStyleSheet : StyleSheet() {
    val buttonBase by style {
        border(0.px)
        outline("none")
        cursor("pointer")
        property("display", "inline-flex")
        alignItems(AlignItems.Center)
        justifyContent(JustifyContent.Center)
        borderRadius(50.px)
        fontFamily("system-ui", "-apple-system", "sans-serif")
        fontWeight("500")
        fontSize(14.px)
        boxSizing("border-box")
        userSelect("none")
        transition("background-color 0.2s, opacity 0.2s")
    }

    val cardBase by style {
        boxSizing("border-box")
        display(DisplayStyle.Flex)
        flexDirection(FlexDirection.Column)
        overflow("hidden")
        transition("background-color 0.2s, border-radius 0.2s")
    }

    val flexRow by style {
        display(DisplayStyle.Flex)
        flexDirection(FlexDirection.Row)
        alignItems(AlignItems.Center)
    }

    val flexColumn by style {
        display(DisplayStyle.Flex)
        flexDirection(FlexDirection.Column)
    }
}

@Composable
fun AppWebThemeStyle() {
    Style(AppStyleSheet)
}
