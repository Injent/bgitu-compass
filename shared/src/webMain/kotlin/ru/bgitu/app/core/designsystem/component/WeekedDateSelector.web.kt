package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Span
import ru.bgitu.app.core.designsystem.theme.WebTheme
import ru.bgitu.app.core.designsystem.theme.transition
import ru.bgitu.app.core.designsystem.theme.userSelect

@Composable
fun WeekedDateSelectorWeb(
    dates: List<LocalDate>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    today: LocalDate? = null,
    darkTheme: Boolean = false
) {
    ElasticRowWeb(gap = 6.px) {
        for (date in dates) {
            val isSelected = date == selectedDate
            val isToday = today != null && date == today

            val bg = if (isSelected) {
                if (darkTheme) WebTheme.brandDark else WebTheme.brandLight
            } else {
                if (darkTheme) WebTheme.background1Dark else WebTheme.background1Light
            }

            val fg = if (isSelected) Color.white else if (darkTheme) WebTheme.foreground1Dark else WebTheme.foreground1Light

            Button(
                attrs = {
                    style {
                        border(0.px)
                        fontFamily("inherit")
                        flex(1)
                        display(DisplayStyle.Flex)
                        flexDirection(FlexDirection.Column)
                        alignItems(AlignItems.Center)
                        justifyContent(JustifyContent.Center)
                        padding(12.px, 4.px)
                        minWidth(56.px)
                        borderRadius(16.px)
                        backgroundColor(bg)
                        color(fg)
                        cursor("pointer")
                        userSelect("none")
                        transition("all 0.2s ease")
                        position(Position.Relative)
                    }
                    attr("aria-label", date.toString())
                    attr("aria-pressed", isSelected.toString())
                    onClick { onDateSelected(date) }
                }
            ) {
                Span(
                    attrs = {
                        style {
                            fontSize(16.px)
                            lineHeight("24px")
                            fontWeight("500")
                        }
                    }
                ) {
                    org.jetbrains.compose.web.dom.Text(date.day.toString())
                }

                Span(
                    attrs = {
                        style {
                            fontSize(12.px)
                            lineHeight("16px")
                            opacity(0.8)
                            marginTop(0.px)
                        }
                    }
                ) {
                    val dayName = when (date.dayOfWeek.ordinal) {
                        0 -> "Пн"
                        1 -> "Вт"
                        2 -> "Ср"
                        3 -> "Чт"
                        4 -> "Пт"
                        5 -> "Сб"
                        else -> "Вс"
                    }
                    org.jetbrains.compose.web.dom.Text(dayName)
                }

                if (isToday) {
                    Div(
                        attrs = {
                            style {
                                position(Position.Absolute)
                                bottom(6.px)
                                width(12.px)
                                height(4.px)
                                borderRadius(2.px)
                                backgroundColor(fg)
                            }
                        }
                    )
                }
            }
        }
    }
}
