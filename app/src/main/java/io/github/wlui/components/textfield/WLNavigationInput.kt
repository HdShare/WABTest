/*
 * Source: wl_navigation_input.dart0xa5322c: height48/radius24/padding16/blur10;
 *   white80%, border1, shadow20/255 blur20 offset(0,4); text15/22, hint17/23.8/#8C000000; icons20/gap8, clear#33000000.
 * BasicTextField and IME action wiring are Compose adapters.
 */
package io.github.wlui.components.textfield

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.wlui.components.text.WLIcon
import io.github.wlui.components.text.WLText
import io.github.wlui.icon.WLIcons
import io.github.wlui.icon.basic.Search
import io.github.wlui.icon.basic.SearchCleanup
import io.github.wlui.layout.WLGlass
import io.github.wlui.theme.WLTheme

@Composable
fun WLNavigationInput(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索",
    clearContentDescription: String = "清空",
    onSearch: (() -> Unit)? = null,
) {
    val colors = WLTheme.colors
    val dark = WLTheme.isDark
    // Retain recovered light glass; the dark field is an opaque, resource-backed adaptation.
    WLGlass(
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.fillMaxWidth().height(48.dp),
        color = colors.glassField,
        borderColor = colors.glassBorder,
        borderWidth = if (dark) 0.dp else 1.dp,
        shadow = Shadow(radius = 20.dp, color = Color(0x14000000), offset = DpOffset(0.dp, 4.dp)),
    ) {
        BasicTextField(
            state = state,
            modifier = Modifier.fillMaxWidth().align(Alignment.Center).padding(horizontal = 16.dp),
            textStyle = WLTheme.typography.body.copy(color = colors.text, fontSize = 15.sp, lineHeight = 22.sp),
            cursorBrush = SolidColor(colors.brand),
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = onSearch?.let { action -> { action() } },
            decorator = { inner ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WLIcon(
                        imageVector = WLIcons.Basic.Search,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = colors.description,
                    )
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (state.text.isEmpty()) {
                            WLText(
                                text = placeholder,
                                color = colors.description,
                                style = WLTheme.typography.body,
                                maxLines = 1,
                            )
                        }
                        inner()
                    }
                    if (state.text.isNotEmpty()) {
                        WLIcon(
                            imageVector = WLIcons.Basic.SearchCleanup,
                            contentDescription = clearContentDescription,
                            modifier = Modifier.size(20.dp).clickable(
                                role = Role.Button,
                                indication = null,
                                interactionSource = null,
                                onClick = state::clearText,
                            ),
                            tint = colors.secondaryIcon,
                        )
                    }
                }
            },
        )
    }
}
