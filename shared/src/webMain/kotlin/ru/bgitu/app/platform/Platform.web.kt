package ru.bgitu.app.platform

import androidx.compose.runtime.Composable

actual object AppLog {
    actual fun d(tag: String, message: String) = Unit

    actual fun e(tag: String, message: String, cause: Throwable?) {
        println("$tag: $message ${cause ?: ""}")
    }
}

actual val supportsBlur: Boolean = true
actual val supportsItemAnimations: Boolean = true
actual val isAndroid: Boolean = false
actual val platformDebug: Boolean get() = false

@Composable actual fun SystemBars(dark: Boolean) = Unit
@Composable actual fun WidgetPinCard() = Unit
@Composable actual fun rememberCanPinWidget(): Boolean = false
@Composable actual fun NotificationPermissionPrompt(show: Boolean, onDismissRequest: () -> Unit) = Unit
actual fun cancelNotification(id: Int?) = Unit
