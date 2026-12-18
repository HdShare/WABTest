/*
 * Source: text_translation_page.dart0x948640 -> AppHeader0xa285e4 -> menu0x949978;
 *   position0x9496a4: anchor bottom+8, physical left/right by screen half.
 * White/radius16/border0.5/#1A000000, shadow black8%/blur20/offset(0,4), icon24/gap4/font15/400.
 * Expanded hit area10 is included in row padding; business item is app-owned.
 * No original entrance animation.
 */
package io.github.wlui.components.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.wlui.components.text.WLIcon
import io.github.wlui.components.text.WLText
import io.github.wlui.theme.WLTheme

@Composable
fun WLMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val colors = WLTheme.colors
    val gap = with(LocalDensity.current) { 8.dp.roundToPx() }
    val position = remember(gap) { WLMenuPositionProvider(gap) }
    val shape = RoundedCornerShape(16.dp)
    Popup(
        popupPositionProvider = position,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier.width(IntrinsicSize.Max)
                .dropShadow(shape, Shadow(radius = 20.dp, color = Color.Black.copy(alpha = 0.08f), offset = DpOffset(0.dp, 4.dp)))
                .clip(shape)
                .background(colors.surface)
                .border(0.5.dp, colors.divider, shape)
                // Move the original 10-unit hit padding into the row without changing visual bounds.
                .padding(horizontal = 16.dp, vertical = 12.dp - MenuHitExpansion),
            content = content,
        )
    }
}

@Composable
fun WLMenuItem(
    text: String,
    imageVector: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = WLTheme.colors
    Row(
        modifier.fillMaxWidth().clickable(
            enabled = enabled,
            role = Role.Button,
            indication = null,
            interactionSource = null,
            onClick = onClick,
        ).padding(vertical = MenuHitExpansion),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        WLIcon(imageVector = imageVector, contentDescription = null, modifier = Modifier.size(24.dp), tint = colors.strongIcon)
        WLText(
            text = text,
            color = colors.strongText,
            style = WLTheme.typography.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = TextUnit.Unspecified),
            maxLines = 1,
        )
    }
}

/** Matches the physical left/right anchor branch in talk_translation_page.dart. */
internal class WLMenuPositionProvider(private val gap: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset(
        x = if (anchorBounds.center.x < windowSize.width / 2) anchorBounds.left else anchorBounds.right - popupContentSize.width,
        y = anchorBounds.bottom + gap,
    )
}

// ExpandedHitArea in talk_translation_page.dart extends each row vertically by 10.
private val MenuHitExpansion = 10.dp
