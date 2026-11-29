package com.armstrang.baeum.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.armstrang.baeum.ui.components.SquircleShape
import kotlin.math.min

/**
 * "Soft Atelier" shape scale — the ONLY corner shapes screens may use
 * (ShapeTokenGuardTest enforces it).
 *
 *  Pill — buttons, chips that hug text, toggles, progress tracks
 *  XL 32 — sheets, hero cards, dialogs
 *  L 24  — cards, list groups
 *  M 18  — inner tiles, inputs, list rows, secondary buttons
 *  S 12  — small badges, compact chips
 *  Seal  — icon containers (superellipse)
 *  Circle — avatars, audio/play buttons, dots
 *
 * Nested surfaces stay concentric: inner radius = outer radius − padding, rounded
 * to the nearest token (card L with 8dp padding → inner M).
 */
object BaeumShapes {
    val Pill: CornerBasedShape = RoundedCornerShape(percent = 50)
    val XL: CornerBasedShape = SoftShape(32.dp)
    val L: CornerBasedShape = SoftShape(24.dp)
    val M: CornerBasedShape = SoftShape(18.dp)
    val S: CornerBasedShape = SoftShape(12.dp)
    val Seal: Shape = SquircleShape
    val Circle: Shape = CircleShape

    /** Bottom sheet: XL top corners, square bottom (sits on the screen edge). */
    val SheetTop: CornerBasedShape = SoftShape(topStart = 32.dp, topEnd = 32.dp, bottomEnd = 0.dp, bottomStart = 0.dp)

    /** Nearest token for an arbitrary radius (used when migrating legacy values). */
    fun nearest(radius: Dp): CornerBasedShape = when {
        radius <= 12.dp -> S
        radius <= 18.dp -> M
        radius <= 24.dp -> L
        else -> XL
    }
}

/**
 * Rounded rectangle with *smoothed* corners (continuous-curvature blend, the
 * "corner smoothing" seen in iOS/Figma). Each corner starts curving earlier
 * (1.6× the radius along each edge) and eases into the arc, so the shape reads as
 * soft and organic instead of a circle glued onto a box. Radii clamp to half the
 * shortest side, so a short surface becomes a pill. Being a [CornerBasedShape], it
 * drops into Material components (Shapes, Card, Button) like RoundedCornerShape.
 */
class SoftShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
    private val smoothing: Float = 0.6f
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    constructor(all: Dp) : this(CornerSize(all), CornerSize(all), CornerSize(all), CornerSize(all))

    constructor(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp) :
        this(CornerSize(topStart), CornerSize(topEnd), CornerSize(bottomEnd), CornerSize(bottomStart))

    override fun copy(topStart: CornerSize, topEnd: CornerSize, bottomEnd: CornerSize, bottomStart: CornerSize) =
        SoftShape(topStart, topEnd, bottomEnd, bottomStart, smoothing)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        val rtl = layoutDirection == LayoutDirection.Rtl
        return Outline.Generic(
            smoothRect(
                size,
                tl = if (rtl) topEnd else topStart,
                tr = if (rtl) topStart else topEnd,
                br = if (rtl) bottomStart else bottomEnd,
                bl = if (rtl) bottomEnd else bottomStart,
                smoothing = smoothing
            )
        )
    }

    override fun equals(other: Any?): Boolean =
        other is SoftShape && other.topStart == topStart && other.topEnd == topEnd &&
            other.bottomEnd == bottomEnd && other.bottomStart == bottomStart && other.smoothing == smoothing

    override fun hashCode(): Int =
        ((topStart.hashCode() * 31 + topEnd.hashCode()) * 31 + bottomEnd.hashCode()) * 31 + bottomStart.hashCode()
}

/**
 * One cubic per corner. For radius r the corner spans p = r·(1+s) along each edge;
 * control points are placed so the curve's midpoint matches a circular arc of radius r
 * (distance 0.2929·r from the corner on each axis), giving the same visual roundness
 * with a gentler entry.
 */
internal fun smoothRect(size: Size, tl: Float, tr: Float, br: Float, bl: Float, smoothing: Float): Path {
    val w = size.width
    val h = size.height
    val maxP = min(w, h) / 2f
    fun extent(r: Float) = min(r * (1f + smoothing), maxP)
    // control distance c from the corner along each edge: mid = 0.375c + 0.125p = 0.2929·r_eff
    fun control(p: Float): Float {
        val rEff = p / (1f + smoothing)
        return ((0.2929f * rEff - 0.125f * p) / 0.375f).coerceIn(0f, p)
    }
    val pTL = extent(tl); val pTR = extent(tr); val pBR = extent(br); val pBL = extent(bl)
    val cTL = control(pTL); val cTR = control(pTR); val cBR = control(pBR); val cBL = control(pBL)
    return Path().apply {
        moveTo(pTL, 0f)
        lineTo(w - pTR, 0f)
        cubicTo(w - cTR, 0f, w, cTR, w, pTR)
        lineTo(w, h - pBR)
        cubicTo(w, h - cBR, w - cBR, h, w - pBR, h)
        lineTo(pBL, h)
        cubicTo(cBL, h, 0f, h - cBL, 0f, h - pBL)
        lineTo(0f, pTL)
        cubicTo(0f, cTL, cTL, 0f, pTL, 0f)
        close()
    }
}
