/* Vector from the reference sample: packages/multi_translation/lib/src/assets/vg/dot-circle.svg. */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

val WLIcons.Basic.MoreCircle: ImageVector
    get() {
        if (_moreCircle != null) return _moreCircle!!
        _moreCircle = ImageVector.Builder(
            name = "WL.MoreCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(12f, 2f)
                curveTo(17.5228f, 2f, 22f, 6.47715f, 22f, 12f)
                curveTo(22f, 17.5228f, 17.5228f, 22f, 12f, 22f)
                curveTo(6.47715f, 22f, 2f, 17.5228f, 2f, 12f)
                curveTo(2f, 6.47715f, 6.47715f, 2f, 12f, 2f)
                close()
                moveTo(12f, 3.5f)
                curveTo(7.30558f, 3.5f, 3.5f, 7.30558f, 3.5f, 12f)
                curveTo(3.5f, 16.6944f, 7.30558f, 20.5f, 12f, 20.5f)
                curveTo(16.6944f, 20.5f, 20.5f, 16.6944f, 20.5f, 12f)
                curveTo(20.5f, 7.30558f, 16.6944f, 3.5f, 12f, 3.5f)
                close()
                moveTo(12f, 13.3f)
                curveTo(12.6351f, 13.3f, 13.15f, 12.7851f, 13.15f, 12.15f)
                curveTo(13.15f, 11.5149f, 12.6351f, 11f, 12f, 11f)
                curveTo(11.3649f, 11f, 10.85f, 11.5149f, 10.85f, 12.15f)
                curveTo(10.85f, 12.7851f, 11.3649f, 13.3f, 12f, 13.3f)
                close()
                moveTo(17.15f, 12.15f)
                curveTo(17.15f, 12.7851f, 16.6351f, 13.3f, 16f, 13.3f)
                curveTo(15.3649f, 13.3f, 14.85f, 12.7851f, 14.85f, 12.15f)
                curveTo(14.85f, 11.5149f, 15.3649f, 11f, 16f, 11f)
                curveTo(16.6351f, 11f, 17.15f, 11.5149f, 17.15f, 12.15f)
                close()
                moveTo(8f, 13.3f)
                curveTo(8.63513f, 13.3f, 9.15f, 12.7851f, 9.15f, 12.15f)
                curveTo(9.15f, 11.5149f, 8.63513f, 11f, 8f, 11f)
                curveTo(7.36487f, 11f, 6.85f, 11.5149f, 6.85f, 12.15f)
                curveTo(6.85f, 12.7851f, 7.36487f, 13.3f, 8f, 13.3f)
                close()
            }
        }.build()
        return _moreCircle!!
    }

@Suppress("ObjectPropertyName")
private var _moreCircle: ImageVector? = null
