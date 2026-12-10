/*
 * Source: root0x90203c/0x902114 ->0xbf7eb0, BouncingScrollPhysics.normal;
 *   corroborated by pinned Flutter3.35.4 scroll_physics, scroll_simulation and spring_simulation.
 * APK-verified normal model uses drag0.135, mass0.5/stiffness100/ratio1.1.
 * 112 numeric fixtures are under .ai_cache/wl-20261209.
 */
package io.github.wlui.layout

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sign
import kotlin.math.sqrt

internal object WLScrollPhysics {
    const val MASS = 0.5
    const val STIFFNESS = 100.0
    const val DAMPING = 15.556349186104047
    val dragLog = ln(0.135)
    const val DISTANCE_TOLERANCE = 1.0
    const val VELOCITY_TOLERANCE = 20.0

    data class Drag(val displacement: Double, val consumed: Double)

    fun drag(displacement: Double, delta: Double, viewport: Double): Drag {
        if (displacement == 0.0 || delta == 0.0 || viewport <= 0.0) return Drag(displacement + delta, delta)
        val outside = abs(displacement)
        val easing = displacement * delta < 0.0
        val fraction = (if (easing) outside - abs(delta) else outside) / viewport
        val friction = 0.52 * (1.0 - fraction) * (1.0 - fraction)
        val toBoundary = outside / friction
        // Hand the unresisted remainder to the child when a reverse drag re-enters its range.
        if (easing && abs(delta) >= toBoundary) return Drag(0.0, sign(delta) * toBoundary)
        val applied = if (abs(delta) < toBoundary) abs(delta) * friction else outside + abs(delta) - toBoundary
        return Drag(displacement + sign(delta) * applied, delta)
    }

    fun frictionPosition(velocity: Double, seconds: Double): Double =
        velocity * (exp(dragLog * seconds) - 1.0) / dragLog

    fun frictionVelocity(velocity: Double, seconds: Double): Double = velocity * exp(dragLog * seconds)

    fun frictionTimeAt(velocity: Double, position: Double): Double = ln(1.0 + position * dragLog / velocity) / dragLog

    /** The original spring is overdamped (ratio 1.1), so it has two real roots. */
    class Spring(position: Double, velocity: Double) {
        private val root = sqrt(DAMPING * DAMPING - 4.0 * MASS * STIFFNESS)
        private val r1 = (-DAMPING - root) / (2.0 * MASS)
        private val r2 = (-DAMPING + root) / (2.0 * MASS)
        private val c2 = (velocity - r1 * position) / (r2 - r1)
        private val c1 = position - c2

        fun position(seconds: Double): Double = c1 * exp(r1 * seconds) + c2 * exp(r2 * seconds)
        fun velocity(seconds: Double): Double = c1 * r1 * exp(r1 * seconds) + c2 * r2 * exp(r2 * seconds)
        fun isDone(seconds: Double): Boolean =
            abs(position(seconds)) < DISTANCE_TOLERANCE && abs(velocity(seconds)) < VELOCITY_TOLERANCE
    }
}
