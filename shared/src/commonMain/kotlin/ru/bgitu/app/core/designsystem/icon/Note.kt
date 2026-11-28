package ru.bgitu.app.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Note: ImageVector
    get() {
        if (_Note != null) {
            return _Note!!
        }
        _Note = ImageVector.Builder(
            name = "Note",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13f, 20f)
                horizontalLineTo(7.197f)
                curveToRelative(-1.118f, 0f, -1.678f, 0f, -2.105f, -0.218f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -0.874f, -0.874f)
                curveTo(4f, 18.48f, 4f, 17.92f, 4f, 16.8f)
                verticalLineTo(7.2f)
                curveToRelative(0f, -1.12f, 0f, -1.68f, 0.218f, -2.108f)
                curveToRelative(0.192f, -0.377f, 0.497f, -0.682f, 0.874f, -0.874f)
                curveTo(5.52f, 4f, 6.08f, 4f, 7.2f, 4f)
                horizontalLineToRelative(9.6f)
                curveToRelative(1.12f, 0f, 1.68f, 0f, 2.107f, 0.218f)
                curveToRelative(0.377f, 0.192f, 0.683f, 0.497f, 0.875f, 0.874f)
                curveToRelative(0.218f, 0.427f, 0.218f, 0.987f, 0.218f, 2.105f)
                verticalLineTo(13f)
                moveToRelative(-7f, 7f)
                curveToRelative(0.286f, -0.003f, 0.466f, -0.014f, 0.639f, -0.055f)
                quadToRelative(0.308f, -0.075f, 0.578f, -0.24f)
                curveToRelative(0.202f, -0.124f, 0.375f, -0.296f, 0.72f, -0.642f)
                lineToRelative(4.126f, -4.125f)
                curveToRelative(0.346f, -0.346f, 0.518f, -0.52f, 0.642f, -0.721f)
                quadToRelative(0.165f, -0.271f, 0.24f, -0.579f)
                curveToRelative(0.04f, -0.172f, 0.051f, -0.352f, 0.054f, -0.638f)
                moveTo(13f, 20f)
                verticalLineToRelative(-5.4f)
                curveToRelative(0f, -0.56f, 0f, -0.84f, 0.109f, -1.054f)
                arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, 0.437f, -0.437f)
                curveTo(13.76f, 13f, 14.04f, 13f, 14.6f, 13f)
                horizontalLineTo(20f)
            }
        }.build()

        return _Note!!
    }

@Suppress("ObjectPropertyName")
private var _Note: ImageVector? = null
