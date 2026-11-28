package ru.bgitu.app.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Time16: ImageVector
    get() {
        if (_Time16 != null) {
            return _Time16!!
        }
        _Time16 = ImageVector.Builder(
            name = "Time16",
            defaultWidth = 16.dp,
            defaultHeight = 16.dp,
            viewportWidth = 16f,
            viewportHeight = 16f
        ).apply {
            path(fill = SolidColor(Color(0xFF001A34))) {
                moveTo(8f, 3f)
                curveTo(5.239f, 3f, 3f, 5.239f, 3f, 8f)
                curveTo(3f, 10.761f, 5.239f, 13f, 8f, 13f)
                curveTo(10.761f, 13f, 13f, 10.761f, 13f, 8f)
                curveTo(13f, 5.239f, 10.761f, 3f, 8f, 3f)
                close()
                moveTo(1f, 8f)
                curveTo(1f, 4.134f, 4.134f, 1f, 8f, 1f)
                curveTo(11.866f, 1f, 15f, 4.134f, 15f, 8f)
                curveTo(15f, 11.866f, 11.866f, 15f, 8f, 15f)
                curveTo(4.134f, 15f, 1f, 11.866f, 1f, 8f)
                close()
            }
            path(fill = SolidColor(Color(0xFF001A34))) {
                moveTo(8f, 4f)
                curveTo(8.552f, 4f, 9f, 4.448f, 9f, 5f)
                verticalLineTo(7.764f)
                lineTo(9.894f, 9.553f)
                curveTo(10.141f, 10.047f, 9.941f, 10.647f, 9.447f, 10.894f)
                curveTo(8.953f, 11.141f, 8.353f, 10.941f, 8.106f, 10.447f)
                lineTo(7.106f, 8.447f)
                curveTo(7.036f, 8.308f, 7f, 8.155f, 7f, 8f)
                verticalLineTo(5f)
                curveTo(7f, 4.448f, 7.448f, 4f, 8f, 4f)
                close()
            }
        }.build()

        return _Time16!!
    }

@Suppress("ObjectPropertyName")
private var _Time16: ImageVector? = null
