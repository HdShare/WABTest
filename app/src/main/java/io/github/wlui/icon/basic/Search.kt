/*
 * Search magnifier decoded from the reference sample; preserves the source viewport and absolute geometry.
 * Source: assets/icons/vg/icon_search.svg.
 * The theme supplies source color and opacity; opaque geometry avoids applying alpha twice.
 */

/*
 * Asset provenance: assets/icons/vg/icon_search.svg;
 *   SHA-256 9d9f959c987c1b0c4d06c1387d475d3f4e0bbac869d52a7abb0efb5d72f5f844.
 */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

/** Search magnifier; the consuming component determines its display size. */
val WLIcons.Basic.Search: ImageVector
    get() {
        if (_search != null) return _search!!
        _search = ImageVector.Builder(
            name = "WL.Search",
            defaultWidth = 20.dp,
            defaultHeight = 20.dp,
            viewportWidth = 20f,
            viewportHeight = 20f,
            autoMirror = false,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(9.00842f, 1.02271f)
                curveTo(13.0468f, 1.02295f, 16.3209f, 4.29677f, 16.3209f, 8.33521f)
                curveTo(16.3208f, 10.3354f, 15.516f, 12.1468f, 14.2145f, 13.467f)
                lineTo(17.9567f, 17.2102f)
                curveTo(18.2086f, 17.4624f, 18.2088f, 17.8712f, 17.9567f, 18.1233f)
                curveTo(17.7045f, 18.3754f, 17.2958f, 18.3752f, 17.0436f, 18.1233f)
                lineTo(13.2252f, 14.3059f)
                curveTo(12.0333f, 15.1493f, 10.5795f, 15.6476f, 9.00842f, 15.6477f)
                curveTo(4.97004f, 15.6477f, 1.69625f, 12.3735f, 1.69592f, 8.33521f)
                curveTo(1.69592f, 4.29662f, 4.96984f, 1.02271f, 9.00842f, 1.02271f)
                close()
                moveTo(9.00842f, 2.31372f)
                curveTo(5.68321f, 2.31372f, 2.98694f, 5.00999f, 2.98694f, 8.33521f)
                curveTo(2.98727f, 11.6601f, 5.68341f, 14.3557f, 9.00842f, 14.3557f)
                curveTo(12.3332f, 14.3555f, 15.0286f, 11.66f, 15.0289f, 8.33521f)
                curveTo(15.0289f, 5.01014f, 12.3334f, 2.31396f, 9.00842f, 2.31372f)
                close()
            }
        }.build()
        return _search!!
    }

@Suppress("ObjectPropertyName")
private var _search: ImageVector? = null
