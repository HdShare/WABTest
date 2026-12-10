/*
 * Source: wl_top_navigation_bar.dart0xa51b8c ->0xa5242c and AppHeader0xa285e4: 40x40 circle, glyph24,
 *   white/#222222 at60%, light border1, shadow black20/255/blur20/offset(0,4).
 * Kotlin public helper combines the private back/action button structures.
 */
package io.github.wlui.components.topappbar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.wlui.components.text.WLIcon
import io.github.wlui.layout.WLGlass
import io.github.wlui.theme.WLTheme

@Composable
fun WLNavigationButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
) {
    val dark = WLTheme.isDark
    WLGlass(
        shape = CircleShape,
        modifier = modifier.size(40.dp).clickable(
            enabled = enabled,
            role = Role.Button,
            indication = null,
            interactionSource = null,
            onClick = onClick,
        ),
        color = (if (dark) Color(0xFF222222) else Color.White).copy(alpha = 0.6f),
        borderColor = Color.White,
        borderWidth = if (dark) 0.dp else 1.dp,
        shadow = Shadow(radius = 20.dp, color = Color(0x14000000), offset = DpOffset(0.dp, 4.dp)),
    ) {
        WLIcon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = Modifier.align(Alignment.Center).size(24.dp),
            tint = tint.takeOrElse { if (dark) Color.White else Color.Black },
        )
    }
}
