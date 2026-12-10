/* CupertinoSwitch geometry, controller curves and thumb shadows from the reference sample. */
package io.github.wlui.components.switch

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.wlui.theme.WLTheme
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Source: settings_page.dart:218, pp:0x3a1f8 CupertinoSwitch; switch painter _zM cid3640.
 * Geometry: layout59x39, track51x31, thumb28, travel20, press extension7.
 * _xM.initState 0x88ce20: position200ms, reaction300ms;
 *   0x88ceb8: linear controllers, position easeOut/easeIn initially; Flutter didUpdate switches to ease/ease.flipped.
 * 0x89fda4 + pp:0x54cd0: thumb shadows black0x26/blur8 and black0x0F/blur1, both offset(0,3), spread0.
 * Disabled opacity0.5 is corroborated by the matching SDK source; its target branch is not independently mapped.
 * The matching Flutter3.35.4 cupertino/switch.dart corroborates the paint/gesture formulas.
 * Compose adaptation: controlled callback, drag arbitration/velocity and Android shadows.
 */
@Composable
fun WLSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val controller = remember { Animatable(if (checked) 1f else 0f) }
    var dragging by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val dragged by interactions.collectIsDraggedAsState()
    val reaction by animateFloatAsState(
        targetValue = if (enabled && (pressed || dragged)) 1f else 0f,
        animationSpec = tween(300, easing = SwitchReaction),
        label = "CupertinoSwitch press",
    )
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val travel = with(density) { 20.dp.toPx() }
    LaunchedEffect(checked, dragging) {
        if (!dragging) {
            val target = if (checked) 1f else 0f
            controller.animateTo(target, tween((200 * abs(target - controller.value)).roundToInt(), easing = LinearEasing))
        }
    }
    val dragState = rememberDraggableState { delta ->
        scope.launch { controller.snapTo((controller.value + delta / travel * if (rtl) -1f else 1f).coerceIn(0f, 1f)) }
    }
    val value = controller.value
    val position = if (dragging) value else if (checked) SwitchPosition.transform(value) else 1f - SwitchPosition.transform(1f - value)
    val visualPosition = if (rtl) 1f - position else position
    val colorPosition = if (checked) SwitchColor.transform(value) else 1f - SwitchColor.transform(1f - value)
    val extension = 7f * reaction
    val track = lerp(WLTheme.colors.switchOff, WLTheme.colors.brand, colorPosition)
    Box(
        modifier = modifier.size(width = 59.dp, height = 39.dp).alpha(if (enabled) 1f else 0.5f)
            .toggleable(checked, enabled = enabled, role = Role.Switch, indication = null, interactionSource = interactions, onValueChange = onCheckedChange)
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                enabled = enabled,
                interactionSource = interactions,
                onDragStarted = { dragging = true },
                onDragStopped = {
                    val next = controller.value >= 0.5f
                    dragging = false
                    if (next != checked) onCheckedChange(next)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(width = 51.dp, height = 31.dp).background(track, CircleShape))
        Box(
            Modifier.align(Alignment.CenterStart)
                // Absolute x offset is used here; the source painter mirrors its position explicitly.
                .absoluteOffset {
                    val left = (5.5f + (20f - extension) * visualPosition).dp.toPx()
                    val start = if (rtl) left - (31f - extension).dp.toPx() else left
                    IntOffset(start.roundToInt(), 0)
                }
                .size(width = (28f + extension).dp, height = 28.dp)
                .dropShadow(CircleShape, Shadow(radius = 8.dp, color = Color(0x26000000), offset = DpOffset(0.dp, 3.dp)))
                .dropShadow(CircleShape, Shadow(radius = 1.dp, color = Color(0x0F000000), offset = DpOffset(0.dp, 3.dp)))
                .background(Color.White, CircleShape),
        )
    }
}

private val SwitchPosition = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
private val SwitchColor = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val SwitchReaction = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
