/*
 * Circular clear-input mark decoded from the reference sample; preserves the source viewport and absolute geometry.
 * Source: assets/icons/vg/icon_clear_filled.svg.
 * The theme supplies source color and opacity; opaque geometry avoids applying alpha twice.
 */

/*
 * Asset provenance: assets/icons/vg/icon_clear_filled.svg;
 *   SHA-256 4e9d6dc92dca214fbacebc707ced98cbe8ab189985b5617b26d77516250016a1.
 */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

/** Circular clear-input mark; the consuming component determines its display size. */
val WLIcons.Basic.SearchCleanup: ImageVector
    get() {
        if (_searchCleanup != null) return _searchCleanup!!
        _searchCleanup = ImageVector.Builder(
            name = "WL.SearchCleanup",
            defaultWidth = 20.dp,
            defaultHeight = 20.dp,
            viewportWidth = 20f,
            viewportHeight = 20f,
            autoMirror = false,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(10f, 1.66699f)
                curveTo(5.39762f, 1.66699f, 1.66667f, 5.39795f, 1.66667f, 10.0003f)
                curveTo(1.66667f, 14.6027f, 5.39762f, 18.3337f, 10f, 18.3337f)
                curveTo(14.6024f, 18.3337f, 18.3333f, 14.6027f, 18.3333f, 10.0003f)
                curveTo(18.3333f, 5.39795f, 14.6024f, 1.66699f, 10f, 1.66699f)
                close()
                moveTo(10f, 8.75033f)
                lineTo(12.75f, 6.00033f)
                lineTo(14f, 7.25033f)
                lineTo(11.25f, 10.0003f)
                lineTo(14f, 12.7503f)
                lineTo(12.75f, 14.0003f)
                lineTo(10f, 11.2503f)
                lineTo(7.25f, 14.0003f)
                lineTo(6f, 12.7503f)
                lineTo(8.75f, 10.0003f)
                lineTo(6f, 7.25033f)
                lineTo(7.25f, 6.00033f)
                lineTo(10f, 8.75033f)
                close()
            }
        }.build()
        return _searchCleanup!!
    }

@Suppress("ObjectPropertyName")
private var _searchCleanup: ImageVector? = null
