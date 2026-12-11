/* Adapts the reference asset packages/multi_translation/lib/src/assets/vg/history.svg by omitting its clock hands. */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

val WLIcons.Basic.Refresh: ImageVector
    get() {
        if (_refresh != null) return _refresh!!
        _refresh = ImageVector.Builder(
            name = "WL.Refresh",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.23205f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                strokeLineMiter = 4f,
            ) {
                moveTo(6.61818f, 5.87759f)
                curveTo(8.07133f, 4.57698f, 9.9903f, 3.78613f, 12.094f, 3.78613f)
                curveTo(16.6303f, 3.78613f, 20.3077f, 7.46353f, 20.3077f, 11.9998f)
                curveTo(20.3077f, 16.5361f, 16.6303f, 20.2135f, 12.094f, 20.2135f)
                curveTo(8.51768f, 20.2135f, 5.47522f, 17.9279f, 4.34766f, 14.7377f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.23205f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            ) {
                moveTo(5.75586f, 3.78613f)
                lineTo(5.75586f, 6.28935f)
                curveTo(5.75586f, 6.44056f, 5.87844f, 6.56314f, 6.02965f, 6.56314f)
                lineTo(8.53287f, 6.56314f)
            }
        }.build()
        return _refresh!!
    }

@Suppress("ObjectPropertyName")
private var _refresh: ImageVector? = null
