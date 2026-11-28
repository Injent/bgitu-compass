package ru.bgitu.app.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Calendar16: ImageVector
    get() {
        if (_Calendar16 != null) {
            return _Calendar16!!
        }
        _Calendar16 = ImageVector.Builder(
            name = "Calendar16",
            defaultWidth = 16.dp,
            defaultHeight = 16.dp,
            viewportWidth = 16f,
            viewportHeight = 16f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF001A34)),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(6f, 1f)
                curveTo(6.552f, 1f, 7f, 1.448f, 7f, 2f)
                horizontalLineTo(9f)
                curveTo(9f, 1.448f, 9.448f, 1f, 10f, 1f)
                curveTo(10.552f, 1f, 11f, 1.448f, 11f, 2f)
                horizontalLineTo(13f)
                curveTo(14.105f, 2f, 15f, 2.895f, 15f, 4f)
                verticalLineTo(13f)
                curveTo(15f, 14.105f, 14.105f, 15f, 13f, 15f)
                horizontalLineTo(3f)
                curveTo(1.895f, 15f, 1f, 14.105f, 1f, 13f)
                verticalLineTo(4f)
                curveTo(1f, 2.895f, 1.895f, 2f, 3f, 2f)
                horizontalLineTo(5f)
                curveTo(5f, 1.448f, 5.448f, 1f, 6f, 1f)
                close()
                moveTo(5f, 4f)
                lineTo(3f, 4f)
                verticalLineTo(7f)
                horizontalLineTo(13f)
                verticalLineTo(4f)
                horizontalLineTo(11f)
                curveTo(11f, 4.552f, 10.552f, 5f, 10f, 5f)
                curveTo(9.448f, 5f, 9f, 4.552f, 9f, 4f)
                horizontalLineTo(7f)
                curveTo(7f, 4.552f, 6.552f, 5f, 6f, 5f)
                curveTo(5.448f, 5f, 5f, 4.552f, 5f, 4f)
                close()
                moveTo(13f, 9f)
                horizontalLineTo(3f)
                verticalLineTo(13f)
                horizontalLineTo(13f)
                verticalLineTo(9f)
                close()
            }
        }.build()

        return _Calendar16!!
    }

@Suppress("ObjectPropertyName")
private var _Calendar16: ImageVector? = null
