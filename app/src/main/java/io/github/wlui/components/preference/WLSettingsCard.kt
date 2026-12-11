/*
 * Source: settings_card.dart builds0xa48e00/0xa49094/0xa4929c/0xa49464;
 *   settings_page.dart0xa48600: white surface/radius16.
 * Per-row lazy card segments are an app adapter, not a second original widget.
 */
package io.github.wlui.components.preference

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import io.github.wlui.theme.WLTheme

@Composable
fun WLSettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(WLTheme.colors.surface),
        content = content,
    )
}

/** A card segment lets a long settings group retain per-row lazy composition. */
@Composable
fun WLSettingsItem(
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(
        topStart = if (first) 16.dp else 0.dp,
        topEnd = if (first) 16.dp else 0.dp,
        bottomStart = if (last) 16.dp else 0.dp,
        bottomEnd = if (last) 16.dp else 0.dp,
    )
    Column(modifier.fillMaxWidth().clip(shape).background(WLTheme.colors.surface)) {
        content()
        if (!last) WLSettingsDivider()
    }
}
