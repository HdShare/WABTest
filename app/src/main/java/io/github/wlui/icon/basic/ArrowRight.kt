/*
 * Settings-row trailing arrow decoded from the reference sample; preserves the source viewport and absolute geometry.
 * Source: packages/weui/assets/icons/vg/arrow_right_regular.svg.
 * The theme supplies source color and opacity; opaque geometry avoids applying alpha twice.
 */

/*
 * Asset provenance: packages/weui/assets/icons/vg/arrow_right_regular.svg;
 *   SHA-256 1ca034c5f7acf227b9a376cf84f780cf87e841978c5d347d2c833a790fac19a7.
 */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

/** Settings-row trailing arrow; the consuming component determines its display size. */
val WLIcons.Basic.ArrowRight: ImageVector
    get() {
        if (_arrowRight != null) return _arrowRight!!
        _arrowRight = ImageVector.Builder(
            name = "WL.ArrowRight",
            defaultWidth = 12.dp,
            defaultHeight = 24.dp,
            viewportWidth = 12f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(2.4541f, 6.58068f)
                lineTo(3.51476f, 5.52002f)
                lineTo(9.29366f, 11.2989f)
                curveTo(9.68378f, 11.689f, 9.68724f, 12.3181f, 9.29366f, 12.7117f)
                lineTo(3.51476f, 18.4906f)
                lineTo(2.4541f, 17.4299f)
                lineTo(7.87872f, 12.0053f)
                lineTo(2.4541f, 6.58068f)
                close()
            }
        }.build()
        return _arrowRight!!
    }

@Suppress("ObjectPropertyName")
private var _arrowRight: ImageVector? = null
