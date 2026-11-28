@file:JvmName("PlatformAndroid")

package ru.bgitu.app.platform

import android.app.Activity
import android.os.Build
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.app.NotificationManagerCompat
import org.koin.core.context.GlobalContext
import android.content.Context
import android.graphics.Color
import ru.bgitu.app.core.util.*
import ru.bgitu.app.feature.schedule.component.TurnOnNotificationsDialog
import ru.bgitu.app.feature.settings.component.SettingsTopLevelCard
import ru.bgitu.app.feature.settings.component.WidgetPinPermissionDialog
import ru.bgitu.app.core.designsystem.component.AppCardDefaults
import ru.bgitu.app.core.designsystem.icon.*
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.R
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.ui.res.stringResource
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

interface AppLogger {
    fun d(tag: String, message: String)
    fun e(tag: String, message: String, cause: Throwable?)
}

actual object AppLog : KoinComponent {
    private val logger: AppLogger by inject()

    actual fun d(tag: String, message: String) {
        logger.d(tag, message)
    }

    actual fun e(tag: String, message: String, cause: Throwable?) {
        logger.e(tag, message, cause)
    }
}

@get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
actual val supportsBlur: Boolean get() = Build.VERSION.SDK_INT >= 31

@get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.P)
actual val supportsItemAnimations: Boolean get() = Build.VERSION.SDK_INT >= 28
actual val isAndroid = true
actual val platformDebug: Boolean get() = AppInfo.DEBUG
@Composable
actual fun SystemBars(dark: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            if (Build.VERSION.SDK_INT >= 29) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
            if (Build.VERSION.SDK_INT < 35) {
                @Suppress("DEPRECATION")
                window.statusBarColor = Color.TRANSPARENT
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.TRANSPARENT
            }
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
}

@Composable
actual fun rememberCanPinWidget(): Boolean {
    val context = LocalContext.current
    return remember { shouldShowWidgetPinRequest(context) }
}

@Composable
actual fun WidgetPinCard() {
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(false) }

    if (remember { shouldShowWidgetPinRequest(context) }) {
        SettingsTopLevelCard(
            title = stringResource(R.string.feature_settings_widget),
            description = stringResource(R.string.feature_settings_widget_description),
            icon = Icons.Widget,
            iconTint = AppTheme.colorScheme.widgetIcon,
            onClick = {
                val success = requestWidgetPin(context)
                if (!success || isChineseOemDevice()) {
                    showPermissionDialog = true
                }
            },
            shape = AppCardDefaults.BottomCard
        )
    }

    if (showPermissionDialog) {
        WidgetPinPermissionDialog(
            onDismissRequest = { showPermissionDialog = false }
        )
    }
}

@Composable
actual fun NotificationPermissionPrompt(show: Boolean, onDismissRequest: () -> Unit) {
    val context = LocalContext.current
    val enabled = remember { context.checkNotificationsEnabled() }
    if (Build.VERSION.SDK_INT >= 33 && show && !enabled) TurnOnNotificationsDialog(onDismissRequest)
}

actual fun cancelNotification(id: Int?) {
    val manager = NotificationManagerCompat.from(GlobalContext.get().get<Context>())
    if (id == null) manager.cancelAll() else manager.cancel(id)
}
