/* Vector geometry decoded from the reference sample: assets/icons/vg/tab/me_outlined.svg. */
package io.github.wlui.icon.basic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlui.icon.WLIcons

val WLIcons.Basic.Me: ImageVector
    get() {
        if (_me != null) return _me!!
        _me = ImageVector.Builder(
            name = "WL.Me",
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
                moveTo(15.0663f, 6.97154f)
                curveTo(15.0663f, 8.66756f, 13.6914f, 10.0424f, 11.9953f, 10.0424f)
                curveTo(10.2993f, 10.0424f, 8.92444f, 8.66756f, 8.92444f, 6.97154f)
                curveTo(8.92444f, 5.27553f, 10.2993f, 3.90063f, 11.9953f, 3.90063f)
                curveTo(13.6914f, 3.90063f, 15.0663f, 5.27553f, 15.0663f, 6.97154f)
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
                moveTo(20.0992f, 18.6546f)
                curveTo(20.0992f, 19.3681f, 20.0208f, 19.5747f, 19.9931f, 19.6241f)
                lineTo(19.9922f, 19.6257f)
                curveTo(19.9898f, 19.6279f, 19.9841f, 19.6326f, 19.9736f, 19.6397f)
                curveTo(19.9353f, 19.6657f, 19.832f, 19.7234f, 19.6043f, 19.7862f)
                curveTo(19.121f, 19.9197f, 18.3395f, 20.0096f, 17.0454f, 20.0553f)
                curveTo(15.7743f, 20.1001f, 14.1325f, 20.1004f, 11.9786f, 20.1004f)
                curveTo(9.82462f, 20.1004f, 8.18547f, 20.1001f, 6.91828f, 20.0553f)
                curveTo(5.62756f, 20.0096f, 4.85269f, 19.9197f, 4.37592f, 19.787f)
                curveTo(4.15192f, 19.7247f, 4.05261f, 19.6681f, 4.01773f, 19.6441f)
                curveTo(4.01048f, 19.6392f, 4.00595f, 19.6356f, 4.00347f, 19.6335f)
                curveTo(3.97517f, 19.5821f, 3.89844f, 19.3729f, 3.89844f, 18.6546f)
                curveTo(3.89844f, 18.5077f, 3.97917f, 18.1747f, 4.38118f, 17.6819f)
                curveTo(4.76972f, 17.2056f, 5.3725f, 16.6904f, 6.16178f, 16.2123f)
                curveTo(7.74519f, 15.2532f, 9.87422f, 14.5667f, 11.9786f, 14.5667f)
                curveTo(14.0836f, 14.5667f, 16.2239f, 15.2535f, 17.8188f, 16.2142f)
                curveTo(18.6138f, 16.6931f, 19.2216f, 17.2091f, 19.6135f, 17.686f)
                curveTo(20.0195f, 18.18f, 20.0992f, 18.5116f, 20.0992f, 18.6546f)
                close()
            }
        }.build()
        return _me!!
    }

@Suppress("ObjectPropertyName")
private var _me: ImageVector? = null
