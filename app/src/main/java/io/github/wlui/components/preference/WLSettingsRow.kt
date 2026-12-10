/*
 * Source: settings_card.dart0xa48e00/0xa49094/0xa4929c/0xa49464 and settings_page.dart0xa48600: padding16x20,
 *   title17/23.8/#E5000000, value15/20/#73000000, arrow12x24/#4D000000, gap4.8, divider0.5/#1A000000/inset16.
 * Description, enabled gating and width cap are explicit app extensions.
 */
package io.github.wlui.components.preference

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.wlui.components.switch.WLSwitch
import io.github.wlui.components.text.WLIcon
import io.github.wlui.components.text.WLText
import io.github.wlui.icon.WLIcons
import io.github.wlui.icon.basic.ArrowRight
import io.github.wlui.theme.WLTheme

@Composable
fun WLSettingsRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    description: String? = null,
    enabled: Boolean = true,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.4f)
            .clickable(enabled = enabled, role = Role.Button, indication = null, interactionSource = null, onClick = onClick),
    ) {
        val maxValueWidth = maxWidth * 0.45f
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsLabel(title, description, Modifier.weight(1f))
            if (!value.isNullOrEmpty()) {
                Spacer(Modifier.width(12.dp))
                WLText(
                    text = value,
                    modifier = Modifier.widthIn(max = maxValueWidth),
                    color = WLTheme.colors.secondary,
                    style = WLTheme.typography.value,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(4.8.dp))
            }
            WLIcon(
                imageVector = WLIcons.Basic.ArrowRight,
                contentDescription = null,
                modifier = Modifier.size(width = 12.dp, height = 24.dp),
                tint = WLTheme.colors.hint,
            )
        }
    }
}

@Composable
fun WLSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
) {
    // The switch alone owns the toggle action; tapping the label never toggles twice.
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsLabel(title, description, Modifier.weight(1f).alpha(if (enabled) 1f else 0.4f))
        WLSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
fun WLSettingsAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    WLSettingsCard(modifier) {
        Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
                .clickable(enabled = enabled, role = Role.Button, indication = null, interactionSource = null, onClick = onClick)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            WLText(text = text, modifier = Modifier.alpha(if (enabled) 1f else 0.4f))
        }
    }
}

@Composable
fun WLSettingsDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(horizontal = 16.dp).height(0.5.dp).background(WLTheme.colors.divider))
}

@Composable
private fun SettingsLabel(title: String, description: String?, modifier: Modifier) {
    Column(modifier) {
        WLText(text = title)
        if (!description.isNullOrBlank()) {
            WLText(
                text = description,
                modifier = Modifier.padding(top = 4.dp),
                color = WLTheme.colors.secondary,
                style = WLTheme.typography.caption,
            )
        }
    }
}
