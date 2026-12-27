package io.github.hdshare.wabtest.ui.screen.settings

import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import io.github.hdshare.wabtest.core.test.ConfigItem
import io.github.hdshare.wabtest.core.test.ConfigUiType
import io.github.wlui.components.sheet.WLInputSheet
import io.github.wlui.components.sheet.WLSelectionSheet

@Composable
internal fun SettingsConfigSheet(
    config: ConfigItem,
    value: String?,
    enabled: Boolean,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    key(config.id) {
        when (config.ui.type) {
            ConfigUiType.INPUT -> {
                val initial = value.orEmpty()
                val draft = rememberTextFieldState(initialText = initial)
                WLInputSheet(
                    title = config.name.ifBlank { config.key },
                    state = draft,
                    placeholder = "值",
                    lineLimits = TextFieldLineLimits.MultiLine(),
                    confirmEnabled = enabled,
                    onConfirm = {
                        val text = draft.text.toString()
                        if (text == initial) onDismiss() else onSubmit(text)
                    },
                    onDismissRequest = onDismiss,
                )
            }
            ConfigUiType.SINGLE_CHOICE -> {
                val options = config.ui.options
                WLSelectionSheet(
                    title = config.name.ifBlank { config.key },
                    options = options.map { it.alias },
                    selectedIndex = options.indexOfFirst { it.value == value }.takeIf { it >= 0 },
                    enabled = enabled,
                    onSelected = { index ->
                        val next = options.getOrNull(index)?.value
                        if (next == null || next == value) onDismiss() else onSubmit(next)
                    },
                    onDismissRequest = onDismiss,
                )
            }
            ConfigUiType.SWITCH -> Unit
        }
    }
}
