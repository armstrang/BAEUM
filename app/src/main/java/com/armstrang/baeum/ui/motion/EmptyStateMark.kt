package com.armstrang.baeum.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.armstrang.baeum.ui.components.DojangSeal
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.Motion
import kotlinx.coroutines.launch

/** Friendly mark for empty states: a Hanji icon seal that floats up once (6dp) and settles. */
@Composable
fun EmptyStateMark(icon: ImageVector, accent: Color, modifier: Modifier = Modifier) {
    val reduced = LocalBaeumColors.current.reducedMotion
    val rise = remember { Animatable(if (reduced) 0f else 6f) }
    val alpha = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reduced) return@LaunchedEffect
        launch { alpha.animateTo(1f, Motion.effectsDefault()) }
        rise.animateTo(0f, Motion.spatialSlow())
    }
    DojangSeal(
        icon = icon,
        accent = accent,
        size = 52.dp,
        iconSize = 26.dp,
        modifier = modifier.graphicsLayer {
            translationY = rise.value.dp.toPx()
            this.alpha = alpha.value
        }
    )
}
