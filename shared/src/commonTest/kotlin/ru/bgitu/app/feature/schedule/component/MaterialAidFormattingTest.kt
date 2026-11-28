package ru.bgitu.app.feature.schedule.component

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.LocalDate
import ru.bgitu.app.core.network.model.DayRangeDto
import kotlin.test.Test
import kotlin.test.assertEquals

class MaterialAidFormattingTest {
    @Test
    fun russianMonthsUseGenitive() {
        val months = listOf(
            "января", "февраля", "марта", "апреля", "мая", "июня",
            "июля", "августа", "сентября", "октября", "ноября", "декабря"
        )
        months.forEachIndexed { index, month ->
            assertEquals(
                "5 – 20 $month",
                formatReceptionDateRange(LocalDate(2026, index + 1, 10), DayRangeDto(5, 20), Locale("ru"))
            )
        }
    }
}
