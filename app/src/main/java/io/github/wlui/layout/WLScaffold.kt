/*
 * Compose assembly adapter, not a recovered Dart Scaffold class.
 * Original WLTopNavigationBar overlays scrolling body;
 *   this layout records only body and excludes navigation/feedback overlays to prevent self-sampling.
 * Top-bar insets are consumed once.
 */
package io.github.wlui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Constraints
import io.github.wlui.theme.WLTheme

@Composable
fun WLScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    overlay: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val background = WLTheme.colors.background
    val layer = rememberGraphicsLayer()
    val backdrop = remember(layer) { WLBackdrop(layer) }
    CompositionLocalProvider(LocalWLBackdrop provides backdrop) {
        SubcomposeLayout(modifier.fillMaxSize().background(WLTheme.colors.background)) { constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val top = subcompose("top") {
                // Top bars own their insets so glass also covers the status-bar region.
                Box { topBar() }
            }.map { it.measure(loose) }
            val bottom = subcompose("bottom") {
                Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))) {
                    bottomBar()
                }
            }.map { it.measure(loose) }
            val topHeight = top.maxOfOrNull { it.height } ?: 0
            val bottomHeight = bottom.maxOfOrNull { it.height } ?: 0
            val padding = PaddingValues(top = topHeight.toDp(), bottom = bottomHeight.toDp())
            val body = subcompose("body") {
                Box(
                    Modifier.fillMaxSize().onGloballyPositioned { backdrop.coordinates = it }
                        .drawWithContent {
                            layer.record {
                                drawRect(background)
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(layer)
                        },
                ) { content(padding) }
            }.map { it.measure(Constraints.fixed(constraints.maxWidth, constraints.maxHeight)) }
            // Feedback overlays are deliberately excluded from the recorded backdrop.
            val overlays = subcompose("overlay") { overlay() }.map { it.measure(loose) }
            layout(constraints.maxWidth, constraints.maxHeight) {
                // The recorded body excludes the bars, avoiding recursive backdrop sampling.
                body.forEach { it.place(0, 0) }
                top.forEach { it.place(0, 0) }
                bottom.forEach { it.place(0, constraints.maxHeight - bottomHeight) }
                overlays.forEach { it.place(0, 0) }
            }
        }
    }
}
