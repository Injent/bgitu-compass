package ru.bgitu.app.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.MaterialSupport: ImageVector
    get() {
        if (_MaterialSupport != null) {
            return _MaterialSupport!!
        }
        _MaterialSupport = ImageVector.Builder(
            name = "MaterialSupport",
            defaultWidth = 12.dp,
            defaultHeight = 12.dp,
            viewportWidth = 20f,
            viewportHeight = 20f
        ).apply {
            path(fill = SolidColor(Color(0xFFE3E3E3))) {
                moveTo(5.5f, 16.41f)
                lineTo(5.5f, 9.17f)
                lineTo(6.42f, 9.17f)
                quadToRelative(0.3f, 0f, 0.61f, 0.05f)
                reflectiveQuadTo(7.63f, 9.36f)
                lineToRelative(4.41f, 1.57f)
                quadToRelative(0.63f, 0.24f, 1.08f, 0.71f)
                reflectiveQuadToRelative(0.45f, 1.15f)
                quadToRelative(0f, 0.09f, -0.08f, 0.17f)
                reflectiveQuadToRelative(-0.21f, 0.07f)
                lineTo(11.71f, 13.03f)
                quadToRelative(-0.36f, 0f, -0.74f, -0.04f)
                reflectiveQuadToRelative(-0.74f, -0.16f)
                lineTo(8.95f, 12.44f)
                lineTo(8.6f, 13.31f)
                lineTo(9.68f, 13.7f)
                quadToRelative(0.48f, 0.18f, 0.96f, 0.23f)
                reflectiveQuadToRelative(0.99f, 0.06f)
                horizontalLineToRelative(4.6f)
                quadToRelative(0.7f, 0f, 1.13f, 0.54f)
                reflectiveQuadToRelative(0.43f, 1.26f)
                lineToRelative(-6.31f, 2.25f)
                lineTo(5.5f, 16.41f)
                close()
                moveTo(1.23f, 17.79f)
                lineTo(1.23f, 9.17f)
                lineTo(4.1f, 9.17f)
                verticalLineToRelative(8.63f)
                lineTo(1.23f, 17.8f)
                close()
                moveTo(13.17f, 10.44f)
                lineTo(11.28f, 8.73f)
                quadTo(9.34f, 6.93f, 8.94f, 6.09f)
                reflectiveQuadTo(8.54f, 4.67f)
                quadToRelative(0f, -1.04f, 0.72f, -1.75f)
                reflectiveQuadToRelative(1.8f, -0.71f)
                quadToRelative(0.61f, 0f, 1.15f, 0.28f)
                reflectiveQuadToRelative(0.95f, 0.74f)
                quadToRelative(0.4f, -0.49f, 0.94f, -0.76f)
                reflectiveQuadToRelative(1.16f, -0.27f)
                quadToRelative(1.04f, 0f, 1.78f, 0.74f)
                reflectiveQuadToRelative(0.74f, 1.78f)
                quadToRelative(0f, 0.58f, -0.39f, 1.41f)
                reflectiveQuadTo(15.08f, 8.73f)
                lineToRelative(-1.92f, 1.71f)
                close()
            }
        }.build()

        return _MaterialSupport!!
    }

@Suppress("ObjectPropertyName")
private var _MaterialSupport: ImageVector? = null
