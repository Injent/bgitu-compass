package ru.bgitu.app.feature.settings.component

import androidx.compose.animation.core.EaseIn
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.core.utilui.LocalExternalPadding
import ru.bgitu.app.core.utilui.LocalFeatures
import ru.bgitu.app.core.utilui.verticalGradientBackground

@Composable
internal fun BoxScope.SettingsBottomBlur(hazeState: HazeState) {
    val features = LocalFeatures.current
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Spacer(
        Modifier
            .fillMaxWidth()
            .align(Alignment.BottomStart)
            .zIndex(1f)
            .height(
                LocalExternalPadding.current.calculateBottomPadding() +
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            )
            .then(
                if (features.blurEnabled) {
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = HazeMaterials.regular(AppTheme.colorScheme.background2).then {
                            blurRadius(15.dp)
                            progressive(
                                HazeProgressive.verticalGradient(
                                    startIntensity = 0f,
                                    endIntensity = 1f,
                                    easing = EaseIn
                                )
                            )
                            blurEnabled(features.highQualityBlur)
                            alpha(if (isImeVisible) 0f else 1f)
                        },
                        performanceMode = if (features.highQualityBlur) {
                            HazePerformanceMode.Quality
                        } else {
                            HazePerformanceMode.Performance
                        }
                    )
                } else Modifier.verticalGradientBackground(
                    color = AppTheme.colorScheme.background2,
                    fromBottom = true,
                    alpha = if (isImeVisible) 0f else 1f
                )
            )
    )
}
