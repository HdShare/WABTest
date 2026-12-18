/* A rotating sweep-gradient indicator recovered from the reference sample, wl_loading.dart. */
package io.github.wlui.components.loading

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlui.theme.WLTheme

/**
 * Source: reference sample, wl_loading.dart, library pan, cid 4727/5347.
 * 0x8dbe18 + pp:0x908: repeat period 1,000,000 us; 0x9c2638: angle = value * 2*pi.
 * 0x9c2504: stroke = size/10.
 * Painter 0x85cae8: transparent-to-color sweep over 3*pi/2, a 270-degree arc and a filled endpoint of radius stroke/2.
 * The caller supplies the size/color, as in the Dart constructor; there is no MD3 spinner.
 */
@Composable
fun WLLoading(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = WLTheme.colors.text,
) {
    require(size > 0.dp)
    val transition = rememberInfiniteTransition(label = "WLLoading")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "WLLoading rotation",
    )
    Canvas(modifier.size(size).semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }) {
        val stroke = this.size.minDimension / 10f
        val radius = (this.size.minDimension - stroke) / 2f
        val topLeft = Offset(center.x - radius, center.y - radius)
        rotate(angle) {
            drawArc(
                brush = Brush.sweepGradient(
                    0f to color.copy(alpha = 0f),
                    0.75f to color,
                    1f to color,
                    center = center,
                ),
                startAngle = 0f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = stroke),
            )
            drawCircle(color, radius = stroke / 2f, center = Offset(center.x, center.y - radius))
        }
    }
}
