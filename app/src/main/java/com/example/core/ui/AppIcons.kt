package com.example.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The app's own outline icons (24 x 24, drawn in one colour so Icon(tint = ...) colours them like the
 * Material outlined icons next to them).
 */
object AppIcons {

    private fun stroked(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .apply(block)
            .build()

    private fun ImageVector.Builder.line(d: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) = path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.6f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = d
    )

    /**
     * Eight-pointed star with a ring in the middle (the Rub el Hizb), for the Beautiful Names. It replaces
     * the sparkles icon, which people know as the "AI" sign.
     */
    val EightPointStar: ImageVector by lazy {
        stroked("EightPointStar") {
            line {
                moveTo(12.00f, 2.40f)
                lineTo(14.81f, 5.21f); lineTo(18.79f, 5.21f); lineTo(18.79f, 9.19f)
                lineTo(21.60f, 12.00f); lineTo(18.79f, 14.81f); lineTo(18.79f, 18.79f)
                lineTo(14.81f, 18.79f); lineTo(12.00f, 21.60f); lineTo(9.19f, 18.79f)
                lineTo(5.21f, 18.79f); lineTo(5.21f, 14.81f); lineTo(2.40f, 12.00f)
                lineTo(5.21f, 9.19f); lineTo(5.21f, 5.21f); lineTo(9.19f, 5.21f)
                close()
            }
            line {
                // ring, radius 3.1
                moveTo(15.1f, 12f)
                arcTo(3.1f, 3.1f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 8.9f, y1 = 12f)
                arcTo(3.1f, 3.1f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 15.1f, y1 = 12f)
                close()
            }
        }
    }

    /** An open book with a heart on its pages ("Read our promise" on the support screen). */
    val OpenBookHeart: ImageVector by lazy {
        stroked("OpenBookHeart") {
            line {
                moveTo(12f, 7.6f)
                curveTo(10.2f, 6.1f, 7.4f, 5.4f, 3f, 5.6f)
                lineTo(3f, 17.6f)
                curveTo(7.4f, 17.4f, 10.2f, 18.1f, 12f, 19.6f)
            }
            line {
                moveTo(12f, 7.6f)
                curveTo(13.8f, 6.1f, 16.6f, 5.4f, 21f, 5.6f)
                lineTo(21f, 17.6f)
                curveTo(16.6f, 17.4f, 13.8f, 18.1f, 12f, 19.6f)
            }
            line { moveTo(12f, 7.6f); lineTo(12f, 9.2f) }
            line { moveTo(12f, 15.9f); lineTo(12f, 19.6f) }
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 10.6f)
                curveTo(11.0f, 9.3f, 8.7f, 9.2f, 8.7f, 11.2f)
                curveTo(8.7f, 12.1f, 9.5f, 13.0f, 12f, 14.9f)
                curveTo(14.5f, 13.0f, 15.3f, 12.1f, 15.3f, 11.2f)
                curveTo(15.3f, 9.2f, 13.0f, 9.3f, 12f, 10.6f)
                close()
            }
        }
    }
}
