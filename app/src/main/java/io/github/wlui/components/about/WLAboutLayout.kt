/*
 * Source: AdaptiveTopGapLayout CFb.performLayout 0x7d5c2c: top gap max200/min(topInset+16),
 *   footer gap16 and safeBottom+16.
 * Measure/scroll ownership is a Compose adapter.
 */
package io.github.wlui.components.about

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.wlui.layout.rememberWLScrollBehavior
import io.github.wlui.layout.wlVerticalOverscroll
import kotlin.math.max
import kotlin.math.min

@Composable
fun WLAboutLayout(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    footer: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val viewportHeight = constraints.maxHeight
        val scrollBehavior = rememberWLScrollBehavior()
        Layout(
            modifier = Modifier.fillMaxWidth().wlVerticalOverscroll(scrollBehavior).verticalScroll(rememberScrollState(), flingBehavior = scrollBehavior, overscrollEffect = null),
            content = {
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) { content() }
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) { footer() }
            },
        ) { children, constraints ->
            val loose = Constraints(maxWidth = constraints.maxWidth)
            val main = children[0].measure(loose)
            val legal = children[1].measure(loose)
            val gap = 16.dp.roundToPx()
            val minimumTop = contentPadding.calculateTopPadding().roundToPx() + gap
            val maximumTop = max(200.dp.roundToPx(), minimumTop)
            val bottom = contentPadding.calculateBottomPadding().roundToPx() + gap
            // CFb.performLayout at 0x7d5c2c shrinks only the available top-gap budget.
            val overflow = maximumTop + main.height + gap + legal.height + bottom - viewportHeight
            val top = maximumTop - min(max(overflow, 0), maximumTop - minimumTop)
            val footerTop = max(top + main.height + gap, viewportHeight - bottom - legal.height)
            layout(constraints.maxWidth, max(viewportHeight, footerTop + legal.height + bottom)) {
                main.placeRelative(0, top)
                legal.placeRelative(0, footerTop)
            }
        }
    }
}
