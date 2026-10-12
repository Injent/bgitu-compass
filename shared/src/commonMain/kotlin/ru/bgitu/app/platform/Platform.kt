@file:JvmName("PlatformCommon")

package ru.bgitu.app.platform

import androidx.compose.runtime.Composable
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.jvm.JvmName

expect val supportsBlur: Boolean
expect val supportsItemAnimations: Boolean
expect val isAndroid: Boolean
@Composable fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) {
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = enabled,
        onBackCompleted = onBack
    )
}
@Composable expect fun SystemBars(dark: Boolean)
@Composable expect fun WidgetPinCard()
@Composable expect fun rememberCanPinWidget(): Boolean
@Composable expect fun NotificationPermissionPrompt(show: Boolean, onDismissRequest: () -> Unit)
expect fun cancelNotification(id: Int?)

interface AppConfig {
    val baseUrl: String
    val versionName: String
    val versionCode: Int
    val isDebug: Boolean
}

object AppInfo : KoinComponent {
    private val config: AppConfig by inject()

    val BASE_URL: String get() = config.baseUrl
    val VERSION_NAME: String get() = config.versionName
    val VERSION_CODE: Int get() = config.versionCode
    val DEBUG: Boolean get() = config.isDebug
}
expect val platformDebug: Boolean
object AppLog {
    fun d(tag: String, message: String) { if (platformDebug) println("$tag: $message") }
    fun e(tag: String, message: String, cause: Throwable? = null) { println("$tag: $message ${cause ?: ""}") }
}
