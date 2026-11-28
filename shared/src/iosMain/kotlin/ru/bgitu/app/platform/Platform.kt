package ru.bgitu.app.platform
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.uikit.LocalUIViewController
import platform.UIKit.UIUserInterfaceStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import platform.Foundation.NSBundle
import ru.bgitu.app.core.datastore.SettingsRepository
import ru.bgitu.app.core.datastore.model.UserPrefs
import ru.bgitu.app.core.model.UiTheme
import kotlin.experimental.ExperimentalNativeApi

actual object AppLog {
    actual fun d(tag: String, message: String) {
        if (platformDebug) println("$tag: $message")
    }

    actual fun e(tag: String, message: String, cause: Throwable?) {
        println("$tag: $message ${cause ?: ""}")
    }
}

actual val supportsBlur = true
actual val supportsItemAnimations = true
actual val isAndroid = false
@OptIn(ExperimentalNativeApi::class)
actual val platformDebug: Boolean get() = kotlin.native.Platform.isDebugBinary
@Composable actual fun SystemBars(dark: Boolean) {
    val controller = LocalUIViewController.current
    val theme = koinInject<SettingsRepository>().data.collectAsStateWithLifecycle(UserPrefs()).value.uiTheme
    SideEffect {
        controller.overrideUserInterfaceStyle = when {
            theme == UiTheme.AUTO -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
            dark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
            else -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
        }
    }
}
@Composable actual fun WidgetPinCard() = Unit
@Composable actual fun rememberCanPinWidget(): Boolean = false
@Composable actual fun NotificationPermissionPrompt(show: Boolean, onDismissRequest: () -> Unit) = Unit
actual fun cancelNotification(id: Int?) = Unit
