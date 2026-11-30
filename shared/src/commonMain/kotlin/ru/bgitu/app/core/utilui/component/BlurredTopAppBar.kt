package ru.bgitu.app.core.utilui.component

import androidx.compose.animation.core.EaseInQuart
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.core.utilui.LocalFeatures
import ru.bgitu.app.core.utilui.verticalGradientBackground

@Composable
fun BlurredTopAppBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit,
    hazeState: HazeState,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    modifier: Modifier = Modifier
) {
    val features = LocalFeatures.current

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = AppTheme.colorScheme.foreground1
        ),
        windowInsets = windowInsets,
        title = {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.titleMedium.merge(
                    fontWeight = FontWeight.SemiBold
                ),
                content = title
            )
        },
        navigationIcon = navigationIcon,
        modifier = modifier
            .then(
                if (features.blurEnabled) {
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = HazeMaterials.ultraThick(AppTheme.colorScheme.background2).then {
                            blurRadius(15.dp)
                            progressive(HazeProgressive.verticalGradient(
                                startIntensity = 1f,
                                endIntensity = 0f,
                                easing = EaseInQuart,
                            ))
                            blurEnabled(true)
                        },
                        performanceMode = if (features.highQualityBlur) HazePerformanceMode.Quality else HazePerformanceMode.Performance,
                    )
                } else Modifier.verticalGradientBackground(AppTheme.colorScheme.background2)
            )
    )
}
