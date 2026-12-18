/* Source-backed primary, secondary, disabled and loading actions from wl_button.dart. */
package io.github.wlui.components.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.wlui.components.loading.WLLoading
import io.github.wlui.components.text.WLText
import io.github.wlui.theme.WLTheme

/**
 * Source: reference sample, wl_button.dart, library lan, cid 4730, build 0x9c1310.
 * Getters: 0x9c1ff8 height 32/40/48; 0x9c1f50 horizontal padding 12/16/20; 0x9c1eb0 font 14/14/17;
 *   0x9c1f00 loading icon 18/20/24; gap = 4 (0x9c1618).
 * Text weight 500, height 1.4.
 * pp:0x4a2d8 references side-only xda (cid 3282).
 * Its class layout matches SDK StadiumBorder;
 *   the capsule mapping is an inference, not an independently recovered getOuterPath.
 * CircleShape is the Compose renderer.
 * AnimatedContainer at 0x9c1a44 uses 100 ms (pp:0x6f90), with its linear default.
 * Half-sheet action 0xa4fefc explicitly selects small.
 * Large is the Compose API default.
 * Light colors retain the recovered Dart branches; dark colors use the semantic palette.
 */
@Composable
fun WLButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: WLButtonType = WLButtonType.Primary,
    size: WLButtonSize = WLButtonSize.Large,
    enabled: Boolean = true,
    loading: Boolean = false,
    block: Boolean = false,
) {
    val colors = WLTheme.colors
    val actualType = if (enabled) type else WLButtonType.Disabled
    val clickable = actualType != WLButtonType.Disabled && !loading
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = when (actualType) {
            WLButtonType.Primary -> if (pressed && clickable) colors.brandPressed else colors.brand
            WLButtonType.Secondary -> if (pressed && clickable) colors.neutralPressed else colors.neutralFill
            WLButtonType.Disabled -> colors.neutralFill
        },
        animationSpec = tween(100, easing = LinearEasing),
        label = "WLButton background",
    )
    // 0x9c1fa0 supplies the light foregrounds; the dark palette maps the same roles.
    val foreground = when (actualType) {
        WLButtonType.Primary -> colors.onBrand
        WLButtonType.Secondary -> colors.text
        WLButtonType.Disabled -> colors.hint
    }
    Row(
        modifier = modifier.then(if (block) Modifier.fillMaxWidth() else Modifier)
            .height(size.height.dp).clip(CircleShape).background(background)
            .clickable(
                enabled = clickable,
                role = Role.Button,
                interactionSource = interactions,
                indication = null,
                onClick = onClick,
            ).padding(horizontal = size.horizontalPadding.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            WLLoading(size = size.iconSize.dp, color = foreground)
            Spacer(Modifier.width(4.dp))
        }
        WLText(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            color = foreground,
            style = WLTheme.typography.body.copy(
                fontSize = size.fontSize.sp,
                lineHeight = (size.fontSize * 1.4f).sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// Enum names and ordering: pp:0x2e828/0x316e0, strings at pp:0x3f1a0/0x3f1a8.
enum class WLButtonType { Primary, Secondary, Disabled }
enum class WLButtonSize(internal val height: Int, internal val horizontalPadding: Int, internal val fontSize: Int, internal val iconSize: Int) {
    Small(32, 12, 14, 18), Medium(40, 16, 14, 20), Large(48, 20, 17, 24),
}
