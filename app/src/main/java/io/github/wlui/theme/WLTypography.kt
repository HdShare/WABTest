/*
 * Source: settings_page.dart0xa48600/settings_card.dart0xa48e00..0xa49464: body17/23.8/400, value15/20;
 *   WLHalfSheet0xa4fcbc: title17/23.8/500, option15/21; about_page.dart0xa36cdc: name32.
 * Caption13/18.2 is an app extension.
 * SansSerif and includeFontPadding=false are Android text adapters.
 */
package io.github.wlui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

@Immutable
data class WLTypography(
    val body: TextStyle,
    val value: TextStyle,
    val title: TextStyle,
    val sheetOption: TextStyle,
    val caption: TextStyle,
    val headline: TextStyle,
)

object WLTypographyDefaults {
    private val Base = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
    val Default = WLTypography(
        body = Base.copy(fontSize = 17.sp, lineHeight = 23.8.sp),
        value = Base.copy(fontSize = 15.sp, lineHeight = 20.sp),
        title = Base.copy(fontSize = 17.sp, lineHeight = 23.8.sp, fontWeight = FontWeight.Medium),
        sheetOption = Base.copy(fontSize = 15.sp, lineHeight = 21.sp),
        caption = Base.copy(fontSize = 13.sp, lineHeight = 18.2.sp),
        headline = Base.copy(fontSize = 32.sp, lineHeight = 44.8.sp, fontWeight = FontWeight.Medium),
    )
}
