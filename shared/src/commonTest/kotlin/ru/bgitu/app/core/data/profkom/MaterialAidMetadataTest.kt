package ru.bgitu.app.core.data.profkom

import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import ru.bgitu.app.core.datastore.model.UserPrefs
import ru.bgitu.app.core.network.model.DayRangeDto
import ru.bgitu.app.core.network.model.MonthOverrideDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MaterialAidMetadataTest {
    @Test
    fun overrideCommentIsUsedOnlyForItsMonthAndYear() {
        val base = scheduleConfig().schedules.materialAid.default.copy(comment = "Постоянный комментарий")
        val override = MonthOverrideDto(true, DayRangeDto(1, 30), base.hours, emptyList(), comment = "Перезапись")
        val config = scheduleConfig(base, mapOf("2026-11" to override))
        assertEquals("Перезапись", config.materialAidCommentOn(LocalDate(2026, 11, 10)))
        assertEquals("Постоянный комментарий", config.materialAidCommentOn(LocalDate(2026, 12, 10)))
        assertEquals("Постоянный комментарий", config.materialAidCommentOn(LocalDate(2027, 11, 10)))
    }

    @Test
    fun missingOverrideCommentFallsBackToDefaultAndBlankCommentHidesIt() {
        val base = scheduleConfig().schedules.materialAid.default.copy(comment = "По умолчанию")
        val override = MonthOverrideDto(true, DayRangeDto(1, 30), base.hours, emptyList())
        val date = LocalDate(2026, 11, 10)
        assertEquals("По умолчанию", scheduleConfig(base, mapOf("2026-11" to override)).materialAidCommentOn(date))
        assertNull(scheduleConfig(base, mapOf("2026-11" to override.copy(comment = " \n"))).materialAidCommentOn(date))
        assertNull(scheduleConfig(base.copy(comment = "")).materialAidCommentOn(date))
        assertNull(scheduleConfig().materialAidCommentOn(date))
    }

    @Test
    fun metadataSurvivesOfflineCacheSerialization() {
        val base = scheduleConfig().schedules.materialAid.default.copy(
            comment = "Сайт https://example.org",
            detailsUrl = "https://example.org/details",
        )
        val override = MonthOverrideDto(true, DayRangeDto(1, 30), base.hours, emptyList(), comment = "Новый комментарий")
        val prefs = UserPrefs(profkomConfig = scheduleConfig(base, mapOf("2026-11" to override)))
        assertEquals(prefs, Json.decodeFromString<UserPrefs>(Json.encodeToString(prefs)))
    }

    @Test
    fun oldCachedConfigWithoutMetadataStillDecodes() {
        val config = scheduleConfig()
        val decoded = Json.decodeFromString<UserPrefs>(Json.encodeToString(UserPrefs(profkomConfig = config)))
        val base = requireNotNull(decoded.profkomConfig).schedules.materialAid.default
        assertNull(base.comment)
        assertNull(base.detailsUrl)
    }
}
