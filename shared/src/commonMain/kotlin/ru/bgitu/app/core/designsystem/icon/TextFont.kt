package ru.bgitu.app.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.TextFont: ImageVector
    get() {
        if (_TextFont != null) {
            return _TextFont!!
        }
        _TextFont = ImageVector.Builder(
            name = "TextFont",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(7.001f, 2f)
                curveTo(7.315f, 2f, 7.595f, 2.196f, 7.704f, 2.49f)
                lineTo(10.656f, 10.474f)
                curveTo(10.66f, 10.485f, 10.664f, 10.496f, 10.668f, 10.507f)
                lineTo(10.891f, 11.109f)
                lineTo(10.062f, 13.195f)
                lineTo(9.436f, 11.501f)
                horizontalLineTo(4.564f)
                lineTo(3.452f, 14.51f)
                curveTo(3.308f, 14.899f, 2.877f, 15.097f, 2.488f, 14.953f)
                curveTo(2.1f, 14.81f, 1.901f, 14.378f, 2.045f, 13.99f)
                lineTo(3.333f, 10.507f)
                curveTo(3.336f, 10.496f, 3.34f, 10.485f, 3.345f, 10.474f)
                lineTo(6.297f, 2.49f)
                curveTo(6.406f, 2.195f, 6.687f, 2f, 7.001f, 2f)
                close()
                moveTo(5.119f, 10.001f)
                horizontalLineTo(8.882f)
                lineTo(7.001f, 4.913f)
                lineTo(5.119f, 10.001f)
                close()
                moveTo(13.807f, 6.473f)
                curveTo(13.92f, 6.187f, 14.196f, 6f, 14.504f, 6f)
                curveTo(14.811f, 6f, 15.088f, 6.188f, 15.201f, 6.474f)
                lineTo(20.756f, 20.504f)
                lineTo(21.25f, 20.504f)
                curveTo(21.664f, 20.504f, 22f, 20.84f, 22f, 21.254f)
                curveTo(22f, 21.668f, 21.664f, 22.004f, 21.25f, 22.004f)
                lineTo(20.26f, 22.004f)
                curveTo(20.256f, 22.004f, 20.252f, 22.004f, 20.249f, 22.004f)
                curveTo(20.243f, 22.004f, 20.238f, 22.004f, 20.233f, 22.004f)
                lineTo(18.751f, 22.004f)
                curveTo(18.336f, 22.004f, 18.001f, 21.668f, 18.001f, 21.254f)
                curveTo(18.001f, 20.84f, 18.337f, 20.504f, 18.751f, 20.504f)
                lineTo(19.143f, 20.504f)
                lineTo(17.953f, 17.5f)
                horizontalLineTo(11.043f)
                lineTo(9.851f, 20.504f)
                lineTo(10.25f, 20.504f)
                curveTo(10.664f, 20.504f, 11f, 20.84f, 11f, 21.254f)
                curveTo(11f, 21.668f, 10.664f, 22.004f, 10.25f, 22.004f)
                lineTo(8.76f, 22.004f)
                curveTo(8.757f, 22.004f, 8.753f, 22.004f, 8.75f, 22.004f)
                curveTo(8.744f, 22.004f, 8.738f, 22.004f, 8.732f, 22.004f)
                lineTo(7.751f, 22.004f)
                curveTo(7.336f, 22.004f, 7.001f, 21.668f, 7.001f, 21.254f)
                curveTo(7.001f, 20.84f, 7.336f, 20.504f, 7.751f, 20.504f)
                lineTo(8.237f, 20.504f)
                lineTo(13.807f, 6.473f)
                close()
                moveTo(17.359f, 16f)
                lineTo(14.503f, 8.785f)
                lineTo(11.639f, 16f)
                horizontalLineTo(17.359f)
                close()
            }
        }.build()

        return _TextFont!!
    }

@Suppress("ObjectPropertyName")
private var _TextFont: ImageVector? = null
