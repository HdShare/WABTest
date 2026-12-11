/* Vector geometry decoded from the reference sample: packages/weui/assets/icons/vg/ic_sheet_collapse.svg. */
/*
 * Asset provenance: packages/weui/assets/icons/vg/ic_sheet_collapse.svg;
 *   SHA-256 51f2d7a779defdf120eb165154b9998f1e5ba50c0873f295bd9b5846fe929096.
 */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

val WLIcons.Basic.Collapse: ImageVector
    get() {
        if (_collapse != null) return _collapse!!
        _collapse = ImageVector.Builder(
            name = "WL.Collapse",
            defaultWidth = 20.dp,
            defaultHeight = 10.dp,
            viewportWidth = 20f,
            viewportHeight = 10f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(9.29582f, 8.3466f)
                curveTo(9.68635f, 8.73713f, 10.3195f, 8.73713f, 10.71f, 8.3466f)
                lineTo(15.3062f, 3.75041f)
                lineTo(14.1277f, 2.5719f)
                lineTo(10.0029f, 6.69669f)
                lineTo(5.87814f, 2.5719f)
                lineTo(4.69963f, 3.75041f)
                lineTo(9.29582f, 8.3466f)
                close()
            }
        }.build()
        return _collapse!!
    }

@Suppress("ObjectPropertyName")
private var _collapse: ImageVector? = null
