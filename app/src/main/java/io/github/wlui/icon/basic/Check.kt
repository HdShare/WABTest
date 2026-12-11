/*
 * Selected-state checkmark decoded from the reference sample; preserves the source viewport and absolute geometry.
 * Source: assets/icons/vg/icon_checkmark_filled.svg.
 * The theme supplies source color and opacity; opaque geometry avoids applying alpha twice.
 */

/*
 * Asset provenance: assets/icons/vg/icon_checkmark_filled.svg;
 *   SHA-256 604be6446762f7335f3bc7d96931a6c96e2bf1979b4ac6aa63dd4af062990e37.
 */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

/** Selected-state checkmark; the consuming component determines its display size. */
val WLIcons.Basic.Check: ImageVector
    get() {
        if (_check != null) return _check!!
        _check = ImageVector.Builder(
            name = "WL.Check",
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
                moveTo(8.65685f, 18.435f)
                lineTo(3f, 12.7782f)
                lineTo(4.41421f, 11.364f)
                lineTo(9.36396f, 16.3137f)
                lineTo(20.6777f, 5f)
                lineTo(22.0919f, 6.41421f)
                lineTo(10.0711f, 18.435f)
                curveTo(9.68054f, 18.8256f, 9.04738f, 18.8256f, 8.65685f, 18.435f)
                close()
            }
        }.build()
        return _check!!
    }

@Suppress("ObjectPropertyName")
private var _check: ImageVector? = null
