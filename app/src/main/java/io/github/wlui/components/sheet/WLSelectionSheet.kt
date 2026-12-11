/*
 * Source: application-language picker -> WLHalfSheet0xa4fa60: height cap75%, header64;
 *   list padding16/24/16, text15/21, selection glyph20.
 * Controlled index/callback and positional keys allow repeated labels without duplicate lazy keys;
 *   they are Compose adapters.
 */
package io.github.wlui.components.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.wlui.components.text.WLIcon
import io.github.wlui.components.text.WLText
import io.github.wlui.icon.WLIcons
import io.github.wlui.icon.basic.CheckMark
import io.github.wlui.layout.rememberWLScrollBehavior
import io.github.wlui.layout.wlVerticalOverscroll
import io.github.wlui.theme.WLTheme

@Composable
fun WLSelectionSheet(
    title: String,
    options: List<String>,
    selectedIndex: Int?,
    onSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scrollBehavior = rememberWLScrollBehavior()
    var pending by remember(title, options) { mutableStateOf<Int?>(null) }
    WLModal(onDismissRequest = onDismissRequest, modifier = modifier, maxHeightFraction = 0.75f) { close ->
        WLSheetToolbar(title = title, onCollapse = { close(onDismissRequest) })
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).wlVerticalOverscroll(scrollBehavior).selectableGroup(),
            flingBehavior = scrollBehavior,
            overscrollEffect = null,
            contentPadding = PaddingValues(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 16.dp),
        ) {
            itemsIndexed(options, key = { index, _ -> index }, contentType = { _, _ -> "language-option" }) { index, option ->
                val selected = index == (pending ?: selectedIndex)
                Column(
                    Modifier.fillMaxWidth()
                        .selectable(selected, enabled = enabled && pending == null, role = Role.RadioButton, indication = null, interactionSource = null) {
                            pending = index
                            close { onSelected(index) }
                        },
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = if (index == 0) 0.dp else 16.dp, bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WLText(text = option, modifier = Modifier.weight(1f), style = WLTheme.typography.sheetOption)
                        if (selected) {
                            WLIcon(
                                imageVector = WLIcons.Basic.CheckMark,
                                contentDescription = null,
                                modifier = Modifier.padding(start = 16.dp).size(20.dp),
                                tint = WLTheme.colors.brand,
                            )
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(WLTheme.colors.text.copy(alpha = 0.05f)))
                }
            }
        }
    }
}
