/* State-based input primitive, separate from Material and Weui text fields. */
package io.github.wlui.components.textfield

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import io.github.wlui.components.text.WLText
import io.github.wlui.theme.WLTheme

/**
 * Source: edit_name_sheet.dart, _GFb.build 0x98b8f8: height56 at 0x98bd6c, radius16 at 0x98b9b8, #F5F7F8 at pp:0x2bb0.
 * Container padding16 (pp:0x3a760) is passed at 0x98bd80..0x98bdac into 0x8e2200;
 *   InputDecoration contentPadding is zero.
 * The separate TextField pp:0x6f70/all20 value is scrollPadding, not visible content padding.
 * This BasicTextField adapter keeps the 16 inset and 17/23.8 line.
 * Multiline is an application extension:
 *   retain the 56-high minimum and grow with content up to the incoming constraints.
 * BasicTextField scrolls internally when its content exceeds the available height.
 */
@Composable
fun WLTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: (() -> Unit)? = null,
) {
    val colors = WLTheme.colors
    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth().then(if (lineLimits == TextFieldLineLimits.SingleLine) Modifier.height(56.dp) else Modifier.heightIn(min = 56.dp)).background(colors.field, RoundedCornerShape(16.dp)),
        enabled = enabled,
        textStyle = WLTheme.typography.body.copy(color = colors.text),
        cursorBrush = SolidColor(colors.brand),
        lineLimits = lineLimits,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction?.let { action -> { action() } },
        decorator = { inner ->
            Box(
                modifier = (if (lineLimits == TextFieldLineLimits.SingleLine) Modifier.fillMaxSize() else Modifier.fillMaxWidth()).padding(16.dp),
                contentAlignment = if (lineLimits == TextFieldLineLimits.SingleLine) Alignment.CenterStart else Alignment.TopStart,
            ) {
                if (state.text.isEmpty() && placeholder.isNotEmpty()) {
                    WLText(text = placeholder, color = colors.hint)
                }
                inner()
            }
        },
    )
}
