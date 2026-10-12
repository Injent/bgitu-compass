package ru.bgitu.app.core.designsystem.theme

import org.jetbrains.compose.web.css.*

fun StyleScope.zIndex(value: Int) {
    property("z-index", value)
}

fun StyleScope.userSelect(value: String) {
    property("user-select", value)
}

fun StyleScope.transition(value: String) {
    property("transition", value)
}

fun StyleScope.boxShadow(value: String) {
    property("box-shadow", value)
}

fun StyleScope.textTransform(value: String) {
    property("text-transform", value)
}

fun StyleScope.borderTop(width: CSSNumeric, style: LineStyle, color: CSSColorValue) {
    property("border-top", "$width ${style.value} $color")
}
