package ru.bgitu.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import ru.bgitu.app.core.utilui.Features
import ru.bgitu.app.core.utilui.LocalFeatures

object AppTheme {
    val colorScheme: AppColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColorScheme.current
}

@Composable
fun CompassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    features: Features = Features(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val rippleConfig = RippleConfiguration(
        color = colorScheme.rippleBackground,
        rippleAlpha = RippleAlpha(
            pressedAlpha = 0.1f,
            draggedAlpha = 0.1f,
            focusedAlpha = 0.1f,
            hoveredAlpha = 0.1f
        )
    )

    ru.bgitu.app.platform.SystemBars(colorScheme.dark)

    CompositionLocalProvider(
        LocalAppColorScheme provides colorScheme,
        LocalRippleConfiguration provides rippleConfig,
        LocalFeatures provides features
    ) {
        MaterialTheme(
            typography = Typography,
            colorScheme = MaterialTheme.colorScheme.copy(
                background = colorScheme.background2
            ),
            content = content
        )
    }
}
