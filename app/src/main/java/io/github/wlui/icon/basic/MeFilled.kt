/* Vector geometry decoded from the reference sample: assets/icons/vg/tab/me_filled.svg. */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

val WLIcons.Basic.MeFilled: ImageVector
    get() {
        if (_meFilled != null) return _meFilled!!
        _meFilled = ImageVector.Builder(
            name = "WL.MeFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(16.5663f, 6.97154f)
                curveTo(16.5663f, 9.49598f, 14.5198f, 11.5424f, 11.9953f, 11.5424f)
                curveTo(9.4709f, 11.5424f, 7.42444f, 9.49598f, 7.42444f, 6.97154f)
                curveTo(7.42444f, 4.4471f, 9.4709f, 2.40063f, 11.9953f, 2.40063f)
                curveTo(14.5198f, 2.40063f, 16.5663f, 4.4471f, 16.5663f, 6.97154f)
                close()
            }
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(11.9786f, 21.6004f)
                curveTo(20.551f, 21.6004f, 21.5992f, 21.6004f, 21.5992f, 18.6546f)
                curveTo(21.5992f, 16.1711f, 16.7889f, 13.0667f, 11.9786f, 13.0667f)
                curveTo(7.16825f, 13.0667f, 2.39844f, 16.1711f, 2.39844f, 18.6546f)
                curveTo(2.39844f, 21.6004f, 3.40617f, 21.6004f, 11.9786f, 21.6004f)
                close()
            }
        }.build()
        return _meFilled!!
    }

@Suppress("ObjectPropertyName")
private var _meFilled: ImageVector? = null
