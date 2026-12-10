/*
 * Source: settings_page.dart0xa48600 and settings_card.dart0xa48e00..0xa49464 supply background#F5F7F8,
 *   white surface and black text fractions; WLButton0x9c1dbc supplies brand#07C160;
 *   about_page.dart0xa36cdc supplies#EFFFF7.
 * No invented dark settings palette; verified navigation-specific dark branches stay in their components.
 */
package io.github.wlui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class WLColors(
    val background: Color,
    val surface: Color,
    val text: Color,
    val secondary: Color,
    val hint: Color,
    val divider: Color,
    val brand: Color,
    val onBrand: Color,
    val switchOff: Color,
    val field: Color,
    val destructive: Color,
    val glass: Color,
    val glassBorder: Color,
    val selection: Color,
    val aboutGradientStart: Color,
    val topBarBlurTint: Color,
)

object WLColorDefaults {
    // Light settings colors are extracted from the reference sample.
    val Light = WLColors(
        background = Color(0xFFF5F7F8),
        surface = Color.White,
        text = Color(0xE5000000),
        secondary = Color(0x73000000),
        hint = Color(0x4D000000),
        divider = Color(0x1A000000),
        brand = Color(0xFF07C160),
        onBrand = Color.White,
        switchOff = Color(0xFFE9E9EA),
        field = Color(0xFFF5F7F8),
        destructive = Color(0xFFFA5151),
        glass = Color(0xD9FFFFFF),
        glassBorder = Color.White,
        selection = Color(0x0D000000),
        aboutGradientStart = Color(0xFFEFFFF7),
        topBarBlurTint = Color(0xB3FFFFFF),
    )

}
