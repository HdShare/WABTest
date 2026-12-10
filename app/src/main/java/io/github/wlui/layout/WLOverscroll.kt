/*
 * Source: root ScrollConfiguration0x90203c ->0xbf7eb0 -> BouncingScrollPhysics.normal.
 * Numeric model lives in WLScrollPhysics; nested-scroll accounting and touch velocity are Compose adapters.
 * See docs/wlui/reference.md for ABI/functions and numeric fixtures.
 */
package io.github.wlui.layout

import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.abs
import kotlin.math.min

/** Share one instance between a scrollable's modifier and flingBehavior. */
@Composable
fun rememberWLScrollBehavior(): WLScrollBehavior {
    val density = LocalDensity.current.density
    return remember(density) { WLScrollBehavior(density) }
}

class WLScrollBehavior internal constructor(private val density: Float) : NestedScrollConnection, FlingBehavior {
    internal var displacement by mutableFloatStateOf(0f)
        private set
    internal var viewportHeight = 0f

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || displacement == 0f || available.y == 0f) return Offset.Zero
        val drag = WLScrollPhysics.drag(displacement.toDouble(), available.y.toDouble(), viewportHeight.toDouble())
        displacement = drag.displacement.toFloat()
        return Offset(0f, drag.consumed.toFloat())
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y == 0f) return Offset.Zero
        // Flutter passes the first edge-crossing delta through before applying out-of-range friction.
        val drag = WLScrollPhysics.drag(displacement.toDouble(), available.y.toDouble(), viewportHeight.toDouble())
        displacement = drag.displacement.toFloat()
        return Offset(0f, drag.consumed.toFloat())
    }

    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        val velocity = initialVelocity.toDouble().coerceIn(-8000.0 * density, 8000.0 * density)
        var spring = if (displacement != 0f) WLScrollPhysics.Spring(-displacement.toDouble(), velocity) else null
        if (spring == null && abs(velocity) < 100.0 * density) return 0f
        var springTime = 0.0
        var previous = if (spring != null) -displacement.toDouble() else 0.0
        val start = withFrameNanos { it }
        while (true) {
            val seconds = withFrameNanos { (it - start) / 1_000_000_000.0 }
            val activeSpring = spring
            if (activeSpring != null) {
                val time = seconds - springTime
                val done = activeSpring.isDone(time)
                val position = if (done) 0.0 else activeSpring.position(time)
                scrollBallistic(position - previous)
                previous = position
                if (done) {
                    // Flutter settles at the exact boundary; Float deltas can otherwise leave a residual.
                    displacement = 0f
                    break
                }
            } else {
                val position = WLScrollPhysics.frictionPosition(velocity, seconds)
                val delta = position - previous
                val consumed = scrollBy(delta.toFloat()).toDouble()
                if (abs(delta - consumed) > 0.001) {
                    val boundary = previous + consumed
                    springTime = WLScrollPhysics.frictionTimeAt(velocity, boundary).coerceIn(0.0, seconds)
                    // The APK applies min(v, 5000) in scroll coordinates at the friction/spring boundary.
                    val transfer = min(WLScrollPhysics.frictionVelocity(velocity, springTime), 5000.0 * density)
                    val next = WLScrollPhysics.Spring(0.0, transfer)
                    spring = next
                    previous = next.position(seconds - springTime)
                    scrollBallistic(previous)
                } else {
                    previous = position
                    if (abs(WLScrollPhysics.frictionVelocity(velocity, seconds)) < WLScrollPhysics.VELOCITY_TOLERANCE) break
                }
            }
        }
        return 0f
    }

    private fun ScrollScope.scrollBallistic(delta: Double) {
        var remaining = delta
        if (displacement != 0f) {
            val outside = displacement.toDouble()
            if (remaining * outside > 0.0 && abs(remaining) >= abs(outside)) {
                remaining -= outside
                displacement = 0f
            } else {
                displacement = (outside - remaining).toFloat()
                return
            }
        }
        if (remaining != 0.0) {
            val consumed = scrollBy(remaining.toFloat()).toDouble()
            displacement -= (remaining - consumed).toFloat()
        }
    }
}

/** The matching flingBehavior is required so release velocity enters the original spring model. */
fun Modifier.wlVerticalOverscroll(behavior: WLScrollBehavior): Modifier =
    onSizeChanged { behavior.viewportHeight = it.height.toFloat() }
        .nestedScroll(behavior)
        .graphicsLayer { translationY = behavior.displacement }
