package com.armstrang.baeum.ui.screens

import androidx.compose.material.icons.filled.Visibility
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

// Part 4 of BeginnerSyllabusScreen.kt, split to keep files reviewable.

/**
 * 4-Phase Interactive Guided Lesson Player (Easy to Learn, Addictive & Challenging):
 * Phase 1 (Belajar): Warm concept + Golden Rule + Audio study cards with mnemonics
 * Phase 2 (Susun Kalimat): Interactive Tap-to-Assemble Word/Syllable Builder + Hint + Auto Korean TTS
 * Phase 3 (Cek Cepat): 3 fast mastery checks with immediate explanations
 * Phase 4 (Selesai): 3-Star Gold Mastery Seal (★★★), Confetti, +XP & seamless Next Lesson / Next Track CTA!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BeginnerLessonScreen(
    lesson: BeginnerLesson?,
    isAlreadyCompleted: Boolean,
    isAlreadyPerfect: Boolean = false,
    onBack: () -> Unit,
    onSpeakKorean: (String) -> Unit,
    onCheckSound: (Boolean, Int) -> Unit,
    onLessonCompleted: (String, Boolean) -> Unit,
    onMistakeRecorded: (String) -> Unit = {},
    onOpenNextLesson: (String) -> Unit,
    onOpenNextTrack: (SyllabusTrack) -> Unit = {},
    onOpenPracticeAction: (BeginnerPracticeAction) -> Unit
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary

    if (lesson == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            BaeumTopBar(title = bText("Guided Lesson", "Pelajaran Terpandu"), onBack = onBack)
            Column(modifier = Modifier.padding(20.dp)) {
                SeoulCard {
                    Text(bText("Lesson not found.", "Pelajaran tidak ditemukan."))
                    Spacer(modifier = Modifier.height(10.dp))
                    BaeumSecondaryButton(text = bText("Back to Syllabus", "Kembali ke Silabus"), onClick = onBack)
                }
            }
        }
        return
    }

    val trackAccent = trackAccentColor(lesson.track)
    val trackTotalLessons = remember(lesson.track) {
        BeginnerSyllabusCatalog.lessonsForTrack(lesson.track).size
    }
    val nextLesson = remember(lesson.id) { BeginnerSyllabusCatalog.nextLessonInTrack(lesson) }
    val nextTrack = remember(lesson.track) { BeginnerSyllabusCatalog.nextTrackAfter(lesson.track) }
    val romPolicy = remember(lesson.id) { BeginnerSyllabusCatalog.romanizationPolicyFor(lesson) }

    var phase by remember(lesson.id) { mutableStateOf(BeginnerLessonPhase.LEARN) }
    var buildIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var checkIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.id, checkIndex) { mutableStateOf<String?>(null) }
    var streakCount by remember(lesson.id) { mutableIntStateOf(0) }
    var mistakesCount by remember(lesson.id) { mutableIntStateOf(0) }
    var checkCorrectCount by remember(lesson.id) { mutableIntStateOf(0) }
    var wrongShakeSeq by remember(lesson.id) { mutableIntStateOf(0) }
    var completionCommitted by remember(lesson.id) { mutableStateOf(false) }
    val peekedCardIndices = remember(lesson.id) { mutableStateListOf<Int>() }
    var audioPromptRevealed by remember(lesson.id, buildIndex) { mutableStateOf(false) }

    // Sentence-builder interactive state per exercise
    val activeExercise: SentenceBuildExercise? = lesson.sentenceExercises.getOrNull(buildIndex)
    val shuffledBank = remember(lesson.id, buildIndex) {
        if (activeExercise == null) emptyList()
        else {
            val combined = (activeExercise.targetTokens + activeExercise.distractorTokens)
                .mapIndexed { idx, token -> idx to token }
            val rng = Random(lesson.id.hashCode() * 31 + buildIndex * 17 + 7)
            val shuffled = combined.shuffled(rng)
            // Guarantee it doesn't accidentally render already solved in exact order
            if (shuffled.map { it.second }.take(activeExercise.targetTokens.size) == activeExercise.targetTokens && shuffled.size > 1) {
                shuffled.reversed()
            } else {
                shuffled
            }
        }
    }
    val selectedTileIds = remember(lesson.id, buildIndex) { mutableStateListOf<Int>() }
    var buildSolved by remember(lesson.id, buildIndex) { mutableStateOf(false) }
    var buildWrongFeedback by remember(lesson.id, buildIndex) { mutableStateOf(false) }
    var buildHintVisible by remember(lesson.id, buildIndex) { mutableStateOf(false) }

    val phaseProgress = when (phase) {
        BeginnerLessonPhase.LEARN -> 0.22f
        BeginnerLessonPhase.SENTENCE_BUILD -> 0.28f + ((buildIndex + if (buildSolved) 1 else 0).toFloat() / lesson.sentenceExercises.size.coerceAtLeast(1)) * 0.34f
        BeginnerLessonPhase.MINI_CHECK -> 0.65f + ((checkIndex + if (selectedOption != null) 1 else 0).toFloat() / lesson.miniChecks.size.coerceAtLeast(1)) * 0.30f
        BeginnerLessonPhase.COMPLETE -> 1.0f
    }

    fun resetLessonForPerfectRetry() {
        phase = BeginnerLessonPhase.SENTENCE_BUILD
        buildIndex = 0
        checkIndex = 0
        selectedOption = null
        streakCount = 0
        mistakesCount = 0
        checkCorrectCount = 0
        completionCommitted = false
        selectedTileIds.clear()
        buildSolved = false
        buildWrongFeedback = false
        buildHintVisible = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BaeumTopBar(
                title = "${bText(lesson.track.shortLabelEn, lesson.track.shortLabelId)} · #${lesson.number}/$trackTotalLessons",
                subtitle = bText(lesson.titleEn, lesson.titleId),
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProgressBarSlim(
                        progress = phaseProgress,
                        color = if (phase == BeginnerLessonPhase.COMPLETE) extended.gold else trackAccent,
                        modifier = Modifier.weight(1f)
                    )
                    if (streakCount >= 2 && phase != BeginnerLessonPhase.COMPLETE) {
                        Row(
                            modifier = Modifier
                                .clip(LessonPillShape)
                                .background(extended.gold.copy(alpha = 0.16f))
                                .border(1.dp, extended.gold.copy(alpha = 0.45f), LessonPillShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = extended.gold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${streakCount}x",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = extended.gold
                            )
                        }
                    }
                }

                // 4-Phase Stepper Ribbon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PhaseStepLabel(
                        text = bText("1. Learn", "1. Belajar"),
                        active = phase == BeginnerLessonPhase.LEARN,
                        accent = primary
                    )
                    PhaseStepLabel(
                        text = bText("2. Build (${lesson.sentenceExercises.size})", "2. Susun (${lesson.sentenceExercises.size})"),
                        active = phase == BeginnerLessonPhase.SENTENCE_BUILD,
                        accent = trackAccent
                    )
                    PhaseStepLabel(
                        text = bText("3. Check (${lesson.miniChecks.size})", "3. Cek (${lesson.miniChecks.size})"),
                        active = phase == BeginnerLessonPhase.MINI_CHECK,
                        accent = extended.mint
                    )
                    PhaseStepLabel(
                        text = bText("4. ★★★", "4. ★★★"),
                        active = phase == BeginnerLessonPhase.COMPLETE,
                        accent = extended.gold
                    )
                }

                AnimatedContent(
                    targetState = phase,
                    transitionSpec = {
                        BaeumMotion.directionalContentTransform(
                            forward = true,
                            reducedMotion = extended.reducedMotion,
                            durationMs = 260
                        )
                    },
                    label = "guided_lesson_phase"
                ) { activePhase ->
                    when (activePhase) {
                        // ==================== PHASE 1: LEARN ====================
                        BeginnerLessonPhase.LEARN -> {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                BaeumGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    style = BaeumGlassStyle.HERO,
                                    accentGlowColor = trackAccent
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(LessonEmblemShape)
                                                .background(trackAccent.copy(alpha = 0.18f))
                                                .border(1.dp, trackAccent.copy(alpha = 0.5f), LessonEmblemShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lesson.emblemKo,
                                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = trackAccent
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bText(lesson.titleEn, lesson.titleId),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = bText(lesson.goalEn, lesson.goalId),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = bText(lesson.overviewEn, lesson.overviewId),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(LessonOptionShape)
                                            .background(extended.gold.copy(alpha = 0.12f))
                                            .border(1.dp, extended.gold.copy(alpha = 0.42f), LessonOptionShape)
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            tint = extended.gold,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(18.dp)
                                        )
                                        Text(
                                            text = bText(lesson.keyRuleEn, lesson.keyRuleId),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = bText("Tap card for Korean audio", "Ketuk kartu untuk audio Korea"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val policyBadge = when (romPolicy) {
                                        RomanizationVisibility.FULL -> bText("Romanization: Full", "Romanisasi: Penuh")
                                        RomanizationVisibility.TAP_TO_PEEK -> bText("Auto-Fade: Tap to peek", "Auto-Fade: Ketuk intip")
                                        RomanizationVisibility.EXAM_HIDDEN -> bText("TOPIK II: Exam Mode", "TOPIK II: Mode Ujian")
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(LessonPillShape)
                                            .background(trackAccent.copy(alpha = 0.12f))
                                            .border(1.dp, trackAccent.copy(alpha = 0.35f), LessonPillShape)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = policyBadge,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = trackAccent
                                        )
                                    }
                                }

                                lesson.studyCards.forEachIndexed { idx, card ->
                                    val showRom = romPolicy == RomanizationVisibility.FULL || idx in peekedCardIndices
                                    SeoulCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("beginner_study_card_$idx"),
                                        onClick = { onSpeakKorean(card.audioTextKo) }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = korean(card.hangul),
                                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (showRom) {
                                                        Text(
                                                            text = card.romanization,
                                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                            color = trackAccent
                                                        )
                                                    } else {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(LessonPillShape)
                                                                .background(trackAccent.copy(alpha = 0.12f))
                                                                .border(1.dp, trackAccent.copy(alpha = 0.32f), LessonPillShape)
                                                                .tactileClickable(pressedScale = 0.94f) {
                                                                    peekedCardIndices.add(idx)
                                                                }
                                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                                        ) {
                                                            Text(
                                                                text = bText("Peek reading", "Intip bacaan"),
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                ),
                                                                color = trackAccent
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = bText(card.meaningEn, card.meaningId),
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = extended.mint
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = bText(card.tipEn, card.tipId),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .background(trackAccent.copy(alpha = 0.14f))
                                                    .border(1.dp, trackAccent.copy(alpha = 0.35f), CircleShape)
                                                    .tactileClickable(pressedScale = 0.90f) { onSpeakKorean(card.audioTextKo) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = bText("Listen", "Dengar"),
                                                    tint = trackAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                BaeumPrimaryButton(
                                    text = if (lesson.sentenceExercises.isNotEmpty()) {
                                        bText(
                                            "Practice Building Sentences (${lesson.sentenceExercises.size}) →",
                                            "Latihan Menyusun Kalimat (${lesson.sentenceExercises.size}) →"
                                        )
                                    } else {
                                        bText("Start Quick Check →", "Mulai Cek Cepat →")
                                    },
                                    onClick = {
                                        buildIndex = 0
                                        checkIndex = 0
                                        selectedOption = null
                                        streakCount = 0
                                        mistakesCount = 0
                                        checkCorrectCount = 0
                                        selectedTileIds.clear()
                                        buildSolved = false
                                        buildWrongFeedback = false
                                        buildHintVisible = false
                                        phase = if (lesson.sentenceExercises.isNotEmpty()) {
                                            BeginnerLessonPhase.SENTENCE_BUILD
                                        } else {
                                            BeginnerLessonPhase.MINI_CHECK
                                        }
                                    },
                                    testTag = "beginner_lesson_start_build"
                                )
                            }
                        }

                        // ==================== PHASE 2: INTERACTIVE SENTENCE BUILDER ====================
                        BeginnerLessonPhase.SENTENCE_BUILD -> {
                            val exercise = activeExercise ?: lesson.sentenceExercises.first()
                            val isAudioFirst = remember(lesson.id, buildIndex) {
                                BeginnerSyllabusCatalog.isAudioFirstExercise(lesson, buildIndex)
                            }
                            LaunchedEffect(lesson.id, buildIndex, isAudioFirst) {
                                if (isAudioFirst) {
                                    onSpeakKorean(exercise.fullSentenceKo)
                                }
                            }
                            val assembledTokens = selectedTileIds.mapNotNull { id ->
                                shuffledBank.firstOrNull { it.first == id }?.second
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                BaeumGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .gentleShake(wrongShakeSeq)
                                        .testTag("sentence_builder_card"),
                                    style = BaeumGlassStyle.HERO,
                                    accentGlowColor = if (buildSolved) extended.mint else trackAccent,
                                    borderColor = when {
                                        buildSolved -> extended.mint.copy(alpha = 0.7f)
                                        buildWrongFeedback -> extended.cherryPink.copy(alpha = 0.6f)
                                        else -> Color.Unspecified
                                    },
                                    contentPadding = PaddingValues(20.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isAudioFirst) {
                                                bText(
                                                    "🎧 LISTEN & BUILD ${buildIndex + 1} / ${lesson.sentenceExercises.size}",
                                                    "🎧 DENGAR & SUSUN ${buildIndex + 1} / ${lesson.sentenceExercises.size}"
                                                )
                                            } else {
                                                bText(
                                                    "SENTENCE BUILDER ${buildIndex + 1} / ${lesson.sentenceExercises.size}",
                                                    "SUSUN KALIMAT ${buildIndex + 1} / ${lesson.sentenceExercises.size}"
                                                )
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.2.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = if (buildSolved) extended.mint else trackAccent
                                        )
                                        // Gentle Hint Toggle Button
                                        Box(
                                            modifier = Modifier
                                                .clip(LessonPillShape)
                                                .background(extended.gold.copy(alpha = 0.14f))
                                                .border(1.dp, extended.gold.copy(alpha = 0.36f), LessonPillShape)
                                                .tactileClickable(pressedScale = 0.94f) {
                                                    buildHintVisible = !buildHintVisible
                                                }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lightbulb,
                                                    contentDescription = null,
                                                    tint = extended.gold,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = bText("Hint", "Petunjuk"),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = extended.gold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    if (isAudioFirst && !buildSolved) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(LessonOptionShape)
                                                .background(trackAccent.copy(alpha = 0.14f))
                                                .border(1.dp, trackAccent.copy(alpha = 0.45f), LessonOptionShape)
                                                .tactileClickable(pressedScale = 0.96f) {
                                                    onSpeakKorean(exercise.fullSentenceKo)
                                                }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(trackAccent.copy(alpha = 0.24f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = bText("Play sentence", "Putar kalimat"),
                                                    tint = trackAccent,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = bText("Tap to hear Korean sentence", "Ketuk untuk mendengar kalimat Korea"),
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (audioPromptRevealed) {
                                                        bText(exercise.promptEn, exercise.promptId)
                                                    } else {
                                                        bText("Build what you hear — or tap 'Show meaning' below", "Susun sesuai suara — atau ketuk 'Lihat arti' di bawah")
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (!audioPromptRevealed) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            IconLabel(
                                                icon = Icons.Filled.Visibility,
                                                text = bText("Show meaning cue", "Lihat arti petunjuk"),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = trackAccent,
                                                modifier = Modifier
                                                    .clip(LessonPillShape)
                                                    .tactileClickable(pressedScale = 0.94f) {
                                                        audioPromptRevealed = true
                                                    }
                                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = bText(exercise.promptEn, exercise.promptId),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Answer Assembly Tray (tap placed tile to remove it)
                                    val trayBgColor by animateColorAsState(
                                        targetValue = if (buildSolved) extended.mint.copy(alpha = 0.14f) else extended.elevatedSurface.copy(alpha = 0.72f),
                                        animationSpec = tween(if (extended.reducedMotion) 0 else 240),
                                        label = "sentence_tray_bg"
                                    )
                                    val trayBorderColor by animateColorAsState(
                                        targetValue = when {
                                            buildSolved -> extended.mint
                                            buildWrongFeedback -> extended.cherryPink
                                            assembledTokens.isNotEmpty() -> trackAccent.copy(alpha = 0.55f)
                                            else -> extended.glassHighlightBorder
                                        },
                                        animationSpec = tween(if (extended.reducedMotion) 0 else 220),
                                        label = "sentence_tray_border"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 76.dp)
                                            .animateContentSize(
                                                animationSpec = if (extended.reducedMotion) tween(0) else BaeumMotion.sizeSpring()
                                            )
                                            .clip(LessonOptionShape)
                                            .background(trayBgColor)
                                            .border(
                                                width = 1.2.dp,
                                                color = trayBorderColor,
                                                shape = LessonOptionShape
                                            )
                                            .padding(12.dp),
                                        contentAlignment = if (assembledTokens.isEmpty()) Alignment.Center else Alignment.CenterStart
                                    ) {
                                        if (assembledTokens.isEmpty()) {
                                            Text(
                                                text = bText(
                                                    "Tap tiles below in Korean order...",
                                                    "Ketuk balok kata di bawah sesuai urutan Korea..."
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        } else {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                selectedTileIds.forEach { tileId ->
                                                    val token = shuffledBank.firstOrNull { it.first == tileId }?.second.orEmpty()
                                                    val chipInteraction = remember(tileId) { MutableInteractionSource() }
                                                    val popScale = remember(tileId) {
                                                        Animatable(if (extended.reducedMotion) 1f else 0.78f)
                                                    }
                                                    LaunchedEffect(tileId) {
                                                        if (!extended.reducedMotion) {
                                                            popScale.animateTo(1f, BaeumMotion.playfulSpring())
                                                        }
                                                    }
                                                    val chipBg by animateColorAsState(
                                                        targetValue = if (buildSolved) extended.mint.copy(alpha = 0.24f) else trackAccent.copy(alpha = 0.20f),
                                                        animationSpec = tween(if (extended.reducedMotion) 0 else 220),
                                                        label = "placed_chip_bg_$tileId"
                                                    )
                                                    val chipBorder by animateColorAsState(
                                                        targetValue = if (buildSolved) extended.mint else trackAccent,
                                                        animationSpec = tween(if (extended.reducedMotion) 0 else 220),
                                                        label = "placed_chip_border_$tileId"
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .defaultMinSize(minHeight = 46.dp)
                                                            .graphicsLayer {
                                                                val s = popScale.value
                                                                scaleX = s
                                                                scaleY = s
                                                            }
                                                            .tactilePressScale(
                                                                interactionSource = chipInteraction,
                                                                enabled = !buildSolved,
                                                                pressedScale = 0.92f
                                                            )
                                                            .clip(TileChipShape)
                                                            .background(chipBg)
                                                            .border(1.2.dp, chipBorder, TileChipShape)
                                                            .tactileBindClick(
                                                                interactionSource = chipInteraction,
                                                                enabled = !buildSolved
                                                            ) {
                                                                selectedTileIds.remove(tileId)
                                                                buildWrongFeedback = false
                                                            }
                                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Text(
                                                                text = token,
                                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            if (!buildSolved) {
                                                                Icon(
                                                                    imageVector = Icons.Filled.Close,
                                                                    contentDescription = bText("Remove", "Hapus"),
                                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Optional Hint Callout (silky unfurl enter/exit)
                                    AnimatedVisibility(
                                        visible = buildHintVisible || buildWrongFeedback,
                                        enter = BaeumMotion.silkExpandEnter(extended.reducedMotion),
                                        exit = BaeumMotion.silkCollapseExit(extended.reducedMotion)
                                    ) {
                                        Column {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(LessonPillShape)
                                                    .background(
                                                        if (buildWrongFeedback) extended.cherryPink.copy(alpha = 0.12f)
                                                        else extended.gold.copy(alpha = 0.12f)
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (buildWrongFeedback) extended.cherryPink.copy(alpha = 0.42f)
                                                        else extended.gold.copy(alpha = 0.36f),
                                                        LessonPillShape
                                                    )
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lightbulb,
                                                    contentDescription = null,
                                                    tint = if (buildWrongFeedback) extended.cherryPink else extended.gold,
                                                    modifier = Modifier
                                                        .padding(top = 1.dp)
                                                        .size(16.dp)
                                                )
                                                Column {
                                                    if (buildWrongFeedback) {
                                                        Text(
                                                            text = bText(
                                                                "Almost there! Tap any tile above to adjust the order.",
                                                                "Hampir benar! Ketuk balok di atas untuk ubah urutannya."
                                                            ),
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = extended.cherryPink
                                                        )
                                                    }
                                                    Text(
                                                        text = bText(exercise.hintEn, exercise.hintId),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Solved Celebration Audio Bar (silky unfurl)
                                    AnimatedVisibility(
                                        visible = buildSolved,
                                        enter = BaeumMotion.silkExpandEnter(extended.reducedMotion),
                                        exit = BaeumMotion.silkCollapseExit(extended.reducedMotion)
                                    ) {
                                        Column {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(LessonPillShape)
                                                    .background(extended.mint.copy(alpha = 0.14f))
                                                    .border(1.dp, extended.mint.copy(alpha = 0.45f), LessonPillShape)
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = bText("Perfect Korean!", "Kalimat Korea Tepat!"),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = extended.mint
                                                    )
                                                    Text(
                                                        text = korean(exercise.fullSentenceKo),
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = exercise.romanization,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                val audioInteraction = remember { MutableInteractionSource() }
                                                Box(
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .tactilePressScale(interactionSource = audioInteraction, pressedScale = 0.88f)
                                                        .clip(CircleShape)
                                                        .background(extended.mint.copy(alpha = 0.20f))
                                                        .border(1.dp, extended.mint.copy(alpha = 0.5f), CircleShape)
                                                        .tactileBindClick(interactionSource = audioInteraction) {
                                                            onSpeakKorean(exercise.fullSentenceKo)
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                        contentDescription = bText("Hear sentence", "Dengar kalimat"),
                                                        tint = extended.mint,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Shuffled Word / Syllable Tile Bank
                                if (!buildSolved) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = bText("Word & Syllable Bank", "Pilihan Balok Kata"),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (selectedTileIds.isNotEmpty()) {
                                                Row(
                                                    modifier = Modifier
                                                        .clip(LessonPillShape)
                                                        .tactileClickable(pressedScale = 0.94f) {
                                                            selectedTileIds.clear()
                                                            buildWrongFeedback = false
                                                        }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Refresh,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = bText("Reset", "Ulang"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }

                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            shuffledBank.forEach { (tileId, token) ->
                                                val isUsed = tileId in selectedTileIds
                                                val tileInteraction = remember(tileId) { MutableInteractionSource() }
                                                val usedProgressState = animateFloatAsState(
                                                    targetValue = if (isUsed) 1f else 0f,
                                                    animationSpec = if (extended.reducedMotion) tween(0) else BaeumMotion.silkSpring(),
                                                    label = "bank_tile_used_$tileId"
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .defaultMinSize(minWidth = 60.dp, minHeight = 50.dp)
                                                        .graphicsLayer {
                                                            val u = usedProgressState.value
                                                            val s = 1f - (0.07f * u)
                                                            scaleX = s
                                                            scaleY = s
                                                            alpha = 1f - (0.68f * u)
                                                        }
                                                        .tactilePressScale(
                                                            interactionSource = tileInteraction,
                                                            enabled = !isUsed,
                                                            pressedScale = 0.92f
                                                        )
                                                        .clip(TileChipShape)
                                                        .background(extended.elevatedSurface.copy(alpha = 0.85f))
                                                        .border(
                                                            width = 1.2.dp,
                                                            color = if (isUsed) extended.glassHighlightBorder.copy(alpha = 0.35f)
                                                            else trackAccent.copy(alpha = 0.55f),
                                                            shape = TileChipShape
                                                        )
                                                        .tactileBindClick(
                                                            interactionSource = tileInteraction,
                                                            enabled = !isUsed
                                                        ) {
                                                            selectedTileIds.add(tileId)
                                                            buildWrongFeedback = false
                                                        }
                                                        .testTag("sentence_tile_$tileId")
                                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = token,
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    BaeumPrimaryButton(
                                        text = bText("Check Sentence", "Periksa Susunan"),
                                        enabled = assembledTokens.isNotEmpty(),
                                        onClick = {
                                            if (assembledTokens == exercise.targetTokens) {
                                                buildSolved = true
                                                buildWrongFeedback = false
                                                streakCount += 1
                                                onCheckSound(true, streakCount)
                                                onSpeakKorean(exercise.fullSentenceKo)
                                            } else {
                                                buildWrongFeedback = true
                                                buildHintVisible = true
                                                mistakesCount += 1
                                                streakCount = 0
                                                wrongShakeSeq += 1
                                                onCheckSound(false, 0)
                                                onMistakeRecorded(BeginnerSyllabusCatalog.mistakeKeyForBuild(lesson.id, buildIndex))
                                            }
                                        },
                                        testTag = "sentence_builder_check_btn"
                                    )
                                } else {
                                    BaeumPrimaryButton(
                                        text = if (buildIndex + 1 < lesson.sentenceExercises.size) {
                                            bText("Next Sentence Challenge →", "Susun Kalimat Berikutnya →")
                                        } else {
                                            bText("Continue to 3-Question Check →", "Lanjut ke Cek Cepat 3 Soal →")
                                        },
                                        onClick = {
                                            if (buildIndex + 1 < lesson.sentenceExercises.size) {
                                                buildIndex += 1
                                            } else {
                                                checkIndex = 0
                                                selectedOption = null
                                                phase = BeginnerLessonPhase.MINI_CHECK
                                            }
                                        },
                                        testTag = "sentence_builder_next_btn"
                                    )
                                }
                            }
                        }

                        // ==================== PHASE 3: 3-QUESTION QUICK CHECK ====================
                        BeginnerLessonPhase.MINI_CHECK -> {
                            val check = lesson.miniChecks[checkIndex.coerceIn(0, lesson.miniChecks.lastIndex)]
                            val isAudioCheck = remember(lesson.id, checkIndex) {
                                BeginnerSyllabusCatalog.isAudioPromptCheck(lesson, checkIndex)
                            }
                            LaunchedEffect(lesson.id, checkIndex, isAudioCheck) {
                                if (isAudioCheck) {
                                    onSpeakKorean(check.speakOnTapKo)
                                }
                            }
                            val isAnswered = selectedOption != null
                            val isCorrect = selectedOption == check.correctOption

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                AnimatedContent(
                                    targetState = checkIndex to check,
                                    transitionSpec = {
                                        BaeumMotion.directionalContentTransform(
                                            forward = true,
                                            reducedMotion = extended.reducedMotion,
                                            durationMs = 240
                                        )
                                    },
                                    label = "beginner_check_q"
                                ) { (qIdx, q) ->
                                    BaeumGlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .gentleShake(wrongShakeSeq),
                                        style = BaeumGlassStyle.HERO,
                                        accentGlowColor = extended.mint,
                                        contentPadding = PaddingValues(22.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (isAudioCheck) {
                                                    bText(
                                                        "🎧 EAR CHECK ${qIdx + 1} / ${lesson.miniChecks.size}",
                                                        "🎧 LATIHAN TELINGA ${qIdx + 1} / ${lesson.miniChecks.size}"
                                                    )
                                                } else {
                                                    bText(
                                                        "QUICK CHECK ${qIdx + 1} / ${lesson.miniChecks.size}",
                                                        "CEK CEPAT ${qIdx + 1} / ${lesson.miniChecks.size}"
                                                    )
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    letterSpacing = 1.4.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = extended.mint
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = bText(q.promptEn, q.promptId),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Text(
                                                text = korean(q.stimulusKo),
                                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .background(extended.mint.copy(alpha = 0.16f))
                                                    .border(1.dp, extended.mint.copy(alpha = 0.45f), CircleShape)
                                                    .tactileClickable(pressedScale = 0.90f) { onSpeakKorean(q.speakOnTapKo) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = bText("Hear audio", "Dengar audio"),
                                                    tint = extended.mint,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    check.options.forEachIndexed { optIdx, option ->
                                        val isPicked = selectedOption == option
                                        val isTrueOpt = option == check.correctOption
                                        val optInteraction = remember(checkIndex, optIdx) { MutableInteractionSource() }
                                        val bgColor by animateColorAsState(
                                            targetValue = when {
                                                isAnswered && isTrueOpt -> extended.mint.copy(alpha = 0.18f)
                                                isAnswered && isPicked && !isTrueOpt -> extended.cherryPink.copy(alpha = 0.16f)
                                                else -> extended.elevatedSurface.copy(alpha = 0.65f)
                                            },
                                            animationSpec = tween(if (extended.reducedMotion) 0 else 220),
                                            label = "check_opt_bg_$optIdx"
                                        )
                                        val borderColor by animateColorAsState(
                                            targetValue = when {
                                                isAnswered && isTrueOpt -> extended.mint
                                                isAnswered && isPicked && !isTrueOpt -> extended.cherryPink
                                                else -> extended.glassHighlightBorder
                                            },
                                            animationSpec = tween(if (extended.reducedMotion) 0 else 220),
                                            label = "check_opt_border_$optIdx"
                                        )

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 54.dp)
                                                .tactilePressScale(
                                                    interactionSource = optInteraction,
                                                    enabled = !isAnswered,
                                                    pressedScale = 0.968f
                                                )
                                                .clip(LessonOptionShape)
                                                .background(bgColor)
                                                .border(1.2.dp, borderColor, LessonOptionShape)
                                                .tactileBindClick(
                                                    interactionSource = optInteraction,
                                                    enabled = !isAnswered
                                                ) {
                                                    selectedOption = option
                                                    val right = option == check.correctOption
                                                    if (right) {
                                                        checkCorrectCount += 1
                                                        streakCount += 1
                                                        onCheckSound(true, streakCount)
                                                    } else {
                                                        mistakesCount += 1
                                                        streakCount = 0
                                                        wrongShakeSeq += 1
                                                        onCheckSound(false, 0)
                                                        onMistakeRecorded(BeginnerSyllabusCatalog.mistakeKeyForCheck(lesson.id, checkIndex))
                                                    }
                                                }
                                                .testTag("beginner_check_opt_$optIdx")
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(
                                    visible = isAnswered,
                                    enter = BaeumMotion.silkExpandEnter(extended.reducedMotion),
                                    exit = BaeumMotion.silkCollapseExit(extended.reducedMotion)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        SeoulCard(
                                            modifier = Modifier.fillMaxWidth(),
                                            borderColor = (if (isCorrect) extended.mint else extended.gold).copy(alpha = 0.55f)
                                        ) {
                                            Text(
                                                text = if (isCorrect) {
                                                    bText("Spot on!", "Tepat sekali!")
                                                } else {
                                                    bText("Good try — here's the trick:", "Bagus sudah mencoba — ini rahasianya:")
                                                },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (isCorrect) extended.mint else extended.gold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = bText(check.explanationEn, check.explanationId),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        BaeumPrimaryButton(
                                            text = if (checkIndex + 1 < lesson.miniChecks.size) {
                                                bText("Next Question →", "Soal Berikutnya →")
                                            } else {
                                                bText("Complete Lesson ${lesson.number}", "Selesaikan Pelajaran ${lesson.number}")
                                            },
                                            onClick = {
                                                if (checkIndex + 1 < lesson.miniChecks.size) {
                                                    checkIndex += 1
                                                    selectedOption = null
                                                } else {
                                                    phase = BeginnerLessonPhase.COMPLETE
                                                }
                                            },
                                            testTag = "beginner_check_next_btn"
                                        )
                                    }
                                }
                            }
                        }

                        // ==================== PHASE 4: COMPLETE + ★★★ MASTERY ====================
                        BeginnerLessonPhase.COMPLETE -> {
                            val earnedPerfect = mistakesCount == 0
                            LaunchedEffect(lesson.id, earnedPerfect) {
                                if (!completionCommitted) {
                                    completionCommitted = true
                                    onLessonCompleted(lesson.id, earnedPerfect)
                                }
                            }

                            val earnedXpDisplay = (if (!isAlreadyCompleted) lesson.xpReward else 0) +
                                (if (earnedPerfect && !isAlreadyPerfect) BeginnerSyllabusCatalog.PERFECT_STAR_BONUS_XP else 0)
                            val animEarnedXp by rememberAnimatedInt(
                                targetValue = earnedXpDisplay,
                                durationMs = 680,
                                label = "lesson_complete_xp"
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BaeumGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("beginner_lesson_complete_card"),
                                    style = BaeumGlassStyle.HERO,
                                    accentGlowColor = if (earnedPerfect) extended.gold else extended.mint,
                                    contentPadding = PaddingValues(24.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = extended.gold,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        // Sequential Elastic 3-Star Gold Mastery Seal Reveal (★ → ★★ → ★★★)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            repeat(3) { starIdx ->
                                                val filled = earnedPerfect || starIdx < 2
                                                val starScale = remember(lesson.id, starIdx) {
                                                    Animatable(if (extended.reducedMotion) 1f else 0f)
                                                }
                                                LaunchedEffect(lesson.id, starIdx) {
                                                    if (!extended.reducedMotion) {
                                                        delay(120L + starIdx * 150L)
                                                        starScale.animateTo(1f, BaeumMotion.playfulSpring())
                                                    }
                                                }
                                                Icon(
                                                    imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                    contentDescription = null,
                                                    tint = if (filled) extended.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .graphicsLayer {
                                                            val s = starScale.value
                                                            scaleX = s
                                                            scaleY = s
                                                            rotationZ = (1f - s) * -22f
                                                        }
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = if (earnedPerfect) {
                                                bText("3-Star Perfect Mastery! ★★★", "Sempurna 3 Bintang! ★★★")
                                            } else {
                                                bText("Lesson ${lesson.number} Complete!", "Pelajaran ${lesson.number} Selesai!")
                                            },
                                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = bText(
                                                "Quick Check: $checkCorrectCount/${lesson.miniChecks.size} · Sentence Builder: ${lesson.sentenceExercises.size}/${lesson.sentenceExercises.size}",
                                                "Cek Cepat: $checkCorrectCount/${lesson.miniChecks.size} · Susun Kalimat: ${lesson.sentenceExercises.size}/${lesson.sentenceExercises.size}"
                                            ),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = extended.mint,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = when {
                                                earnedXpDisplay > 0 -> bText(
                                                    "+$animEarnedXp Atelier XP earned!",
                                                    "+$animEarnedXp XP Atelier diraih!"
                                                )
                                                earnedPerfect -> bText(
                                                    "Gold ★★★ mastery verified — flawless Korean!",
                                                    "Stempel emas ★★★ terjaga — bahasa Koreamu mulus!"
                                                )
                                                else -> bText(
                                                    "Replay with 0 mistakes anytime to unlock Gold ★★★ (+25 XP)!",
                                                    "Ulangi tanpa salah kapan saja untuk membuka Emas ★★★ (+25 XP)!"
                                                )
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                if (nextLesson != null) {
                                    BaeumPrimaryButton(
                                        text = bText(
                                            "Next: Lesson ${nextLesson.number} · ${nextLesson.titleEn}",
                                            "Lanjut: Pelajaran ${nextLesson.number} · ${nextLesson.titleId}"
                                        ),
                                        onClick = { onOpenNextLesson(nextLesson.id) },
                                        testTag = "beginner_lesson_next_lesson_btn"
                                    )
                                } else if (nextTrack != null) {
                                    BaeumPrimaryButton(
                                        text = bText(
                                            "Track Complete! Start ${nextTrack.shortLabelEn} Syllabus →",
                                            "Silabus Lulus! Masuk ke ${nextTrack.shortLabelId} →"
                                        ),
                                        onClick = { onOpenNextTrack(nextTrack) },
                                        testTag = "beginner_lesson_next_track_btn"
                                    )
                                }

                                if (!earnedPerfect && !isAlreadyPerfect) {
                                    BaeumSecondaryButton(
                                        text = bText("Retry for Gold ★★★ (+25 XP)", "Coba Ulang untuk Emas ★★★ (+25 XP)"),
                                        onClick = { resetLessonForPerfectRetry() },
                                        testTag = "beginner_lesson_retry_perfect_btn"
                                    )
                                }

                                BaeumSecondaryButton(
                                    text = bText(lesson.practiceLabelEn, lesson.practiceLabelId),
                                    onClick = { onOpenPracticeAction(lesson.practiceAction) },
                                    testTag = "beginner_lesson_practice_action_btn"
                                )

                                BaeumSecondaryButton(
                                    text = bText("Back to Syllabus Roadmap", "Kembali ke Peta Silabus"),
                                    onClick = onBack,
                                    testTag = "beginner_lesson_back_roadmap_btn"
                                )
                            }
                        }
                    }
                }
            }
        }

        LuxuryConfettiOverlay(
            triggerKey = if (phase == BeginnerLessonPhase.COMPLETE) 1 else 0
        )
    }
}
