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
 * Source: packages/weui/assets/icons/vg/toast_success.svg;
 *   SHA-256 a7d7df8b9a2498df02c71b67e6f98fc11523dcdd32f04dd64678665650371a63.
 */
val WLIcons.Basic.ToastSuccess: ImageVector
    get() {
        if (_toastSuccess != null) return _toastSuccess!!
        _toastSuccess = ImageVector.Builder(name = "ToastSuccess", defaultWidth = 20.dp, defaultHeight = 20.dp, viewportWidth = 20f, viewportHeight = 20f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(7.38655f, 13.847f)
                lineTo(2.96714f, 9.42762f)
                lineTo(2.08325f, 10.3115f)
                lineTo(7.033f, 15.2612f)
                curveTo(7.22826f, 15.4565f, 7.54484f, 15.4565f, 7.74011f, 15.2612f)
                lineTo(17.6985f, 5.30283f)
                lineTo(16.8146f, 4.41895f)
                lineTo(7.38655f, 13.847f)
                close()
            }
        }.build()
        return _toastSuccess!!
    }

@Suppress("ObjectPropertyName")
private var _toastSuccess: ImageVector? = null
