/* Reference vector_graphics asset; absolute path coordinates are preserved. */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

/**
 * Source: packages/weui/assets/icons/vg/toast_processing.svg;
 *   SHA-256 389642f265007afef8a9281752d87cb1e6aed9465167237a30b4e0d5fb4f83bb.
 */
val WLIcons.Basic.ToastProcessing: ImageVector
    get() {
        if (_toastProcessing != null) return _toastProcessing!!
        _toastProcessing = ImageVector.Builder(name = "ToastProcessing", defaultWidth = 20.dp, defaultHeight = 20.dp, viewportWidth = 20f, viewportHeight = 20f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(9.5001f, 5.00033f)
                lineTo(10.5001f, 5.00033f)
                lineTo(10.5001f, 9.58609f)
                lineTo(13.7428f, 12.8288f)
                lineTo(13.0357f, 13.5359f)
                lineTo(9.50013f, 10.0003f)
                lineTo(9.5001f, 5.00033f)
                close()
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(10.0001f, 18.3337f)
                curveTo(5.39771f, 18.3337f, 1.66675f, 14.6027f, 1.66675f, 10.0003f)
                curveTo(1.66675f, 5.39795f, 5.39771f, 1.66699f, 10.0001f, 1.66699f)
                curveTo(14.6025f, 1.66699f, 18.3334f, 5.39795f, 18.3334f, 10.0003f)
                curveTo(18.3334f, 14.6027f, 14.6025f, 18.3337f, 10.0001f, 18.3337f)
                close()
                moveTo(10.0001f, 17.3337f)
                curveTo(14.0502f, 17.3337f, 17.3334f, 14.0504f, 17.3334f, 10.0003f)
                curveTo(17.3334f, 5.95024f, 14.0502f, 2.66699f, 10.0001f, 2.66699f)
                curveTo(5.94999f, 2.66699f, 2.66675f, 5.95024f, 2.66675f, 10.0003f)
                curveTo(2.66675f, 14.0504f, 5.94999f, 17.3337f, 10.0001f, 17.3337f)
                close()
            }
        }.build()
        return _toastProcessing!!
    }

@Suppress("ObjectPropertyName")
private var _toastProcessing: ImageVector? = null
