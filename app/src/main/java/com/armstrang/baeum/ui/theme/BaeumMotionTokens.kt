package com.armstrang.baeum.ui.theme

import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * BAEUM motion tokens — physics first ("settle, don't slide").
 *
 * Spatial = things that move or resize (offset, scale, size, rotation).
 * Effects = things that change appearance in place (alpha, color) — never bounce.
 * Values follow Material 3 Expressive's standard/expressive spring scheme, tuned so
 * functional UI never overshoots more than ~2% and celebrations bounce visibly.
 *
 * Every token takes `reduced`: true → snap (Reduced motion / system animations off).
 * The only duration-based specs are [loop] (infinite/repeating) and [timed] (delays,
 * linear progress, countdowns). MotionTokenGuardTest blocks raw tween()/spring() elsewhere.
 */
object Motion {
    // ---- Spatial (damping, stiffness) ----
    fun <T> spatialFast(reduced: Boolean = false): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = 0.9f, stiffness = 1400f)

    fun <T> spatialDefault(reduced: Boolean = false): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = 0.8f, stiffness = 700f)

    fun <T> spatialSlow(reduced: Boolean = false): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = 0.8f, stiffness = 300f)

    // ---- Effects (no overshoot) ----
    fun <T> effectsFast(reduced: Boolean = false): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = 1f, stiffness = 3800f)

    fun <T> effectsDefault(reduced: Boolean = false): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = 1f, stiffness = 1600f)

    fun <T> effectsSlow(reduced: Boolean = false): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = 1f, stiffness = 500f)

    // ---- Celebration (bouncy; stamps, streaks, perfect scores only) ----
    fun <T> celebrate(reduced: Boolean = false): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = 0.55f, stiffness = 400f)

    // ---- Duration-based, for the cases physics can't express ----
    /** For infiniteRepeatable/repeatable bodies (loops must have a duration). */
    fun <T> loop(durationMillis: Int, easing: Easing = LinearEasing): DurationBasedAnimationSpec<T> =
        tween(durationMillis = durationMillis, easing = easing)

    /** Staggered entrances, linear progress sweeps, countdown-tied visuals. */
    fun <T> timed(
        durationMillis: Int,
        delayMillis: Int = 0,
        easing: Easing = BaeumMotion.SilkEasing,
        reduced: Boolean = false
    ): FiniteAnimationSpec<T> =
        if (reduced) snap() else tween(durationMillis = durationMillis, delayMillis = delayMillis, easing = easing)

    /** Exit is ~30% faster than enter. */
    fun <T> exit(reduced: Boolean = false): FiniteAnimationSpec<T> = effectsFast(reduced)
}
