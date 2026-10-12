package ru.bgitu.app.feature.settings.model

import org.jetbrains.compose.resources.StringResource
import androidx.compose.ui.graphics.vector.ImageVector
import ru.bgitu.app.platform.AppInfo as BuildConfig
import ru.bgitu.app.resources.*
import ru.bgitu.app.core.designsystem.icon.Icons
import ru.bgitu.app.core.designsystem.icon.Telegram
import ru.bgitu.app.core.designsystem.icon.VK

enum class DevContact(
    fullName: String,
    val nameResId: StringResource,
    val roleResId: StringResource,
    private val _socials: List<Social>
) {
    MOBILE_DEV(
        fullName = "eliseyVerevkin",
        nameResId = Res.string.feature_settings_mobile_dev_name,
        roleResId = Res.string.feature_settings_mobile_dev_role,
        _socials =  listOf(
            Social(
                icon = Icons.Telegram,
                url = "tg"
            ),
            Social(
                icon = Icons.VK,
                url = "vk"
            )
        )
    ),
    BACKEND_DEV(
        fullName ="kirillPudov",
        nameResId = Res.string.feature_settings_backend_dev,
        roleResId = Res.string.feature_settings_backend_dev_role,
        _socials = listOf(
            Social(
                icon = Icons.Telegram,
                url = "tg"
            ),
            Social(
                icon = Icons.VK,
                url = "vk"
            )
        )
    );

    private val baseUrl = "${BuildConfig.BASE_URL}/contacts/$fullName/"

    val socials: List<Social>
        get() = _socials.map {
            it.copy(url = "$baseUrl${it.url}")
        }

    val avatarUrl: String
        get() = "${baseUrl}avatar.png"

    data class Social(
        val icon: ImageVector,
        val url: String
    )
}
