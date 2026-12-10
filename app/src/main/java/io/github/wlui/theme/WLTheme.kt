/*
 * Compose provider adapter.
 * Defaults expose verified literal settings colors from the reference sample;
 *   darkTheme selects only independently verified navigation branches.
 * Custom palettes are caller extensions.
 * Blur capability remains controlled and inherited; system fontScale is preserved by app density scopes.
 */
package io.github.wlui.theme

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
    // Only the light settings palette is verified; dark navigation is an explicit opt-in.
    darkTheme: Boolean = false,
    // Settings literals have no verified dark counterpart; do not invent a second palette.
    colors: WLColors = WLColorDefaults.Light,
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
