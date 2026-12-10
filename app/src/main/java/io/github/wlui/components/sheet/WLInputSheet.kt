/*
 * Source: edit_name_sheet.dart _GFb.build0x98b8f8: outer padding24x16 (pp:0x43738), TextField56/radius16;
 *   wl_half_sheet.dart0xa4fefc supplies small WLButton action.
 * _FocusAfterEntrance delays focus; local draft and result delivery are Compose ownership adapters.
 * WLHalfSheet 0xa4faf0..0xa4fb90 uses Flexible(fit: loose) inside Column(mainAxisSize: min),
 *   so the body does not reserve unused height.
 * Recovered sheet inputs in the reference sample are single-line.
 * Multiline is a module extension: keep the 56-high minimum,
 *   let content determine height within the sheet's remaining space, then scroll internally.
 * The translation page's unrelated 160-high viewport must not constrain this sheet.
 */
package io.github.wlui.components.sheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.wlui.components.text.WLText
import io.github.wlui.components.textfield.WLTextField
import io.github.wlui.theme.WLTheme

@Composable
fun WLInputSheet(
    title: String,
    state: TextFieldState,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    confirmText: String = "完成",
    confirmEnabled: Boolean = true,
    error: String? = null,
) {
    val focus = remember { FocusRequester() }
    val singleLine = lineLimits == TextFieldLineLimits.SingleLine
    WLModal(onDismissRequest = onDismissRequest, modifier = modifier, onEntered = { focus.requestFocus() }) { close ->
        WLSheetToolbar(
            title = title,
            onCollapse = { close(onDismissRequest) },
            actionText = confirmText,
            onAction = { close(onConfirm) },
            actionEnabled = confirmEnabled,
        )
        // Keep the toolbar outside the editor's scroll area; IME constraints may shrink the body.
        Column(Modifier.fillMaxWidth().weight(1f, fill = false).padding(horizontal = 24.dp, vertical = 16.dp)) {
            WLTextField(
                state = state,
                modifier = Modifier.weight(1f, fill = false).focusRequester(focus),
                placeholder = placeholder,
                lineLimits = lineLimits,
                keyboardOptions = KeyboardOptions(imeAction = if (singleLine) ImeAction.Done else ImeAction.Default),
                onKeyboardAction = if (singleLine) ({ if (confirmEnabled) close(onConfirm) }) else null,
            )
            if (error != null) {
                WLText(text = error, modifier = Modifier.padding(top = 8.dp), color = WLTheme.colors.destructive, style = WLTheme.typography.sheetOption)
            }
        }
        // _FocusAfterEntrance (wl_half_sheet.dart:127) requests focus only after entrance completes.
    }
}
