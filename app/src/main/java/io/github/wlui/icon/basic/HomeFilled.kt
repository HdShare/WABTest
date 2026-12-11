/* Vector geometry decoded from the reference sample: assets/icons/vg/tab/home_filled.svg. */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

val WLIcons.Basic.HomeFilled: ImageVector
    get() {
        if (_homeFilled != null) return _homeFilled!!
        _homeFilled = ImageVector.Builder(
            name = "WL.HomeFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(10.668f, 1.76991f)
                curveTo(11.5054f, 1.33547f, 12.5014f, 1.3355f, 13.3389f, 1.76991f)
                curveTo(16.7677f, 3.54857f, 19.5827f, 5.93552f, 21.501f, 8.72108f)
                curveTo(21.8334f, 9.2038f, 21.9981f, 9.78052f, 22.0029f, 10.3666f)
                curveTo(22.0042f, 10.5159f, 22.0049f, 10.6653f, 22.0049f, 10.8148f)
                curveTo(22.0048f, 13.7979f, 21.8173f, 16.7378f, 21.457f, 19.6234f)
                curveTo(21.2766f, 21.0682f, 20.1189f, 22.189f, 18.6689f, 22.3217f)
                curveTo(17.6814f, 22.4121f, 16.6878f, 22.4807f, 15.6889f, 22.5295f)
                curveTo(15.4048f, 22.5433f, 15.168f, 22.3161f, 15.168f, 22.0317f)
                lineTo(15.168f, 18.0004f)
                curveTo(15.168f, 16.3435f, 13.8248f, 15.0004f, 12.168f, 15.0004f)
                curveTo(10.5111f, 15.0004f, 9.16797f, 16.3435f, 9.16797f, 18.0004f)
                lineTo(9.16797f, 22.0317f)
                curveTo(9.16797f, 22.316f, 8.93109f, 22.5433f, 8.64705f, 22.5294f)
                curveTo(7.53047f, 22.4747f, 6.42068f, 22.3949f, 5.31836f, 22.2885f)
                curveTo(3.87424f, 22.149f, 2.72389f, 21.03f, 2.54492f, 19.5902f)
                curveTo(2.18779f, 16.7151f, 2.00391f, 13.7856f, 2.00391f, 10.8139f)
                curveTo(2.00391f, 10.6653f, 2.00394f, 10.5169f, 2.00488f, 10.3685f)
                curveTo(2.00863f, 9.78264f, 2.17268f, 9.20665f, 2.50488f, 8.72401f)
                curveTo(4.42308f, 5.93747f, 7.23832f, 3.54912f, 10.668f, 1.76991f)
                close()
            }
        }.build()
        return _homeFilled!!
    }

@Suppress("ObjectPropertyName")
private var _homeFilled: ImageVector? = null
