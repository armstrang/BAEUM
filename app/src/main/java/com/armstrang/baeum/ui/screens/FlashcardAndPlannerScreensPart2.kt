package com.armstrang.baeum.ui.screens

import com.armstrang.baeum.ui.theme.BaeumShapes
import com.armstrang.baeum.ui.components.korean
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.armstrang.baeum.R
import com.armstrang.baeum.data.local.RomanizationMode
import com.armstrang.baeum.data.local.VocabEntity
import com.armstrang.baeum.data.repository.BaeumRepository
import com.armstrang.baeum.data.repository.DayForecastPoint
import com.armstrang.baeum.domain.fsrs.CardMemoryStage
import com.armstrang.baeum.domain.fsrs.FsrsRating
import com.armstrang.baeum.domain.fsrs.FsrsScheduler
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumPrimaryButton
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.BaeumTopBar
import com.armstrang.baeum.ui.components.CircularGoalRing
import com.armstrang.baeum.ui.components.ComboFlamePill
import com.armstrang.baeum.ui.components.FloatingXpBadge
import com.armstrang.baeum.ui.components.LuxuryConfettiOverlay
import com.armstrang.baeum.ui.components.ProgressBarSlim
import com.armstrang.baeum.ui.components.SeoulCard
import com.armstrang.baeum.ui.components.SevenDayForecastChart
import com.armstrang.baeum.ui.theme.BaeumMotion
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.StaggeredEntrance
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.rememberAnimatedInt
import com.armstrang.baeum.ui.theme.tactileClickable
import com.armstrang.baeum.viewmodel.FlashcardFsrsUiState
import kotlinx.coroutines.launch
import kotlin.math.abs

// Part 2 of FlashcardAndPlannerScreens.kt, split to keep files reviewable.

internal val FsrsRatingShape = BaeumShapes.L

@Composable
internal fun FsrsRatingButton(
    label: String,
    interval: String,
    accent: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    val bgBrush = remember(accent) {
        Brush.verticalGradient(listOf(accent.copy(alpha = 0.16f), accent.copy(alpha = 0.06f)))
    }
    Box(
        modifier = modifier
            .height(68.dp)
            .clip(FsrsRatingShape)
            .background(bgBrush)
            .border(1.2.dp, accent.copy(alpha = 0.55f), FsrsRatingShape)
            .tactileClickable(enabled = enabled, pressedScale = 0.93f, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = interval,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// SCREEN 12 / 24 — Review Planner (Spaced repetition forecast & Memory Stages)
@Composable
fun ReviewPlannerScreen(
    allVocab: List<VocabEntity>,
    onBack: () -> Unit,
    onStartDueReview: () -> Unit,
    onStartNewStudy: () -> Unit
) {
    val extended = LocalBaeumColors.current
    val plannerSnapshot = remember(allVocab) { BaeumRepository.computeVocabAggregate(allVocab) }
    val dueToday = plannerSnapshot.dueTodayCount
    val overdue = plannerSnapshot.overdueCount
    val forecast = plannerSnapshot.sevenDayForecast
    var selectedDay by remember(forecast) { mutableStateOf<DayForecastPoint?>(forecast.firstOrNull()) }

    val total = plannerSnapshot.totalCount.coerceAtLeast(1)
    val newCount = plannerSnapshot.newCount
    val learningCount = plannerSnapshot.learningCount
    val reviewCount = plannerSnapshot.reviewCount
    val masteredCount = plannerSnapshot.masteredCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BaeumTopBar(
            title = bText("Review Planner", "Perencana Ulasan"),
            subtitle = bText("FSRS-5 spaced repetition", "Pengulangan berjarak FSRS-5"),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SeoulCard(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$dueToday",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(bText("Due today", "Jatuh tempo hari ini"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SeoulCard(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$overdue",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (overdue > 0) extended.cherryPink else extended.mint
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(bText("Overdue", "Terlambat"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SeoulCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = bText("NEXT 7 DAYS", "7 HARI KE DEPAN"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                SevenDayForecastChart(
                    points = forecast,
                    selectedOffset = selectedDay?.dayOffset,
                    onBarClick = { selectedDay = it }
                )
                selectedDay?.let { pt ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = bText(
                            "${pt.shortLabel} (${pt.dateKey}): ${pt.dueCount} card(s) scheduled",
                            "${pt.shortLabel} (${pt.dateKey}): ${pt.dueCount} kartu terjadwal"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = bText("Memory stages", "Tahap memori"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            SeoulCard(modifier = Modifier.fillMaxWidth()) {
                MemoryStageRow(bText("New", "Baru"), newCount, total, MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                MemoryStageRow(bText("Learning", "Sedang dipelajari"), learningCount, total, extended.gold)
                Spacer(modifier = Modifier.height(12.dp))
                MemoryStageRow(bText("Review", "Ulasan"), reviewCount, total, extended.mint)
                Spacer(modifier = Modifier.height(12.dp))
                MemoryStageRow(bText("Mastered (stability ≥ 21d)", "Dikuasai (stabilitas ≥ 21 hari)"), masteredCount, total, MaterialTheme.colorScheme.primary)
            }

            if (dueToday > 0) {
                BaeumPrimaryButton(
                    text = bText("Start due review ($dueToday)", "Mulai ulasan jatuh tempo ($dueToday)"),
                    onClick = onStartDueReview,
                    testTag = "planner_start_due_button"
                )
            } else {
                SeoulCard(borderColor = extended.mint.copy(alpha = 0.6f)) {
                    Text(bText("All caught up for today", "Semua ulasan hari ini selesai"), style = MaterialTheme.typography.titleMedium, color = extended.mint)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        bText(
                            "No FSRS reviews are overdue. Introduce new Korean words to keep momentum.",
                            "Tidak ada ulasan FSRS yang tertunda. Pelajari kosakata Korea baru untuk menjaga ritme."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BaeumPrimaryButton(text = bText("Study new cards", "Pelajari kartu baru"), onClick = onStartNewStudy)
            }
        }
    }
}

@Composable
internal fun MemoryStageRow(label: String, count: Int, total: Int, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text("$count", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(6.dp))
        ProgressBarSlim(progress = count.toFloat() / total.coerceAtLeast(1), color = color)
    }
}
