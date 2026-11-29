package com.armstrang.baeum.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.Motion
import kotlinx.coroutines.launch

/**
 * The ★★★ "dojang" moment: a gold seal (M3 Expressive 9-sided cookie shape) drops onto
 * the page from 1.4×, lands with a bouncy spring and a confirm haptic, and an ink ring
 * bleeds outward once. Static (no motion, no haptic) when reduced motion is on.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DojangStamp(
    icon: ImageVector,
    color: Color,
    key: Any,
    size: Dp = 64.dp,
    stamped: Boolean = true,
) {
    val reduced = LocalBaeumColors.current.reducedMotion
    val haptics = LocalHapticFeedback.current
    val drop = remember(key) { Animatable(if (reduced || !stamped) 1f else 1.4f) }
    val alpha = remember(key) { Animatable(if (reduced || !stamped) 1f else 0f) }
    val ink = remember(key) { Animatable(if (reduced) 1f else 0f) }
    val shape = MaterialShapes.Cookie9Sided.toShape()

    LaunchedEffect(key, stamped) {
        if (reduced || !stamped) return@LaunchedEffect
        kotlinx.coroutines.delay(180)
        launch { alpha.animateTo(1f, Motion.effectsFast()) }
        drop.animateTo(1f, Motion.celebrate())
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        ink.animateTo(1f, Motion.effectsSlow())
    }

    Box(
        modifier = Modifier
            .size(size)
            .drawBehind {
                val p = ink.value
                if (p in 0.01f..0.99f) {
                    drawCircle(
                        color = color.copy(alpha = 0.35f * (1f - p)),
                        radius = this.size.minDimension / 2f * (1f + 0.45f * p),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
            .graphicsLayer {
                scaleX = drop.value
                scaleY = drop.value
                this.alpha = alpha.value
                rotationZ = (drop.value - 1f) * -40f
            }
            .clip(shape)
            .background(Brush.linearGradient(listOf(color.copy(alpha = 0.32f), color.copy(alpha = 0.12f))))
            .border(1.5.dp, color.copy(alpha = 0.7f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(size * 0.5f))
    }
}
