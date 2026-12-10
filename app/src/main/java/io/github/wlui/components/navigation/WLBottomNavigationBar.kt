/*
 * Source: wl_bottom_navigation_bar.dart _VMb0xa4c630;
 *   paint0xa4cf30, border0xa4d0f8: outer56/inner48/padding4, slots94/94/99, selection width64.
 * Animation0xa4d4e4/0xa4d4f0: cubic(.42,0,.58,1)/260ms.
 * Light shadow8%/blur20, dark3%/blur10, offset(0,4), blur10; only light border1.
 * Pointer recognition is a Compose adapter.
 */
package io.github.wlui.components.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.wlui.components.text.WLIcon
import io.github.wlui.components.text.WLText
import io.github.wlui.layout.WLGlass
import io.github.wlui.theme.WLTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Immutable
data class WLNavigationItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector = icon)

enum class WLNavigationLabelVisibility { IconOnly, LabelOnly, IconAndLabel }

@Composable
fun WLBottomNavigationBar(
    items: List<WLNavigationItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    labelVisibility: WLNavigationLabelVisibility = WLNavigationLabelVisibility.IconOnly,
) {
    require(items.isNotEmpty()) { "Navigation requires at least one item" }
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }
    val colors = WLTheme.colors
    val height = when (labelVisibility) {
        WLNavigationLabelVisibility.IconOnly -> 56.dp
        WLNavigationLabelVisibility.LabelOnly -> 48.dp
        WLNavigationLabelVisibility.IconAndLabel -> 64.dp
    }
    val segmentWidth = if (labelVisibility == WLNavigationLabelVisibility.IconAndLabel) 99.dp else 94.dp
    val widthPx = with(LocalDensity.current) { segmentWidth.toPx() }
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val position = remember { Animatable(widthPx * selectedIndex) }
    val scope = rememberCoroutineScope()
    var dragX by remember(items.size) { mutableFloatStateOf(Float.NaN) }
    LaunchedEffect(selectedIndex, widthPx) {
        position.animateTo(widthPx * selectedIndex, tween(260, easing = NavigationEasing))
    }
    // _VMb.field_1f is explicitly RMb.dark, not the presence of a trailing item.
    val dark = WLTheme.isDark
    WLGlass(
        shape = CircleShape,
        modifier = modifier.height(height).width(segmentWidth * items.size + 8.dp),
        borderColor = Color.White,
        borderWidth = if (dark) 0.dp else 1.dp,
        shadow = Shadow(
            radius = if (dark) 10.dp else 20.dp,
            color = Color.Black.copy(alpha = if (dark) 0.03f else 0.08f),
            offset = DpOffset(0.dp, 4.dp),
        ),
    ) {
        Box(
            Modifier.align(Alignment.CenterStart).padding(start = 4.dp)
                .graphicsLayer { translationX = direction * if (dragX.isNaN()) position.value else dragX }
                .size(width = segmentWidth, height = height - 8.dp).background(colors.selection, CircleShape),
        )
        Row(
            Modifier.selectableGroup().padding(4.dp)
                .pointerInput(items.size, selectedIndex, widthPx, direction) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            scope.launch { position.stop() }
                            val logicalX = if (direction < 0f) size.width - offset.x else offset.x
                            dragX = (logicalX - widthPx / 2).coerceIn(0f, widthPx * items.lastIndex)
                        },
                        onDragEnd = {
                            val end = dragX
                            val next = (end / widthPx).roundToInt().coerceIn(items.indices)
                            scope.launch {
                                // Start the release animation at the finger position.
                                position.snapTo(end)
                                dragX = Float.NaN
                                if (next != selectedIndex) onSelected(next)
                                else position.animateTo(widthPx * selectedIndex, tween(260, easing = NavigationEasing))
                            }
                        },
                        onDragCancel = {
                            val end = dragX
                            scope.launch {
                                position.snapTo(end)
                                dragX = Float.NaN
                                position.animateTo(widthPx * selectedIndex, tween(260, easing = NavigationEasing))
                            }
                        },
                    ) { change, amount ->
                        change.consume()
                        dragX = (dragX + amount * direction).coerceIn(0f, widthPx * items.lastIndex)
                    }
                },
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Column(
                    Modifier.size(width = segmentWidth, height = height - 8.dp)
                        .selectable(selected, role = Role.Tab, indication = null, interactionSource = null, onClick = { if (!selected) onSelected(index) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (labelVisibility != WLNavigationLabelVisibility.LabelOnly) {
                        WLIcon(
                            imageVector = if (selected) item.selectedIcon else item.icon,
                            contentDescription = if (labelVisibility == WLNavigationLabelVisibility.IconOnly) item.label else null,
                            modifier = Modifier.size(if (labelVisibility == WLNavigationLabelVisibility.IconOnly) 30.dp else 24.dp),
                            tint = if (selected) colors.brand else colors.text,
                        )
                    }
                    if (labelVisibility != WLNavigationLabelVisibility.IconOnly) {
                        WLText(
                            text = item.label,
                            modifier = Modifier.padding(top = if (labelVisibility == WLNavigationLabelVisibility.IconAndLabel) 2.dp else 0.dp),
                            color = if (selected) colors.brand else colors.text,
                            style = WLTheme.typography.body,
                        )
                    }
                }
            }
        }
    }
}

// wl_bottom_navigation_bar.dart: Duration(microseconds: 260000), Curves.easeInOut.
private val NavigationEasing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
