/* Modal half-sheet with owned animation, keyboard insets and callbacks after exit. */
package io.github.wlui.components.sheet

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import io.github.wlui.components.button.WLButton
import io.github.wlui.components.button.WLButtonSize
import io.github.wlui.components.text.WLIcon
import io.github.wlui.components.text.WLText
import io.github.wlui.icon.WLIcons
import io.github.wlui.icon.basic.Collapse
import io.github.wlui.theme.WLTheme

/**
 * Source: wl_half_sheet.dart content 0xa4fa60, toolbar 0xa4fcbc (height64/padding16), small WLButton action 0xa4fefc;
 *   collapse 0xa50044 uses the original 24 circle/20x10 asset.
 * Edit-name entrance: 0x989d64 -> 0x93c784 -> 0x8e62d4 -> aT cid2563 (ModalBottomSheetRoute).
 * 0x93c7d8 explicitly supplies black60% scrim and transparent route surface.
 * _ModalBottomSheet state 0xa7857c initializes pp:0x4b0e8 cubic(0,0,0.2,1).
 * Route defaults corroborated by Flutter3.35.4 material/bottom_sheet.dart: 250/200ms;
 *   the standard ModalRoute barrier uses ease.
 * These are Flutter route values, not Compose defaults.
 * Android adaptation: Dialog window, IME/insets, controlled close callback after exit.
 */
@Composable
fun WLHalfSheet(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    WLModal(onDismissRequest = onDismissRequest, modifier = modifier) { close ->
        WLSheetToolbar(
            title = title,
            onCollapse = { close(onDismissRequest) },
            actionText = actionText,
            onAction = onAction?.let { action -> { close(action) } },
            actionEnabled = actionEnabled,
        )
        content()
    }
}

@Composable
internal fun WLModal(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    maxHeightFraction: Float = 1f,
    onEntered: (() -> Unit)? = null,
    content: @Composable ColumnScope.(close: (afterClose: () -> Unit) -> Unit) -> Unit,
) {
    require(maxHeightFraction > 0f && maxHeightFraction <= 1f)
    val dark = WLTheme.isDark
    val contentDensity = LocalDensity.current
    val progress = remember { Animatable(0f) }
    val dismiss by rememberUpdatedState(onDismissRequest)
    val entered by rememberUpdatedState(onEntered)
    var afterClose by remember { mutableStateOf<(() -> Unit)?>(null) }
    val closing = afterClose != null
    fun close(action: () -> Unit) {
        if (afterClose == null) afterClose = action
    }
    Dialog(
        onDismissRequest = { close(dismiss) },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // Dialog creates a new platform owner; preserve the caller's density and fontScale.
        CompositionLocalProvider(LocalDensity provides contentDensity) {
            val window = (LocalView.current.parent as? DialogWindowProvider)?.window
            val focusManager = LocalFocusManager.current
            val keyboard = LocalSoftwareKeyboardController.current
            // A second system dim would multiply the explicitly drawn scrim.
            SideEffect {
                window?.let {
                    it.setDimAmount(0f)
                    WindowCompat.getInsetsController(it, it.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
            }
            DisposableEffect(keyboard) { onDispose { keyboard?.hide() } }
            // Closing cancels pending entrance work, including deferred focus.
            LaunchedEffect(closing) {
                val action = afterClose
                if (action == null) {
                    progress.animateTo(1f, tween(250, easing = LinearEasing))
                    if (afterClose == null) entered?.invoke()
                } else {
                    focusManager.clearFocus(force = true)
                    keyboard?.hide()
                    progress.animateTo(0f, tween((200 * progress.value).toInt(), easing = LinearEasing))
                    action()
                }
            }
            Box(Modifier.fillMaxSize()) {
                // Keep the barrier in window coordinates; only the sheet layout consumes IME insets.
                Box(
                    Modifier.fillMaxSize().graphicsLayer { alpha = HalfSheetBarrierCurve.transform(progress.value) }
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable(enabled = !closing, indication = null, interactionSource = null) { close(dismiss) },
                )
                BoxWithConstraints(Modifier.fillMaxSize().imePadding()) {
                    Column(
                        modifier = modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = maxHeight * maxHeightFraction)
                            .graphicsLayer { translationY = size.height * (1f - HalfSheetSlideCurve.transform(progress.value)) }
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .background(WLTheme.colors.surface)
                            .pointerInput(Unit) { detectTapGestures {} }
                            .navigationBarsPadding(),
                    ) { content(::close) }
                }
            }
        }
    }
}

@Composable
internal fun WLSheetToolbar(
    title: String,
    onCollapse: () -> Unit,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionEnabled: Boolean = true,
) {
    Box(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp)) {
        WLText(
            text = title,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 72.dp),
            style = WLTheme.typography.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            Modifier.align(Alignment.CenterStart).size(44.dp)
                .clickable(role = Role.Button, indication = null, interactionSource = null, onClick = onCollapse),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(Modifier.size(24.dp).background(WLTheme.colors.field, CircleShape), contentAlignment = Alignment.Center) {
                WLIcon(
                    imageVector = WLIcons.Basic.Collapse,
                    contentDescription = "收起",
                    modifier = Modifier.size(width = 20.dp, height = 10.dp),
                )
            }
        }
        if (actionText != null && onAction != null) {
            WLButton(
                text = actionText,
                size = WLButtonSize.Small,
                onClick = onAction,
                modifier = Modifier.align(Alignment.CenterEnd),
                enabled = actionEnabled,
            )
        }
    }
}

private val HalfSheetSlideCurve = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val HalfSheetBarrierCurve = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
