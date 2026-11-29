package com.armstrang.baeum.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/** Superellipse (n = 4) "squircle": the soft seal outline used for BAEUM icon containers. */
object SquircleShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        val a = size.width / 2f
        val b = size.height / 2f
        val steps = 72
        for (i in 0..steps) {
            val t = (i.toDouble() / steps) * 2 * Math.PI
            val c = cos(t)
            val s = sin(t)
            val x = (abs(c).pow(0.5) * sign(c) * a + a).toFloat()
            val y = (abs(s).pow(0.5) * sign(s) * b + b).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * "Dojang seal" icon container: squircle, accent-tinted inner gradient, a specular rim
 * that catches light top-left, and a soft accent glow in dark mode.
 */
@Composable
fun DojangSeal(
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconSize: Dp = 24.dp,
    contentDescription: String? = null,
) {
    val extended = LocalBaeumColors.current
    val isDark = extended.isDark
    val fill = remember(accent, isDark) {
        Brush.linearGradient(
            listOf(accent.copy(alpha = if (isDark) 0.26f else 0.18f), accent.copy(alpha = if (isDark) 0.08f else 0.05f)),
            start = Offset.Zero, end = Offset.Infinite
        )
    }
    val rim = remember(accent, isDark) {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = if (isDark) 0.30f else 0.85f), accent.copy(alpha = 0.40f), accent.copy(alpha = 0.18f)),
            start = Offset.Zero, end = Offset.Infinite
        )
    }
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (isDark) Modifier.shadow(10.dp, SquircleShape, ambientColor = accent.copy(alpha = 0.30f), spotColor = accent.copy(alpha = 0.30f))
                else Modifier
            )
            .clip(SquircleShape)
            .background(if (isDark) Color(0xFF151D32) else Color.White)
            .background(fill)
            .border(1.dp, rim, SquircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = accent, modifier = Modifier.size(iconSize))
    }
}
