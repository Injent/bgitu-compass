package ru.bgitu.app.platform

import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

@Suppress("DEPRECATION")
@Composable
actual fun rememberNavigationHaptic(): () -> Unit {
    val context = LocalContext.current
    val view = LocalView.current
    return remember(context, view) {
        // Android 11 reports composition support instead of checking each primitive.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return@remember {}
        val vibrator = context.getSystemService(Vibrator::class.java) ?: return@remember {}
        if (!vibrator.arePrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK).all { it }) {
            return@remember {}
        }
        val effect = VibrationEffect.startComposition()
            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.5f)
            .compose()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        return@remember {
            if (view.isHapticFeedbackEnabled && view.isAttachedToWindow) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    vibrator.vibrate(
                        effect,
                        VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)
                    )
                } else if (
                    Settings.System.getInt(
                        context.contentResolver,
                        Settings.System.HAPTIC_FEEDBACK_ENABLED,
                        1
                    ) != 0
                ) {
                    vibrator.vibrate(effect, audioAttributes)
                }
            }
        }
    }
}
