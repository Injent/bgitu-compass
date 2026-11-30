package ru.bgitu.app.feature.teachers.schedule.component

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import ru.bgitu.app.core.designsystem.component.BackButton
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.core.model.Teacher
import ru.bgitu.app.core.utilui.LocalFeatures
import ru.bgitu.app.core.utilui.verticalGradientBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherScheduleTopAppBar(
    hazeState: HazeState,
    teacher: Teacher,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    val features = LocalFeatures.current

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            titleContentColor = AppTheme.colorScheme.foreground1,
            containerColor = Color.Transparent
        ),
        title = {
            BasicText(
                text = teacher.fullName,
                style = MaterialTheme.typography.titleMedium.merge(
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = LocalContentColor.current
                ),
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 14.sp,
                    maxFontSize = MaterialTheme.typography.titleMedium.fontSize
                ),
                maxLines = 1,
            )
        },
        navigationIcon = {
            BackButton(onClick = onBack)
        },
        actions = actions,
        modifier = modifier
            .then(
                if (features.blurEnabled) {
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = HazeMaterials.ultraThick(AppTheme.colorScheme.background2).then {
                            blurEnabled(true)
                            blurRadius(15.dp)
                            progressive(HazeProgressive.verticalGradient(
                                easing = CubicBezierEasing(0.5f, 0f, 1f, 1f),
                                startIntensity = 1f,
                                endIntensity = 0f,
                            ))
                        },
                        performanceMode = if (features.highQualityBlur) HazePerformanceMode.Quality else HazePerformanceMode.Performance,
                    )
                } else Modifier.verticalGradientBackground(AppTheme.colorScheme.background2)
            )
    )
}
