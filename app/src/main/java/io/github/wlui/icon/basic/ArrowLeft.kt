/*
 * Page back arrow decoded from the reference sample; preserves the source viewport and absolute geometry.
 * Source: packages/weui/assets/icons/vg/arrow_nav_back.svg.
 * The theme supplies source color and opacity; opaque geometry avoids applying alpha twice.
 */

/*
 * Asset provenance: packages/weui/assets/icons/vg/arrow_nav_back.svg;
 *   SHA-256 67d45687198e3ac38e63e6541fe1c2f616ee4e18d1cebdcd3f5c4c140f4630bf.
 */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

/** Page back arrow; the consuming component determines its display size. */
val WLIcons.Basic.ArrowLeft: ImageVector
    get() {
        if (_arrowLeft != null) return _arrowLeft!!
        _arrowLeft = ImageVector.Builder(
            name = "WL.ArrowLeft",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(15f, 4.5f)
                lineTo(8.20711f, 11.2929f)
                curveTo(7.81658f, 11.6834f, 7.81658f, 12.3166f, 8.20711f, 12.7071f)
                lineTo(15f, 19.5f)
            }
        }.build()
        return _arrowLeft!!
    }

@Suppress("ObjectPropertyName")
private var _arrowLeft: ImageVector? = null
