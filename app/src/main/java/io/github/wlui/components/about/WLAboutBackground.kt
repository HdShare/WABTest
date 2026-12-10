/*
 * Source: about_page.dart _YEb.build 0xa36cdc: viewport height=width*0.95; #EFFFF7 to transparent white;
 *   gradient stops0.1555/0.8815.
 * The 0.95 factor is a source aspect ratio, not app density scaling.
 * Android gradient rasterization is an adapter.
 */
package io.github.wlui.components.about

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import io.github.wlui.theme.WLTheme

@Composable
fun WLAboutBackground(modifier: Modifier = Modifier) {
    val start = WLTheme.colors.aboutGradientStart
    Canvas(modifier.fillMaxSize()) {
        // AspectRatio(1.0526315789), begin Alignment(0, -0.689), end Alignment(0, 0.763).
        val height = size.width * 0.95f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(start, Color.White.copy(alpha = 0f)),
                startY = height * 0.1555f,
                endY = height * 0.8815f,
            ),
            size = Size(size.width, height),
        )
    }
}
