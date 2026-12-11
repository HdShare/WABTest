/*
 * Source: wl_top_navigation_bar.dart vNb cid5023 build0xa50578, mode dispatch0xa50658;
 *   wl_nav_bar.dart uNb cid5024 inherits it.
 * Content height56, horizontal16, title17/23.8/500.
 * Insets/RowScope are Compose adapters.
 */
package io.github.wlui.components.topappbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.wlui.components.text.WLText
import io.github.wlui.icon.WLIcons
import io.github.wlui.icon.basic.ArrowLeft
import io.github.wlui.theme.WLTheme

/** Corresponds to WLTopNavigationBar's fading, uniform, and transparent backgrounds. */
enum class WLTopBarAppearance { Default, Blur, Transparent }

@Composable
fun WLTopNavigationBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "返回",
    appearance: WLTopBarAppearance = WLTopBarAppearance.Default,
    titleContent: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Box(modifier.fillMaxWidth()) {
        if (appearance != WLTopBarAppearance.Transparent) {
            WLTopBarBackdrop(appearance, Modifier.matchParentSize())
        }
        Box(
            Modifier.fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .height(56.dp).padding(horizontal = 16.dp),
        ) {
            if (titleContent != null) {
                Row(modifier = Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
                    if (onBack != null) {
                        WLNavigationButton(
                            imageVector = WLIcons.Basic.ArrowLeft,
                            tint = if (WLTheme.isDark) Color.White.copy(alpha = 0.8f) else Color(0xE5000000),
                            contentDescription = backContentDescription,
                            onClick = onBack,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Box(Modifier.weight(1f)) { titleContent() }
                }
            } else {
                WLText(
                    text = title,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 56.dp),
                    style = WLTheme.typography.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (onBack != null) {
                    WLNavigationButton(
                        imageVector = WLIcons.Basic.ArrowLeft,
                        tint = if (WLTheme.isDark) Color.White.copy(alpha = 0.8f) else Color(0xE5000000),
                        contentDescription = backContentDescription,
                        onClick = onBack,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                }
            }
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}
