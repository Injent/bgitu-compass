package ru.bgitu.app.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.NotificationBell: ImageVector
    get() {
        if (_NotificationBell != null) {
            return _NotificationBell!!
        }
        _NotificationBell = ImageVector.Builder(
            name = "NotificationBell",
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
                moveTo(12.721f, 5.003f)
                lineTo(11.255f, 5f)
                curveToRelative(-3.344f, -0.008f, -6.247f, 2.709f, -6.27f, 6f)
                verticalLineToRelative(3.79f)
                curveToRelative(0f, 0.79f, -0.1f, 1.561f, -0.531f, 2.218f)
                lineToRelative(-0.287f, 0.438f)
                curveTo(3.73f, 18.11f, 4.2f, 19f, 4.985f, 19f)
                horizontalLineToRelative(14.03f)
                curveToRelative(0.785f, 0f, 1.254f, -0.89f, 0.818f, -1.554f)
                lineToRelative(-0.287f, -0.438f)
                curveToRelative(-0.43f, -0.657f, -0.531f, -1.429f, -0.531f, -2.219f)
                verticalLineToRelative(-3.788f)
                curveToRelative(-0.04f, -3.292f, -2.95f, -5.99f, -6.294f, -5.998f)
                moveTo(15f, 19f)
                arcToRelative(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = true, -6f, 0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, 2f)
                verticalLineToRelative(1f)
                horizontalLineToRelative(-4f)
                verticalLineTo(4f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, -2f)
            }
        }.build()

        return _NotificationBell!!
    }

@Suppress("ObjectPropertyName")
private var _NotificationBell: ImageVector? = null
