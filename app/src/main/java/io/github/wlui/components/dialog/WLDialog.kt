/* Centered WLDialog with the original content metrics, action row and fade transition. */
package io.github.wlui.components.dialog

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import io.github.wlui.components.text.WLText
import io.github.wlui.theme.WLTheme
import kotlinx.coroutines.launch

/**
 * Source: reference sample, wl_dialog.dart, library man, content cid 5027.
 * 0xa4ef80: width 320, radius 16, content padding 24/32, centered 17/23.8 text; title 500 / #E5000000;
 *   message with title 400 / #8C000000; gap 16.
 * 0xa4f5d0: 64-high equal-width actions, 0.5 separators / #1A000000.
 * 0x9c216c: action font 17/23.8/500, pressed black 10%, horizontal padding 16.
 * 0xa4f790: primary action #576B95, secondary #E5000000 (not a filled WLButton).
 * Show chain 0xd6072c -> 0x694d34: 200 ms, scrim #80000000; 0x8af0f4: FadeTransition with cubic(0,0,0.58,1).
 * No scale animation.
 * Android adaptation: owns a Dialog window/back handling and disables its extra system dim.
 */
@Composable
fun WLDialog(
    message: String,
    actions: List<WLDialogAction>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    require(actions.isNotEmpty())
    val colors = WLTheme.colors
    val dark = WLTheme.isDark
    val contentDensity = LocalDensity.current
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val dismiss by rememberUpdatedState(onDismissRequest)
    var closing by remember { mutableStateOf(false) }
    fun close(action: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            progress.animateTo(0f, tween((200 * progress.value).toInt(), easing = LinearEasing))
            action()
        }
    }
    Dialog(
        onDismissRequest = { close(dismiss) },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // Dialog creates a new platform owner; preserve the caller's density and fontScale.
        CompositionLocalProvider(LocalDensity provides contentDensity) {
            val window = (LocalView.current.parent as? DialogWindowProvider)?.window
            SideEffect {
                window?.let {
                    it.setDimAmount(0f)
                    WindowCompat.getInsetsController(it, it.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
            }
            LaunchedEffect(Unit) { progress.animateTo(1f, tween(200, easing = LinearEasing)) }
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().graphicsLayer { alpha = WLDialogFade.transform(progress.value) }
                    .background(Color(0x80000000))
                    .clickable(enabled = !closing, indication = null, interactionSource = null) { close(dismiss) })
                Column(
                    modifier = modifier.align(Alignment.Center).safeDrawingPadding().widthIn(max = 320.dp).fillMaxWidth()
                        .graphicsLayer { alpha = WLDialogFade.transform(progress.value) }
                        .clip(RoundedCornerShape(16.dp)).background(colors.surface)
                        .pointerInput(Unit) { detectTapGestures {} },
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        val style = WLTheme.typography.body.copy(fontSize = 17.sp, lineHeight = 23.8.sp, textAlign = TextAlign.Center)
                        if (title != null) {
                            WLText(text = title, color = colors.text, style = style.copy(fontWeight = FontWeight.Medium))
                            if (message.isNotEmpty()) Spacer(Modifier.height(16.dp))
                        }
                        if (message.isNotEmpty()) WLText(
                            text = message,
                            color = if (title != null) colors.description else colors.text,
                            style = style.copy(fontWeight = if (title != null) FontWeight.Normal else FontWeight.Medium),
                        )
                    }
                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(colors.divider))
                    Row(Modifier.fillMaxWidth().height(64.dp)) {
                        actions.forEachIndexed { index, action ->
                            if (index > 0) Box(Modifier.width(0.5.dp).height(64.dp).background(colors.divider))
                            WLDialogActionButton(action, enabled = !closing && action.enabled, modifier = Modifier.weight(1f)) { close(action.onClick) }
                        }
                    }
                }
            }
        }
    }
}

/** Convenience for the app's existing confirmation flow; visual actions remain original WLDialog actions. */
@Composable
fun WLDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "确定",
    cancelText: String? = null,
    confirmEnabled: Boolean = true,
) {
    val actions = buildList {
        if (cancelText != null) add(WLDialogAction(cancelText, WLDialogActionStyle.Secondary, onClick = onDismissRequest))
        add(WLDialogAction(confirmText, WLDialogActionStyle.Primary, confirmEnabled, onConfirm))
    }
    WLDialog(message = message, actions = actions, onDismissRequest = onDismissRequest, modifier = modifier, title = title)
}

@Composable
private fun WLDialogActionButton(action: WLDialogAction, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = WLTheme.colors
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    Box(modifier.height(64.dp).background(if (pressed && enabled) colors.neutralPressed else Color.Transparent)
        .clickable(enabled = enabled, role = Role.Button, interactionSource = interactions, indication = null, onClick = onClick)
        .padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
        WLText(
            text = action.text,
            color = if (action.style == WLDialogActionStyle.Primary) colors.link else colors.text,
            style = WLTheme.typography.title.copy(fontSize = 17.sp, lineHeight = 23.8.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// Dart action-style enum at pp:0x2ebd8/0x2ebe0; no unverified destructive color variant.
enum class WLDialogActionStyle { Primary, Secondary }
data class WLDialogAction(val text: String, val style: WLDialogActionStyle, val enabled: Boolean = true, val onClick: () -> Unit)
private val WLDialogFade = CubicBezierEasing(0f, 0f, 0.58f, 1f)
