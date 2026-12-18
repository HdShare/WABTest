/*
 * Source: settings_page.dart0xa48600 and settings_card.dart0xa48e00..0xa49464 supply background#F5F7F8,
 *   white surface and black text fractions; WLButton0x9c1dbc supplies brand#07C160;
 *   about_page.dart0xa36cdc supplies#EFFFF7.
 * Dark primitives are verified resource-table values; their role mapping is an application adaptation.
 * Resource IDs, official semantic variables and contrast results are recorded in docs/ui/dark-theme.md.
 * Navigation glass retains the independently recovered #99222222 dark tint.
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
    val supportingText: Color,
    val strongText: Color,
    val strongIcon: Color,
    val secondaryIcon: Color,
    val divider: Color,
    val subtleDivider: Color,
    val brand: Color,
    val onBrand: Color,
    val brandPressed: Color,
    val neutralFill: Color,
    val neutralPressed: Color,
    val description: Color,
    val link: Color,
    val switchOff: Color,
    val field: Color,
    val glassField: Color,
    val destructive: Color,
    val glass: Color,
    val glassControl: Color,
    val onGlassControl: Color,
    val floatingShadow: Color,
    val glassBorder: Color,
    val selection: Color,
    val aboutGradientStart: Color,
    val aboutGradientEnd: Color,
    val topBarBlurTint: Color,
    val topBarFadeTint: Color,
)

object WLColorDefaults {
    // Light settings colors are extracted from the reference sample.
    val Light = WLColors(
        background = Color(0xFFF5F7F8),
        surface = Color(0xFFFFFFFF),
        text = Color(0xE5000000),
        secondary = Color(0x73000000),
        hint = Color(0x4D000000),
        supportingText = Color(0x4D000000),
        strongText = Color(0xE6000000),
        strongIcon = Color(0xFF000000),
        secondaryIcon = Color(0x33000000),
        divider = Color(0x1A000000),
        subtleDivider = Color(0x0D000000),
        brand = Color(0xFF07C160),
        onBrand = Color(0xFFFFFFFF),
        brandPressed = Color(0xFF06AE56),
        neutralFill = Color(0x0D000000),
        neutralPressed = Color(0x1A000000),
        description = Color(0x8C000000),
        link = Color(0xFF576B95),
        switchOff = Color(0xFFE9E9EA),
        field = Color(0xFFF5F7F8),
        glassField = Color(0xCCFFFFFF),
        destructive = Color(0xFFFA5151),
        glass = Color(0xD9FFFFFF),
        glassControl = Color(0x99FFFFFF),
        onGlassControl = Color(0xFF000000),
        floatingShadow = Color(0x14000000),
        glassBorder = Color(0xFFFFFFFF),
        selection = Color(0x0D000000),
        aboutGradientStart = Color(0xFFEFFFF7),
        aboutGradientEnd = Color(0x00FFFFFF),
        topBarBlurTint = Color(0xB3FFFFFF),
        topBarFadeTint = Color(0xFFF5F7F8),
    )

    // Verified night resources, with application-owned semantic assignments.
    val Dark = WLColors(
        background = Color(0xFF111111),
        surface = Color(0xFF191919),
        text = Color(0xCCFFFFFF),
        secondary = Color(0x80FFFFFF),
        hint = Color(0x4DFFFFFF),
        supportingText = Color(0x80FFFFFF),
        strongText = Color(0xCCFFFFFF),
        strongIcon = Color(0xCCFFFFFF),
        secondaryIcon = Color(0x80FFFFFF),
        divider = Color(0x0DFFFFFF),
        subtleDivider = Color(0x0DFFFFFF),
        brand = Color(0xFF07C160),
        // Fixed BW_0 keeps the filled action label readable; this is an adaptation.
        onBrand = Color(0xFF000000),
        brandPressed = Color(0xFF20C770),
        neutralFill = Color(0x1AFFFFFF),
        neutralPressed = Color(0x33FFFFFF),
        description = Color(0x80FFFFFF),
        link = Color(0xFF7D90A9),
        switchOff = Color(0xFF404040),
        field = Color(0xFF1E1E1E),
        glassField = Color(0xFF1E1E1E),
        destructive = Color(0xFFFA5151),
        glass = Color(0x99222222),
        glassControl = Color(0x99222222),
        onGlassControl = Color(0xFFFFFFFF),
        floatingShadow = Color(0x08000000),
        glassBorder = Color(0x00000000),
        selection = Color(0x1AFFFFFF),
        // No unverified dark mint gradient: fade the verified page background.
        aboutGradientStart = Color(0xFF111111),
        aboutGradientEnd = Color(0x00111111),
        topBarBlurTint = Color(0x99222222),
        topBarFadeTint = Color(0x33000000),
    )
}
