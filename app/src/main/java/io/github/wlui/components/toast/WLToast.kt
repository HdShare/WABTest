/* Source-backed transient feedback; state and overlay ownership are Compose adapters. */
package io.github.wlui.components.toast

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.wlui.components.loading.WLLoading
import io.github.wlui.components.text.WLIcon
import io.github.wlui.components.text.WLText
import io.github.wlui.icon.WLIcons
import io.github.wlui.icon.basic.ToastError
import io.github.wlui.icon.basic.ToastProcessing
import io.github.wlui.icon.basic.ToastSuccess
import io.github.wlui.layout.WLGlass
import io.github.wlui.theme.WLTheme
import kotlinx.coroutines.delay

/**
 * Compose ownership adapter.
 * A new request replaces the old one, including its timer.
 */
@Composable
fun rememberWLToastState(): WLToastState = remember { WLToastState() }

/**
 * Source: reference sample, wl_toast.dart, library ran, _FNb cid 4063.
 * 0x8db024: 300 ms controller in both directions, default lifetime 2000 ms.
 * 0x9bb4cc: easeOut cubic(0,0,0.58,1), opacity 0..1, scale 0.8..1.
 * 0x5e69d4: default center placement, safe-edge clearance 8.
 * Put this host in WLScaffold.overlay so glass never samples its own foreground.
 * Host/state are Compose adapters; no native Android Toast window or Material Snackbar.
 */
@Composable
fun WLToastHost(state: WLToastState, modifier: Modifier = Modifier) {
    val request = state.request ?: return
    key(request.id) {
        val progress = remember { Animatable(0f) }
        LaunchedEffect(request.id) {
            if (request.durationMillis != null) {
                delay(request.durationMillis)
                state.dismiss(request.id)
            }
        }
        LaunchedEffect(request.closing) {
            val target = if (request.closing) 0f else 1f
            progress.animateTo(target, tween((300 * kotlin.math.abs(target - progress.value)).toInt(), easing = LinearEasing))
            if (request.closing) state.complete(request.id)
        }
        Box(modifier.fillMaxSize().safeDrawingPadding().padding(8.dp), contentAlignment = Alignment.Center) {
            WLToastSurface(request, Modifier.graphicsLayer {
                val eased = ToastEaseOut.transform(progress.value)
                alpha = eased
                scaleX = 0.8f + eased * 0.2f
                scaleY = scaleX
            }.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
}

/**
 * 0x9bc540 emphasized: min 132x132, max width 320, padding 20x28, radius 24, icon 40, icon/text gap 16 (pp:0x350c8),
 *   text 15/21/500, maxLines 4.
 * 0x9bbe40 compact: max width 320, icon 20, gap 8 (pp:0x35068), single-line padding 16x8/radius16;
 *   multiline 16x12 with icon or 20x12 without/radius24.
 * pp:0x35058 #4C4C4C; pp:0x35060 black10% shadow offset(0,8), blur25.
 * 0x9bb928 text bubble: max264, padding12x6/radius16 for one line, 12x4/radius22 otherwise;
 *   black40%, backdrop sigma4, white 15/21/400.
 * ClipRRect -> BackdropFilter(srcOver) -> tinted Container;
 *   libapp 0x7806d0 passes tileMode -1, and libflutter 0x3a791c/0x3af6f4 resolves the backdrop mode to Mirror.
 * Android shadow/blur rasterization and text measurement are platform adapters.
 */
@Composable
private fun WLToastSurface(request: ToastRequest, modifier: Modifier) {
    val textOnly = request.layout == null
    val emphasized = request.layout == WLToastLayout.Emphasized
    val hasIcon = !textOnly && request.type != null
    val style = WLTheme.typography.body.copy(
        color = Color.White,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = if (textOnly) FontWeight.Normal else FontWeight.Medium,
        textAlign = TextAlign.Center,
    )
    BoxWithConstraints(modifier.sizeIn(maxWidth = if (textOnly) 264.dp else 320.dp)) {
        val density = LocalDensity.current
        val measurer = rememberTextMeasurer()
        val available = with(density) { (maxWidth - if (textOnly) 24.dp else if (hasIcon) 60.dp else 40.dp).roundToPx().coerceAtLeast(1) }
        val lines = measurer.measure(AnnotatedString(request.text), style, constraints = Constraints(maxWidth = available)).lineCount
        val multiline = lines > 1
        val radius = if (emphasized) 24.dp else if (multiline) { if (textOnly) 22.dp else 24.dp } else 16.dp
        val horizontal = if (textOnly) 12.dp else if (emphasized || !hasIcon && multiline) 20.dp else 16.dp
        val vertical = if (textOnly) { if (multiline) 4.dp else 6.dp } else if (emphasized) 28.dp else if (multiline) 12.dp else 8.dp
        val shape = RoundedCornerShape(radius)
        val surface = if (textOnly) Modifier else Modifier.dropShadow(shape, Shadow(radius = 25.dp, color = Color(0x1A000000), offset = DpOffset(0.dp, 8.dp)))
        WLGlass(
            shape = shape,
            modifier = surface.then(if (emphasized) Modifier.sizeIn(minWidth = 132.dp, minHeight = 132.dp) else Modifier),
            color = if (textOnly) Color(0x66000000) else Color(0xFF4C4C4C),
            borderWidth = 0.dp,
            blurSigma = if (textOnly) 4.dp else 0.dp,
        ) {
            if (emphasized) Column(Modifier.align(Alignment.Center).padding(horizontal, vertical), horizontalAlignment = Alignment.CenterHorizontally) {
                if (hasIcon) ToastIcon(request.type, 40)
                if (hasIcon && request.text.isNotEmpty()) Spacer(Modifier.height(16.dp))
                if (request.text.isNotEmpty()) WLText(text = request.text, color = Color.White, style = style, maxLines = 4, overflow = TextOverflow.Ellipsis)
            } else Row(Modifier.align(Alignment.Center).padding(horizontal, vertical), verticalAlignment = Alignment.CenterVertically) {
                if (hasIcon) {
                    ToastIcon(request.type, 20)
                    if (request.text.isNotEmpty()) Spacer(Modifier.width(8.dp))
                }
                if (request.text.isNotEmpty()) WLText(text = request.text, modifier = Modifier.weight(1f, fill = false), color = Color.White, style = style)
            }
        }
    }
}

/** 0x9bc2e8 uses original toast_*.svg assets or WLLoading; no substitute glyphs. */
@Composable
private fun ToastIcon(type: WLToastType, size: Int) {
    if (type == WLToastType.Loading) WLLoading(size = size.dp, color = Color.White)
    else WLIcon(
        imageVector = when (type) {
            WLToastType.Success -> WLIcons.Basic.ToastSuccess
            WLToastType.Error -> WLIcons.Basic.ToastError
            WLToastType.Processing -> WLIcons.Basic.ToastProcessing
            WLToastType.Loading -> error("Handled above")
        },
        contentDescription = null,
        modifier = Modifier.size(size.dp),
        tint = Color.White,
    )
}

// Public Dart enum names: ANb (pp:0xc558..0xc5b0), yNb (pp:0x35100/0x35108).
enum class WLToastType { Success, Loading, Error, Processing }
enum class WLToastLayout { Emphasized, Compact }

@Stable
class WLToastState internal constructor() {
    internal var request by mutableStateOf<ToastRequest?>(null)
        private set
    private var nextId = 0L

    /** The 2000 ms default comes from 0x8db024; null lifetime is caller-owned loading. */
    fun show(text: String, type: WLToastType, layout: WLToastLayout = WLToastLayout.Emphasized, durationMillis: Long? = 2000L) {
        require(durationMillis == null || durationMillis >= 0)
        request = ToastRequest(++nextId, text, type, layout, durationMillis)
    }

    /** The plain-text branch is 0x9bb928; it is not an invented public Dart enum value. */
    fun showText(text: String, durationMillis: Long = 2000L) {
        require(durationMillis >= 0)
        request = ToastRequest(++nextId, text, null, null, durationMillis)
    }

    fun dismiss() { request?.let { dismiss(it.id) } }
    internal fun dismiss(id: Long) { request?.takeIf { it.id == id }?.let { request = it.copy(closing = true) } }
    internal fun complete(id: Long) { if (request?.id == id) request = null }
}

internal data class ToastRequest(val id: Long, val text: String, val type: WLToastType?, val layout: WLToastLayout?, val durationMillis: Long?, val closing: Boolean = false)
private val ToastEaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
