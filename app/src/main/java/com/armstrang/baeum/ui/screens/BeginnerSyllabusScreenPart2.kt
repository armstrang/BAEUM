package com.armstrang.baeum.ui.screens

import com.armstrang.baeum.ui.components.IconLabel
import com.armstrang.baeum.ui.components.korean
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.armstrang.baeum.domain.curriculum.BeginnerLesson
import com.armstrang.baeum.domain.curriculum.BeginnerPracticeAction
import com.armstrang.baeum.domain.curriculum.BeginnerSyllabusCatalog
import com.armstrang.baeum.domain.curriculum.RomanizationVisibility
import com.armstrang.baeum.domain.curriculum.SentenceBuildExercise
import com.armstrang.baeum.domain.curriculum.SyllabusTrack
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumPrimaryButton
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.BaeumTopBar
import com.armstrang.baeum.ui.components.CircularGoalRing
import com.armstrang.baeum.ui.components.LuxuryConfettiOverlay
import com.armstrang.baeum.ui.components.ProgressBarSlim
import com.armstrang.baeum.ui.components.SeoulCard
import com.armstrang.baeum.ui.theme.BaeumMotion
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.StaggeredEntrance
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.gentleShake
import com.armstrang.baeum.ui.theme.rememberAnimatedInt
import com.armstrang.baeum.ui.theme.tactileBindClick
import com.armstrang.baeum.ui.theme.tactileClickable
import com.armstrang.baeum.ui.theme.tactilePressScale
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

// Part 2 of BeginnerSyllabusScreen.kt, split to keep files reviewable.

/**
 * 3-Track Progressive Guided Korean Syllabus Roadmap (30 Lessons · 60 Sentence Builders · 8 Stage Bosses):
 * - Track 1: Pemula Nol → Menyusun Kalimat (12 lessons)
 * - Track 2: TOPIK I · 1–2급 (10 lessons, incl. Irregular Verbs & Noun Modifiers)
 * - Track 3: TOPIK II · 3–6급 (8 lessons)
 * Displays 3-Star Gold Mastery (★★★), Mistake Redemption Vault, and 60–90s Stage Bosses!
 */
@Composable
fun BeginnerSyllabusScreen(
    completedLessonIds: Set<String>,
    perfectLessonIds: Set<String> = emptySet(),
    defeatedStageBossNumbers: Set<Int> = emptySet(),
    mistakeVaultKeys: Set<String> = emptySet(),
    initialTrack: SyllabusTrack? = null,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenStageBoss: (Int) -> Unit = {},
    onOpenMistakeRedemption: () -> Unit = {}
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary

    val defaultTrack = remember(initialTrack, completedLessonIds) {
        initialTrack ?: BeginnerSyllabusCatalog.activeTrackFor(completedLessonIds)
    }
    var selectedTrackName by rememberSaveable(initialTrack?.name) { mutableStateOf(defaultTrack.name) }
    val selectedTrack = SyllabusTrack.fromKey(selectedTrackName) ?: SyllabusTrack.BEGINNER

    val totalDoneAll = remember(completedLessonIds) {
        BeginnerSyllabusCatalog.totalCompletionCount(completedLessonIds)
    }
    val totalLessonsAll = BeginnerSyllabusCatalog.allLessons.size

    val trackLessons = remember(selectedTrack) { BeginnerSyllabusCatalog.lessonsForTrack(selectedTrack) }
    val trackStages = remember(selectedTrack) { BeginnerSyllabusCatalog.stagesForTrack(selectedTrack) }
    val completedCount = remember(completedLessonIds, selectedTrack) {
        BeginnerSyllabusCatalog.completionCount(completedLessonIds, selectedTrack)
    }
    val perfectCount = remember(perfectLessonIds, selectedTrack) {
        BeginnerSyllabusCatalog.perfectCount(perfectLessonIds, selectedTrack)
    }
    val totalLessons = trackLessons.size
    val progress = remember(completedLessonIds, selectedTrack) {
        BeginnerSyllabusCatalog.completionFraction(completedLessonIds, selectedTrack)
    }
    val nextLesson = remember(completedLessonIds, selectedTrack) {
        BeginnerSyllabusCatalog.nextRecommendedLesson(completedLessonIds, selectedTrack)
    }
    val isTrackGraduated = completedCount >= totalLessons
    val nextTrack = remember(selectedTrack) { BeginnerSyllabusCatalog.nextTrackAfter(selectedTrack) }
    val accent = trackAccentColor(selectedTrack)
    val animPct by rememberAnimatedInt((progress * 100f).toInt(), label = "syllabus_track_pct")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BaeumTopBar(
            title = bText("Guided Korean Syllabus", "Silabus Belajar Terpandu"),
            subtitle = bText(
                "3 Tracks · $totalDoneAll/$totalLessonsAll lessons mastered",
                "3 Jalur · $totalDoneAll/$totalLessonsAll pelajaran selesai"
            ),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 3-Track Selector Ribbon (Pemula Nol | TOPIK I | TOPIK II) with Liquid Spring Capsule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(LessonOptionShape)
                    .background(extended.elevatedSurface.copy(alpha = 0.56f))
                    .border(1.dp, extended.glassHighlightBorder, LessonOptionShape)
                    .padding(4.dp)
                    .testTag("syllabus_track_switcher")
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val tracks = SyllabusTrack.entries
                    val segmentWidth = maxWidth / tracks.size.coerceAtLeast(1)
                    val density = LocalDensity.current
                    val segmentWidthPx = with(density) { segmentWidth.toPx() }
                    val selectedIdx = tracks.indexOf(selectedTrack).coerceAtLeast(0)
                    val glidePosState = animateFloatAsState(
                        targetValue = selectedIdx.toFloat(),
                        animationSpec = if (extended.reducedMotion) tween(0) else BaeumMotion.liquidSpring(),
                        label = "syllabus_track_glide"
                    )
                    val activePillColor by animateColorAsState(
                        targetValue = accent.copy(alpha = 0.22f),
                        animationSpec = tween(if (extended.reducedMotion) 0 else 240),
                        label = "syllabus_track_pill_fill"
                    )
                    val activePillBorder by animateColorAsState(
                        targetValue = accent.copy(alpha = 0.85f),
                        animationSpec = tween(if (extended.reducedMotion) 0 else 240),
                        label = "syllabus_track_pill_border"
                    )

                    // Gliding liquid capsule indicator (draw-phase transform, zero relayout)
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                val pos = glidePosState.value
                                val travel = abs(pos - selectedIdx.toFloat()).coerceIn(0f, 1f)
                                translationX = pos * segmentWidthPx
                                if (!extended.reducedMotion) {
                                    scaleX = 1f + (0.08f * travel)
                                    scaleY = 1f - (0.04f * travel)
                                }
                            }
                            .width(segmentWidth)
                            .height(58.dp)
                            .clip(TileChipShape)
                            .background(activePillColor)
                            .border(1.4.dp, activePillBorder, TileChipShape)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        tracks.forEach { track ->
                            val isSelected = track == selectedTrack
                            val tAccent = trackAccentColor(track)
                            val tDone = BeginnerSyllabusCatalog.completionCount(completedLessonIds, track)
                            val tTotal = BeginnerSyllabusCatalog.lessonsForTrack(track).size
                            val tGrad = tDone >= tTotal
                            val interaction = remember { MutableInteractionSource() }
                            val badgeColor by animateColorAsState(
                                targetValue = if (isSelected) tAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = tween(if (extended.reducedMotion) 0 else 200),
                                label = "track_badge_tint_${track.name}"
                            )
                            val titleColor by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = tween(if (extended.reducedMotion) 0 else 200),
                                label = "track_title_tint_${track.name}"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 58.dp)
                                    .tactilePressScale(interactionSource = interaction, pressedScale = 0.95f)
                                    .clip(TileChipShape)
                                    .tactileBindClick(interactionSource = interaction) {
                                        selectedTrackName = track.name
                                    }
                                    .testTag("syllabus_track_tab_${track.name.lowercase()}")
                                    .padding(horizontal = 6.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = track.badgeKo,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = badgeColor,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = bText(track.shortLabelEn, track.shortLabelId),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = titleColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (tGrad) "$tDone/$tTotal ✓" else "$tDone/$tTotal",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (tGrad) extended.mint else tAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = selectedTrack,
                transitionSpec = {
                    BaeumMotion.directionalContentTransform(
                        forward = targetState.ordinal >= initialState.ordinal,
                        reducedMotion = extended.reducedMotion,
                        durationMs = 240
                    )
                },
                label = "syllabus_track_content"
            ) { activeTrack ->
                val activeAccent = trackAccentColor(activeTrack)
                val activeStages = BeginnerSyllabusCatalog.stagesForTrack(activeTrack)
                val activeDone = BeginnerSyllabusCatalog.completionCount(completedLessonIds, activeTrack)
                val activeTotal = BeginnerSyllabusCatalog.lessonsForTrack(activeTrack).size
                val activePerfect = BeginnerSyllabusCatalog.perfectCount(perfectLessonIds, activeTrack)
                val activeGrad = activeDone >= activeTotal
                val activeNext = BeginnerSyllabusCatalog.nextRecommendedLesson(completedLessonIds, activeTrack)
                val activeProgress = BeginnerSyllabusCatalog.completionFraction(completedLessonIds, activeTrack)
                val bridgeNextTrack = BeginnerSyllabusCatalog.nextTrackAfter(activeTrack)
                val beginnerReady = BeginnerSyllabusCatalog.isTrackGraduated(completedLessonIds, SyllabusTrack.BEGINNER)

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Hero Roadmap Card for Active Track
                    BaeumGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("beginner_syllabus_hero"),
                        style = BaeumGlassStyle.HERO,
                        accentGlowColor = if (activeGrad) extended.gold else activeAccent,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.School,
                                        contentDescription = null,
                                        tint = if (activeGrad) extended.gold else activeAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${activeTrack.badgeKo}  ·  " + bText(activeTrack.titleEn, activeTrack.titleId),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 0.8.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = if (activeGrad) extended.gold else activeAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (activeGrad) {
                                        bText("Track Graduated!", "Silabus Lulus!")
                                    } else {
                                        bText(
                                            "$activeDone / $activeTotal lessons done",
                                            "$activeDone / $activeTotal pelajaran selesai"
                                        )
                                    },
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = bText(activeTrack.subtitleEn, activeTrack.subtitleId),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                // 3-Star Gold Mastery Counter Pill
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(LessonPillShape)
                                            .background(extended.gold.copy(alpha = 0.14f))
                                            .border(1.dp, extended.gold.copy(alpha = 0.38f), LessonPillShape)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = extended.gold,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = bText(
                                                    "$activePerfect/$activeTotal Perfect ★★★",
                                                    "$activePerfect/$activeTotal Sempurna ★★★"
                                                ),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = extended.gold
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            CircularGoalRing(
                                progress = activeProgress,
                                centerLabel = if (activeTrack == selectedTrack) "$animPct%" else "${(activeProgress * 100).toInt()}%",
                                centerSubLabel = "$activeDone/$activeTotal",
                                size = 84.dp,
                                strokeWidth = 7.dp,
                                accentColor = if (activeGrad) extended.gold else activeAccent
                            )
                        }

                        // Warm non-blocking suggestion if peeking at TOPIK I/II before finishing Beginner
                        if (activeTrack != SyllabusTrack.BEGINNER && !beginnerReady && activeDone == 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(LessonPillShape)
                                    .background(extended.mint.copy(alpha = 0.10f))
                                    .border(1.dp, extended.mint.copy(alpha = 0.30f), LessonPillShape)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = extended.mint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = bText(
                                        "New to Hangul? Start with 'Zero → Sentence' first — or jump right in anytime!",
                                        "Baru mulai Hangul? Mulai dari 'Pemula Nol' dulu — atau langsung pelajari jalur ini bebas!"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        BaeumPrimaryButton(
                            text = when {
                                activeDone == 0 -> bText(
                                    "Start Lesson 1 · ${activeNext.titleEn}",
                                    "Mulai Pelajaran 1 · ${activeNext.titleId}"
                                )
                                activeGrad && bridgeNextTrack != null -> bText(
                                    "Advance to ${bridgeNextTrack.shortLabelEn} Syllabus →",
                                    "Naik ke Silabus ${bridgeNextTrack.shortLabelId} →"
                                )
                                activeGrad -> bText(
                                    "Review Final Lesson · ${activeNext.titleEn}",
                                    "Ulas Pelajaran Akhir · ${activeNext.titleId}"
                                )
                                else -> bText(
                                    "Continue Lesson ${activeNext.number} · ${activeNext.titleEn}",
                                    "Lanjut Pelajaran ${activeNext.number} · ${activeNext.titleId}"
                                )
                            },
                            onClick = {
                                if (activeGrad && bridgeNextTrack != null) {
                                    selectedTrackName = bridgeNextTrack.name
                                } else {
                                    onOpenLesson(activeNext.id)
                                }
                            },
                            testTag = "beginner_syllabus_continue_cta"
                        )
                    }

                    // Mistake Redemption Vault Banner ("Balas Dendam Kesalahan")
                    if (mistakeVaultKeys.isNotEmpty()) {
                        BaeumGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("syllabus_mistake_redemption_card"),
                            style = BaeumGlassStyle.STANDARD,
                            accentGlowColor = extended.cherryPink,
                            borderColor = extended.cherryPink.copy(alpha = 0.55f),
                            onClick = onOpenMistakeRedemption
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(LessonEmblemShape)
                                        .background(extended.cherryPink.copy(alpha = 0.18f))
                                        .border(1.dp, extended.cherryPink.copy(alpha = 0.5f), LessonEmblemShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = extended.cherryPink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bText(
                                            "MISTAKE REDEMPTION · ${mistakeVaultKeys.size} WAITING",
                                            "BALAS DENDAM KESALAHAN · ${mistakeVaultKeys.size} SOAL"
                                        ),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = extended.cherryPink
                                    )
                                    Text(
                                        text = bText(
                                            "Turn past slips into mastery (+20 XP each!)",
                                            "Taklukkan ulang soal yang sempat salah (+20 XP/soal!)"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = extended.cherryPink,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    // Stages & Numbered Lesson Cards for Active Track
                    activeStages.forEachIndexed { stageIdx, stage ->
                        val stageLessons = BeginnerSyllabusCatalog.lessonsForStage(stage.number)
                        val stageDone = stageLessons.count { it.id in completedLessonIds }
                        val stageAccent = when (stage.accentTag) {
                            "mint" -> extended.mint
                            "gold" -> extended.gold
                            "cherry" -> extended.cherryPink
                            else -> primary
                        }

                        StaggeredEntrance(index = stageIdx) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "STAGE ${stageIdx + 1}  ·  ${stage.titleKo}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.3.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = stageAccent
                                        )
                                        Text(
                                            text = bText(stage.titleEn, stage.titleId),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = bText(stage.subtitleEn, stage.subtitleId),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(LessonPillShape)
                                            .background(stageAccent.copy(alpha = 0.16f))
                                            .border(1.dp, stageAccent.copy(alpha = 0.42f), LessonPillShape)
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = if (stageDone == stageLessons.size) "$stageDone/${stageLessons.size} ✓" else "$stageDone/${stageLessons.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = stageAccent
                                        )
                                    }
                                }

                                stageLessons.forEach { lesson ->
                                    val isDone = lesson.id in completedLessonIds
                                    val isPerfect = lesson.id in perfectLessonIds
                                    val isRecommendedNext = !activeGrad && lesson.id == activeNext.id
                                    val emblemColor = when {
                                        isPerfect -> extended.gold
                                        isDone -> extended.mint
                                        else -> stageAccent
                                    }
                                    val emblemBrush = remember(emblemColor) {
                                        Brush.verticalGradient(
                                            listOf(emblemColor.copy(alpha = 0.24f), emblemColor.copy(alpha = 0.08f))
                                        )
                                    }

                                    BaeumGlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("beginner_lesson_card_${lesson.id}"),
                                        style = if (isRecommendedNext) BaeumGlassStyle.STANDARD else BaeumGlassStyle.SUBTLE,
                                        accentGlowColor = if (isRecommendedNext) stageAccent else emblemColor,
                                        borderColor = when {
                                            isRecommendedNext -> stageAccent.copy(alpha = 0.72f)
                                            isPerfect -> extended.gold.copy(alpha = 0.48f)
                                            isDone -> extended.mint.copy(alpha = 0.38f)
                                            else -> Color.Unspecified
                                        },
                                        onClick = { onOpenLesson(lesson.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(50.dp)
                                                    .clip(LessonEmblemShape)
                                                    .background(emblemBrush)
                                                    .border(1.dp, emblemColor.copy(alpha = 0.5f), LessonEmblemShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = lesson.emblemKo,
                                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = emblemColor
                                                )
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = String.format(java.util.Locale.US, "%02d", lesson.number),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = stageAccent
                                                    )
                                                    Text(
                                                        text = bText("${lesson.estimatedMinutes} min", "${lesson.estimatedMinutes} mnt"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(primary.copy(alpha = 0.12f))
                                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                                    ) {
                                                        Text(
                                                            text = bText("BUILD", "SUSUN"),
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.ExtraBold
                                                            ),
                                                            color = primary
                                                        )
                                                    }
                                                    if (isRecommendedNext) {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(stageAccent.copy(alpha = 0.18f))
                                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                text = bText("NEXT", "MULAI SINI"),
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.ExtraBold
                                                                ),
                                                                color = stageAccent
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = bText(lesson.titleEn, lesson.titleId),
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = bText(lesson.goalEn, lesson.goalId),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Column(horizontalAlignment = Alignment.End) {
                                                if (isPerfect) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                        repeat(3) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Star,
                                                                contentDescription = null,
                                                                tint = extended.gold,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = bText("Perfect", "Sempurna"),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = extended.gold
                                                    )
                                                } else if (isDone) {
                                                    Icon(
                                                        imageVector = Icons.Filled.CheckCircle,
                                                        contentDescription = bText("Completed", "Selesai"),
                                                        tint = extended.mint,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                        repeat(2) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Star,
                                                                contentDescription = null,
                                                                tint = extended.gold,
                                                                modifier = Modifier.size(11.dp)
                                                            )
                                                        }
                                                        Icon(
                                                            imageVector = Icons.Outlined.StarBorder,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                    }
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                        contentDescription = bText("Open lesson", "Buka pelajaran"),
                                                        tint = if (isRecommendedNext) stageAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Timed Stage Boss Challenge Card at the end of every stage!
                                val bossDefeated = stage.number in defeatedStageBossNumbers
                                val bossAccent = if (bossDefeated) extended.gold else extended.cherryPink
                                BaeumGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("stage_boss_card_${stage.number}"),
                                    style = BaeumGlassStyle.STANDARD,
                                    accentGlowColor = bossAccent,
                                    borderColor = bossAccent.copy(alpha = 0.55f),
                                    onClick = { onOpenStageBoss(stage.number) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(bossAccent.copy(alpha = 0.18f))
                                                .border(1.5.dp, bossAccent, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = stage.bossSealKo,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = bossAccent
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (bossDefeated) {
                                                    bText("STAGE BOSS DEFEATED · SEAL UNLOCKED ✓", "BOS TAHAP TUMBANG · STEMPEL TERBUKA ✓")
                                                } else {
                                                    bText(
                                                        "⚔️ STAGE BOSS · ${stage.bossTimeSeconds}s GAUNTLET (+120 XP)",
                                                        "⚔️ BOS TAHAP · TANTANGAN ${stage.bossTimeSeconds}d (+120 XP)"
                                                    )
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.7.sp
                                                ),
                                                color = bossAccent
                                            )
                                            Text(
                                                text = if (bossDefeated) {
                                                    bText("Replay Boss Challenge anytime to keep sharp", "Ulangi tantangan Bos kapan saja untuk menjaga ketajaman")
                                                } else if (stageDone == stageLessons.size) {
                                                    bText("All lessons done — challenge the Boss to claim '${stage.bossSealKo}'!", "Semua pelajaran selesai — kalahkan Bos untuk klaim stempel '${stage.bossSealKo}'!")
                                                } else {
                                                    bText("Mixed audio + sentence + rapid check (6 rounds)", "Campuran audio + susun kalimat + cek cepat (6 ronde)")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = bossAccent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Next-Track Progression Bridge Card
                    if (bridgeNextTrack != null) {
                        val nextAccent = trackAccentColor(bridgeNextTrack)
                        BaeumGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            style = BaeumGlassStyle.SUBTLE,
                            accentGlowColor = nextAccent,
                            borderColor = nextAccent.copy(alpha = 0.42f),
                            onClick = { selectedTrackName = bridgeNextTrack.name }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bText("NEXT GUIDED TRACK", "SILABUS TAHAP BERIKUTNYA"),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.1.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = nextAccent
                                    )
                                    Text(
                                        text = bText(bridgeNextTrack.titleEn, bridgeNextTrack.titleId),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = bText(bridgeNextTrack.subtitleEn, bridgeNextTrack.subtitleId),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = nextAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
