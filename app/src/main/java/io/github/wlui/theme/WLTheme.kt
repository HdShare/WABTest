/*
 * Compose provider adapter.
 * Defaults follow the system appearance and select the matching semantic palette.
 * Light values retain recovered literals; dark role assignments are documented adaptations.
 * Explicit appearance and palette overrides remain caller-controlled.
 * Blur capability remains controlled and inherited; system fontScale is preserved by app density scopes.
 */
package io.github.wlui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalBlurEnabled = staticCompositionLocalOf { true }
private val LocalDarkTheme = staticCompositionLocalOf { false }
private val LocalColors = staticCompositionLocalOf { WLColorDefaults.Light }
private val LocalTypography = staticCompositionLocalOf { WLTypographyDefaults.Default }

@Composable
fun WLTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colors: WLColors = if (darkTheme) WLColorDefaults.Dark else WLColorDefaults.Light,
    typography: WLTypography = WLTypographyDefaults.Default,
    // Nested themes inherit the surrounding effect preference unless explicitly overridden.
    blurEnabled: Boolean = LocalBlurEnabled.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalBlurEnabled provides blurEnabled,
        LocalDarkTheme provides darkTheme,
        LocalColors provides colors,
        LocalTypography provides typography,
        LocalTextSelectionColors provides TextSelectionColors(colors.brand, colors.brand.copy(alpha = 0.25f)),
        content = content,
    )
}

object WLTheme {
    /** Controls backdrop blur while preserving surface tints, borders and foreground content. */
    val blurEnabled: Boolean
        @Composable get() = LocalBlurEnabled.current
    val isDark: Boolean
        @Composable get() = LocalDarkTheme.current
    val colors: WLColors
        @Composable get() = LocalColors.current
    val typography: WLTypography
        @Composable get() = LocalTypography.current
}
