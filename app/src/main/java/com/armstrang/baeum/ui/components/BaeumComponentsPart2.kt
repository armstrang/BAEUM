package com.armstrang.baeum.ui.components

import com.armstrang.baeum.ui.theme.Motion
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.armstrang.baeum.R
import com.armstrang.baeum.data.repository.DayForecastPoint
import com.armstrang.baeum.ui.theme.BaeumMotion
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.luxuryShimmer
import com.armstrang.baeum.ui.theme.tactileBindClick
import com.armstrang.baeum.ui.theme.tactileClickable
import com.armstrang.baeum.ui.theme.tactilePressScale
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Part 2 of BaeumComponents.kt, split to keep files reviewable.

/**
 * Interactive 7-day FSRS forecast chart with zero-relayout GPU-drawn spring capsule bars.
 */
@Composable
fun SevenDayForecastChart(
    points: List<DayForecastPoint>,
    selectedOffset: Int? = null,
    onBarClick: (DayForecastPoint) -> Unit = {}
) {
    val maxDue = remember(points) { (points.maxOfOrNull { it.dueCount } ?: 0).coerceAtLeast(1) }
    val primary = MaterialTheme.colorScheme.primary
    val extended = LocalBaeumColors.current
    val mutedBar = extended.elevatedSurface
    val mutedText = MaterialTheme.colorScheme.onSurfaceVariant
    val colorAnimMs = if (extended.reducedMotion) 0 else 200

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        points.forEach { pt ->
            val isHighlighted = selectedOffset == pt.dayOffset || (selectedOffset == null && pt.dayOffset == 0)
            val targetFraction = if (pt.dueCount == 0) 0.14f else (pt.dueCount.toFloat() / maxDue).coerceIn(0.18f, 1f)
            val barFractionState = animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = if (extended.reducedMotion) Motion.spatialFast() else BaeumMotion.luxurySpring(),
                label = "forecast_bar_${pt.dayOffset}"
            )
            val labelColor by animateColorAsState(
                targetValue = if (isHighlighted) primary else mutedText,
                animationSpec = Motion.effectsDefault(reduced = (colorAnimMs) == 0),
                label = "forecast_label_${pt.dayOffset}"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(ForecastColumnShape)
                    .background(
                        if (isHighlighted) {
                            primary.copy(alpha = if (extended.isDark) 0.12f else 0.08f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .then(
                        if (isHighlighted) {
                            Modifier.border(
                                width = 1.dp,
                                color = primary.copy(alpha = 0.28f),
                                shape = ForecastColumnShape
                            )
                        } else Modifier
                    )
                    .tactileClickable(pressedScale = 0.94f) { onBarClick(pt) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = pt.dueCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = labelColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .height(68.dp)
                        .width(26.dp)
                        .drawWithCache {
                            val barW = 20.dp.toPx().coerceAtMost(size.width)
                            val barX = (size.width - barW) / 2f
                            val radius = CornerRadius(barW / 2f, barW / 2f)
                            val rimStroke = Stroke(width = 1.dp.toPx())
                            val activeBrush = Brush.verticalGradient(
                                colors = listOf(primary, extended.mint.copy(alpha = 0.88f)),
                                startY = 0f,
                                endY = size.height
                            )
                            val inactiveBrush = Brush.verticalGradient(
                                colors = listOf(mutedBar.copy(alpha = 0.95f), mutedBar.copy(alpha = 0.55f)),
                                startY = 0f,
                                endY = size.height
                            )
                            val glowBrush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.30f), Color.Transparent),
                                center = Offset(size.width / 2f, size.height * 0.65f),
                                radius = size.width * 0.95f
                            )
                            val highlightRimColor = Color.White.copy(alpha = 0.35f)

                            onDrawBehind {
                                val frac = barFractionState.value.coerceIn(0.12f, 1f)
                                val barH = (size.height * frac).coerceAtLeast(8.dp.toPx())
                                val barTop = size.height - barH
                                if (isHighlighted) {
                                    drawCircle(
                                        brush = glowBrush,
                                        radius = size.width * 0.95f,
                                        center = Offset(size.width / 2f, barTop + barH * 0.5f)
                                    )
                                }
                                drawRoundRect(
                                    brush = if (isHighlighted) activeBrush else inactiveBrush,
                                    topLeft = Offset(barX, barTop),
                                    size = Size(barW, barH),
                                    cornerRadius = radius
                                )
                                if (isHighlighted) {
                                    drawRoundRect(
                                        color = highlightRimColor,
                                        topLeft = Offset(barX, barTop),
                                        size = Size(barW, barH),
                                        cornerRadius = radius,
                                        style = rimStroke
                                    )
                                }
                            }
                        }
                )
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = pt.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isHighlighted) MaterialTheme.colorScheme.onSurface else mutedText,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Studio-grade luminous acoustic waveform with organic exponential frame smoothing
 * and cached vertical gradient brushes (zero per-frame allocations).
 */
@Composable
fun RealWaveformBars(
    amplitudes: List<Float>,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary
    val mint = extended.mint
    val gold = extended.gold
    val idleColor = extended.elevatedSurface
    val barsToShow = 24

    val targetLevels = remember(barsToShow) { FloatArray(barsToShow) { 0.14f } }
    val displayLevels = remember(barsToShow) { FloatArray(barsToShow) { 0.14f } }
    var frameTick by remember { mutableIntStateOf(0) }

    // Update target buffer without allocating intermediate lists
    val ampSize = amplitudes.size
    if (ampSize == 0) {
        for (i in 0 until barsToShow) targetLevels[i] = 0.14f
    } else if (ampSize >= barsToShow) {
        val offset = ampSize - barsToShow
        for (i in 0 until barsToShow) targetLevels[i] = amplitudes[offset + i].coerceIn(0.12f, 1.0f)
    } else {
        val pad = barsToShow - ampSize
        for (i in 0 until pad) targetLevels[i] = 0.12f
        for (i in 0 until ampSize) targetLevels[pad + i] = amplitudes[i].coerceIn(0.12f, 1.0f)
    }

    if (extended.reducedMotion) {
        for (i in 0 until barsToShow) displayLevels[i] = targetLevels[i]
    } else {
        LaunchedEffect(isActive, ampSize, amplitudes.lastOrNull()) {
            var settled = false
            while (!settled) {
                withFrameNanos {
                    var maxDiff = 0f
                    for (i in 0 until barsToShow) {
                        val diff = targetLevels[i] - displayLevels[i]
                        val step = diff * 0.28f
                        displayLevels[i] = if (abs(diff) < 0.008f) targetLevels[i] else displayLevels[i] + step
                        if (abs(diff) > maxDiff) maxDiff = abs(diff)
                    }
                    settled = maxDiff < 0.008f
                    frameTick++
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .drawWithCache {
                val primaryBrush = Brush.verticalGradient(listOf(primary, mint.copy(alpha = 0.72f)))
                val mintBrush = Brush.verticalGradient(listOf(mint, primary.copy(alpha = 0.72f)))
                val goldBrush = Brush.verticalGradient(listOf(gold, primary.copy(alpha = 0.75f)))
                val gap = size.width / (barsToShow * 2f)
                val barWidth = ((size.width / barsToShow) - gap).coerceAtLeast(3.5f)
                val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

                onDrawBehind {
                    @Suppress("UNUSED_VARIABLE")
                    val tick = frameTick
                    val showIdle = !isActive && ampSize == 0
                    for (idx in 0 until barsToShow) {
                        val amp = displayLevels[idx].coerceIn(0.12f, 1.0f)
                        val h = (size.height * amp).coerceAtLeast(6f)
                        val x = idx * (barWidth + gap) + gap / 2f
                        val y = (size.height - h) / 2f
                        if (showIdle) {
                            drawRoundRect(
                                color = idleColor,
                                topLeft = Offset(x, y),
                                size = Size(barWidth, h),
                                cornerRadius = corner
                            )
                        } else {
                            val brush = when {
                                idx % 5 == 0 -> goldBrush
                                idx % 2 == 0 -> mintBrush
                                else -> primaryBrush
                            }
                            drawRoundRect(
                                brush = brush,
                                topLeft = Offset(x, y),
                                size = Size(barWidth, h),
                                cornerRadius = corner
                            )
                        }
                    }
                }
            }
    )
}
