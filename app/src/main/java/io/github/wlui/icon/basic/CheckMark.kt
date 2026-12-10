/* Vector geometry decoded from the reference sample: assets/icons/vg/ic_check_mark.svg. */
/*
 * Asset provenance: assets/icons/vg/ic_check_mark.svg;
 *   SHA-256 97e22bdeaf27dd5a69db4bbdb23a83213ec6bbeb296af62c85faa81f9e9a9e32.
 */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

val WLIcons.Basic.CheckMark: ImageVector
    get() {
        if (_checkMark != null) return _checkMark!!
        _checkMark = ImageVector.Builder(
            name = "WL.CheckMark",
            defaultWidth = 20.dp,
            defaultHeight = 20.dp,
            viewportWidth = 20f,
            viewportHeight = 20f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(7.38631f, 13.847f)
                lineTo(2.96689f, 9.42762f)
                lineTo(2.08301f, 10.3115f)
                lineTo(6.79705f, 15.0255f)
                curveTo(7.12249f, 15.351f, 7.65013f, 15.351f, 7.97556f, 15.0255f)
                lineTo(17.6983f, 5.30283f)
                lineTo(16.8144f, 4.41895f)
                lineTo(7.38631f, 13.847f)
                close()
            }
        }.build()
        return _checkMark!!
    }

@Suppress("ObjectPropertyName")
private var _checkMark: ImageVector? = null
