package ru.bgitu.app.core.designsystem.component

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div

@Composable
fun DateSelectorPagerWeb(
    dates: List<LocalDate>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    today: LocalDate? = null,
    darkTheme: Boolean = false
) {
    Div(
        attrs = {
            style {
                width(100.percent)
                boxSizing("border-box")
            }
        }
    ) {
        WeekedDateSelectorWeb(
            dates = dates,
            selectedDate = selectedDate,
            onDateSelected = onDateSelected,
            today = today,
            darkTheme = darkTheme
        )
    }
}
