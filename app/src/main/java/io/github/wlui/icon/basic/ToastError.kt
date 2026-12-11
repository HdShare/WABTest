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
 * Source: packages/weui/assets/icons/vg/toast_error.svg;
 *   SHA-256 caac95b5ee90e7e9be7cdc8400995e76bebc61175d2aa30a81fc44cbdeccb9a7.
 */
val WLIcons.Basic.ToastError: ImageVector
    get() {
        if (_toastError != null) return _toastError!!
        _toastError = ImageVector.Builder(name = "ToastError", defaultWidth = 20.dp, defaultHeight = 20.dp, viewportWidth = 20f, viewportHeight = 20f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(10.5494f, 5.35962f)
                lineTo(10.4762f, 11.2434f)
                lineTo(9.52401f, 11.2434f)
                lineTo(9.45076f, 5.35962f)
                lineTo(10.5494f, 5.35962f)
                close()
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(9.30428f, 13.5322f)
                curveTo(9.30428f, 13.9229f, 9.60946f, 14.228f, 10.0001f, 14.228f)
                curveTo(10.3968f, 14.228f, 10.6959f, 13.9229f, 10.6959f, 13.5322f)
                curveTo(10.6959f, 13.1355f, 10.3968f, 12.8364f, 10.0001f, 12.8364f)
                curveTo(9.60946f, 12.8364f, 9.30428f, 13.1355f, 9.30428f, 13.5322f)
                close()
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(1.66675f, 10.0003f)
                curveTo(1.66675f, 14.6027f, 5.39771f, 18.3337f, 10.0001f, 18.3337f)
                curveTo(14.6025f, 18.3337f, 18.3334f, 14.6027f, 18.3334f, 10.0003f)
                curveTo(18.3334f, 5.39795f, 14.6025f, 1.66699f, 10.0001f, 1.66699f)
                curveTo(5.39771f, 1.66699f, 1.66675f, 5.39795f, 1.66675f, 10.0003f)
                close()
                moveTo(17.3334f, 10.0003f)
                curveTo(17.3334f, 14.0504f, 14.0502f, 17.3337f, 10.0001f, 17.3337f)
                curveTo(5.94999f, 17.3337f, 2.66675f, 14.0504f, 2.66675f, 10.0003f)
                curveTo(2.66675f, 5.95024f, 5.94999f, 2.66699f, 10.0001f, 2.66699f)
                curveTo(14.0502f, 2.66699f, 17.3334f, 5.95024f, 17.3334f, 10.0003f)
                close()
            }
        }.build()
        return _toastError!!
    }

@Suppress("ObjectPropertyName")
private var _toastError: ImageVector? = null
