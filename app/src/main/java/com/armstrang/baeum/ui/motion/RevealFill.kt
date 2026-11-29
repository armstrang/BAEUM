package com.armstrang.baeum.ui.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.Motion
import kotlin.math.hypot
import kotlin.math.max

/** Remembers where the finger went down (without consuming the event). */
fun Modifier.trackTapOrigin(origin: MutableState<Offset?>): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            event.changes.firstOrNull { it.pressed }?.let { origin.value = it.position }
        }
    }
}

/**
 * Answer feedback: [color] spreads as a circle from the tap point (or center) to fill
 * the surface, and a correct answer gets a small celebratory pop.
 */
fun Modifier.revealFeedback(
    active: Boolean,
    color: Color,
    origin: Offset?,
    celebrate: Boolean = false
): Modifier = composed {
    val reduced = LocalBaeumColors.current.reducedMotion
    val progress by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = Motion.spatialSlow(reduced),
        label = "reveal_feedback"
    )
    val pop by animateFloatAsState(
        targetValue = if (active && celebrate) 1f else 0f,
        animationSpec = Motion.celebrate(reduced),
        label = "reveal_pop"
    )
    this
        .graphicsLayer {
            // 1 → 1.03 → 1: the spring overshoots toward 1 and settles; scale peaks mid-way.
            val s = 1f + 0.03f * (pop * (1f - pop) * 4f).coerceIn(0f, 1f)
            scaleX = s
            scaleY = s
        }
        .drawBehind {
            if (progress <= 0f) return@drawBehind
            val c = origin ?: Offset(size.width / 2f, size.height / 2f)
            val far = max(
                max(hypot(c.x, c.y), hypot(size.width - c.x, c.y)),
                max(hypot(c.x, size.height - c.y), hypot(size.width - c.x, size.height - c.y))
            )
            drawCircle(color = color, radius = far * progress, center = c)
        }
}
