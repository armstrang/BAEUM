package com.armstrang.baeum.ui.components.focus

import com.armstrang.baeum.ui.components.FitText
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.armstrang.baeum.domain.focus.NextStep
import com.armstrang.baeum.ui.components.BaeumPrimaryButton
import com.armstrang.baeum.ui.theme.BaeumShapes
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.Motion
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.tactileClickable

/**
 * Inside the Home hero: ONE next step (title + why + time) and ONE primary button.
 * The daily-goal ring sits beside it as context, not as another thing to tap.
 */
@Composable
fun NextStepHeroContent(
    step: NextStep,
    goalProgress: Float,
    todayWords: Int,
    dailyGoal: Int,
    eyebrowColor: Color,
    titleColor: Color,
    subColor: Color,
    ringColor: Color,
    onStart: () -> Unit,
    footer: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bText("NEXT STEP", "LANGKAH BERIKUTNYA"),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = eyebrowColor
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = bText(step.titleEn, step.titleId),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = bText(step.reasonEn, step.reasonId),
                    style = MaterialTheme.typography.bodyMedium,
                    color = subColor,
                    maxLines = 2
                )
            }
            Spacer(Modifier.padding(start = 12.dp))
            GoalRing(
                progress = goalProgress,
                color = ringColor,
                trackColor = subColor.copy(alpha = 0.25f),
                label = "$todayWords/$dailyGoal",
                labelColor = titleColor,
                captionColor = subColor,
                contentDescription = bText(
                    "Daily goal: $todayWords of $dailyGoal words",
                    "Target harian: $todayWords dari $dailyGoal kata"
                )
            )
        }
        Spacer(Modifier.height(18.dp))
        val ctaLabel = bText(step.ctaEn, step.ctaId)
        val spoken = "$ctaLabel: ${bText(step.titleEn, step.titleId)}. ${bText(step.reasonEn, step.reasonId)}"
        BaeumPrimaryButton(
            text = ctaLabel,
            onClick = onStart,
            // TalkBack hears the whole next step on the button: "Start lesson: 6 Basic Vowels… Lesson 1 · ~3 min".
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = spoken },
            testTag = "home_next_step_cta"
        )
        if (footer != null) {
            Spacer(Modifier.height(16.dp))
            footer()
        }
    }
}

@Composable
private fun GoalRing(
    progress: Float,
    color: Color,
    trackColor: Color,
    label: String,
    labelColor: Color,
    captionColor: Color,
    contentDescription: String,
) {
    val reduced = LocalBaeumColors.current.reducedMotion
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), Motion.spatialSlow(reduced), label = "goal_ring")
    Box(
        modifier = Modifier
            .size(72.dp)
            .semantics(mergeDescendants = true) { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(72.dp)) {
            val stroke = 6.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(trackColor, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            drawArc(color, -90f, 360f * animated, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FitText(label, MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), labelColor, Modifier.padding(horizontal = 8.dp))
            FitText(bText("words", "kata"), MaterialTheme.typography.labelSmall, captionColor, Modifier.padding(horizontal = 10.dp))
        }
    }
}

/**
 * Progressive disclosure: a calm header row (title + one-line summary + chevron) that
 * expands its content in place. Collapsed by default so hub screens stay focused.
 */
@Composable
fun DisclosureSection(
    title: String,
    summary: String,
    testTag: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val reduced = LocalBaeumColors.current.reducedMotion
    var expanded by rememberSaveable(testTag) { mutableStateOf(initiallyExpanded) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, Motion.spatialFast(reduced), label = "disclosure_chevron")
    val stateText = if (expanded) bText("expanded", "terbuka") else bText("collapsed", "tertutup")
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clip(BaseShape)
                .tactileClickable(pressedScale = 0.985f) { expanded = !expanded }
                .semantics(mergeDescendants = true) {
                    stateDescription = stateText
                }
                .padding(horizontal = 4.dp, vertical = 8.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer { rotationZ = rotation }
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(Motion.spatialDefault(reduced)) + fadeIn(Motion.effectsDefault(reduced)),
            exit = shrinkVertically(Motion.spatialFast(reduced)) + fadeOut(Motion.effectsFast(reduced))
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

private val BaseShape = BaeumShapes.M
