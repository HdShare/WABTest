/*
 * Source: about_page.dart 0xa36cdc and its header construction: logo44, gap16, name32, version top16, card gap50.
 * Image slot/content belong to the caller.
 */
package io.github.wlui.components.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.unit.dp
import io.github.wlui.components.text.WLText
import io.github.wlui.theme.WLTheme

@Composable
fun WLAboutHeader(
    name: String,
    version: String,
    modifier: Modifier = Modifier,
    logo: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp)) { logo() }
            WLText(text = name, modifier = Modifier.weight(1f, fill = false), style = WLTheme.typography.headline)
        }
        WLText(
            text = version,
            modifier = Modifier.padding(top = 16.dp),
            color = WLTheme.colors.supportingText,
            style = WLTheme.typography.sheetOption,
        )
    }
}
