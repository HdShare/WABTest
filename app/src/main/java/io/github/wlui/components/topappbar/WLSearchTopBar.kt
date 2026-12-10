/*
 * Source: search_service_page.dart search header + WLNavigationInput0xa5322c: back and input share a row,
 *   horizontal16/gap8/below12.
 * This is an app composition, not a recovered standalone Dart class.
 * Opaque white scope prevents body sampling behind controls.
 */
package io.github.wlui.components.topappbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.wlui.components.textfield.WLNavigationInput
import io.github.wlui.layout.LocalWLBackdrop

@Composable
fun WLSearchTopBar(
    state: TextFieldState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索",
    onSearch: (() -> Unit)? = null,
) {
    // The opaque header replaces the scene behind its controls, so exclude the scaffold body.
    CompositionLocalProvider(LocalWLBackdrop provides null) {
        Column(modifier.background(Color.White)) {
            WLTopNavigationBar(
                title = "",
                onBack = onBack,
                appearance = WLTopBarAppearance.Transparent,
                titleContent = { WLNavigationInput(state = state, placeholder = placeholder, onSearch = onSearch) },
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
