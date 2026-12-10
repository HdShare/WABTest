package io.github.hdshare.wabtest.ui.screen.settings

import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import io.github.wlui.components.dialog.WLDialog
import io.github.wlui.components.sheet.WLInputSheet
import io.github.wlui.components.sheet.WLSelectionSheet
import io.github.wlui.theme.WLTheme

@Composable
internal fun WLSettingsInputSheet(
    title: String,
    initialValue: String,
    enabled: Boolean,
    onSubmit: (String) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val draft = rememberTextFieldState(initialText = initialValue)
    WLTheme {
        WLInputSheet(
            title = title,
            state = draft,
            placeholder = "值",
            lineLimits = TextFieldLineLimits.MultiLine(),
            confirmEnabled = enabled,
            onConfirm = { onSubmit(draft.text.toString()) },
            onDismissRequest = onDismissRequest,
        )
    }
}

@Composable
internal fun SettingsSelectionSheet(
    visible: Boolean,
    title: String,
    options: List<String>,
    selectedIndex: Int?,
    enabled: Boolean,
    onSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    WLTheme {
        WLSelectionSheet(
            title = title,
            options = options,
            selectedIndex = selectedIndex,
            enabled = enabled,
            onSelected = onSelected,
            onDismissRequest = onDismiss,
        )
    }
}

@Composable
internal fun SettingsFeedbackDialog(
    visible: Boolean,
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    cancelText: String? = null,
    confirmEnabled: Boolean = true,
    sessionKey: Any? = null,
) {
    if (!visible) return
    key(sessionKey) {
        WLTheme {
            WLDialog(
                title = title,
                message = message,
                confirmText = confirmText,
                onConfirm = onConfirm,
                onDismissRequest = onDismiss,
                cancelText = cancelText,
                confirmEnabled = confirmEnabled,
            )
        }
    }
}
