/*
 * Android backdrop adapter for original filters: WLNavigationInput0xa5322c/WLBottomNavigationBar0xa4cf30 use sigma10;
 *   text-toast0x9bb928 uses sigma4.
 * RenderEffect requiresAPI31; disabled/API28-30 omit blur but retain source surface colors/borders/shadows.
 * Reference libflutter 0x3a791c selects Mirror for BackdropFilter.
 * Blur the full body before the destination clip, rather than filtering a Toast-sized source buffer.
 */
package io.github.wlui.layout

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlui.theme.WLTheme

internal class WLBackdrop(val layer: GraphicsLayer) {
    var coordinates: LayoutCoordinates? = null
}
private class GlassCoordinates { var value: LayoutCoordinates? = null }
internal val LocalWLBackdrop = staticCompositionLocalOf<WLBackdrop?> { null }

@Composable
internal fun WLGlass(
    shape: Shape,
    modifier: Modifier = Modifier,
    color: Color = WLTheme.colors.glass,
    borderColor: Color = WLTheme.colors.glassBorder,
    borderWidth: Dp = 0.5.dp,
    shadow: Shadow? = null,
    blurSigma: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val backdrop = LocalWLBackdrop.current
    val position = remember { GlassCoordinates() }
    Box(
        modifier.then(if (shadow != null) Modifier.dropShadow(shape, shadow) else Modifier)
            .clip(shape)
            .then(if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, shape) else Modifier),
    ) {
        if (blurSigma > 0.dp && WLTheme.blurEnabled && backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val filteredBody = rememberGraphicsLayer()
            val sourceToTarget = remember { Matrix() }
            val density = LocalDensity.current
            val effect = remember(blurSigma, density) {
                with(density) { BlurEffect(blurSigma.toPx(), blurSigma.toPx(), TileMode.Mirror) }
            }
            Box(
                Modifier.matchParentSize().onGloballyPositioned { position.value = it }
                    .drawBehind {
                        val source = backdrop.coordinates
                        val target = position.value
                        if (source != null && target != null && source.isAttached && target.isAttached) {
                            // A backdrop filter reads the body before the glass shape clips its result.
                            // Keeping the input in body coordinates prevents a small destination layer
                            //   from extending one sampled button color across the entire text Toast.
                            filteredBody.renderEffect = effect
                            filteredBody.record(size = backdrop.layer.size) { drawLayer(backdrop.layer) }
                            sourceToTarget.reset()
                            target.transformFrom(source, sourceToTarget)
                            withTransform({ transform(sourceToTarget) }) { drawLayer(filteredBody) }
                        }
                    },
            )
        }
        Box(Modifier.matchParentSize().background(color))
        content()
    }
}
