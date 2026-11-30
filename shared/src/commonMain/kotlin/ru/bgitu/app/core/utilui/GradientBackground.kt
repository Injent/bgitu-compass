package ru.bgitu.app.core.utilui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

fun Modifier.verticalGradientBackground(
    color: Color,
    fromBottom: Boolean = false,
    alpha: Float = 1f
): Modifier = drawWithCache {
    val transparent = color.copy(alpha = 0f)
    val gradientStart = size.height / 1.6f
    val brush = Brush.verticalGradient(
        colors = if (fromBottom) listOf(transparent, color) else listOf(color, transparent),
        startY = if (fromBottom) 0f else gradientStart,
        endY = if (fromBottom) size.height - gradientStart else size.height
    )

    onDrawBehind {
        if (size.height > 0f && alpha > 0f) {
            drawRect(brush = brush, alpha = alpha)
        }
    }
}
