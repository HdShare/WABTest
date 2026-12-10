/*
 * Source: wl_top_navigation_bar.dart0xa52750/0xa52540, progressive filter0xa52b24 and mask0xa52d58: sigma10,
 *   extension25, status-inset-dependent fade; uniform #B3FFFFFF/#99222222.
 * GraphicsLayer, DstIn and API31 RenderEffect are Android adapters; no pixel-equivalence claim.
 */
package io.github.wlui.components.topappbar

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.wlui.layout.LocalWLBackdrop
import io.github.wlui.theme.WLTheme

private class BackdropCoordinates { var value: LayoutCoordinates? = null }

@Composable
internal fun WLTopBarBackdrop(appearance: WLTopBarAppearance, modifier: Modifier = Modifier) {
    val backdrop = LocalWLBackdrop.current
    val position = remember { BackdropCoordinates() }
    val density = LocalDensity.current
    val topInset = WindowInsets.safeDrawing.getTop(density).toFloat()
    val extension = with(density) { 25.dp.roundToPx() }
    val dark = WLTheme.isDark
    val tint = if (dark) Color(0x99222222) else WLTheme.colors.topBarBlurTint
    val fadingTint = if (dark) Color.Black.copy(alpha = 0.2f) else WLTheme.colors.background
    val uniform = appearance == WLTopBarAppearance.Blur
    Box(modifier.clipToBounds()) {
        if (WLTheme.blurEnabled && backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && (uniform || !dark)) {
            Layout(
                modifier = Modifier.matchParentSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        if (!uniform) {
                            // The APK's shader stays opaque through the status bar and fades to zero at the bottom.
                            val stop = (topInset / size.height).coerceIn(0f, 0.999f)
                            drawRect(
                                brush = Brush.verticalGradient(stop to Color.White, 1f to Color.Transparent),
                                blendMode = BlendMode.DstIn,
                            )
                        }
                    },
                content = {
                    Box(
                        Modifier.onGloballyPositioned { position.value = it }
                            .graphicsLayer {
                                renderEffect = BlurEffect(10.dp.toPx(), 10.dp.toPx(), TileMode.Clamp)
                            }
                            .drawBehind {
                                val source = backdrop.coordinates
                                val target = position.value
                                if (source != null && target != null && source.isAttached && target.isAttached) {
                                    val origin = target.localPositionOf(source, Offset.Zero)
                                    translate(origin.x, origin.y) { drawLayer(backdrop.layer) }
                                }
                            },
                    )
                },
            ) { measurables, constraints ->
                // Sample beyond the visible bar so blur does not clamp to a cropped strip of content.
                val child = measurables.single().measure(
                    Constraints.fixed(constraints.maxWidth, constraints.maxHeight + extension * 2),
                )
                layout(constraints.maxWidth, constraints.maxHeight) { child.place(0, -extension) }
            }
        }
        Box(
            Modifier.matchParentSize().then(
                if (uniform) Modifier.background(tint) else Modifier.drawBehind {
                    val stop = (topInset / size.height).coerceIn(0f, 0.999f)
                    drawRect(Brush.verticalGradient(stop to fadingTint, 1f to fadingTint.copy(alpha = 0f)))
                },
            ),
        )
    }
}
