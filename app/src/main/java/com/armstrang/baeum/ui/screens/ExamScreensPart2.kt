package com.armstrang.baeum.ui.screens

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectable
import com.armstrang.baeum.ui.components.korean
import com.armstrang.baeum.ui.theme.HanjiPaperTint
import com.armstrang.baeum.ui.components.TtsUnavailableNotice
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.armstrang.baeum.data.audio.SpeechCaptureState
import com.armstrang.baeum.data.audio.TtsStatus
import com.armstrang.baeum.data.local.ExamAttemptEntity
import com.armstrang.baeum.data.seed.ExamPaperLength
import com.armstrang.baeum.data.seed.ExamQuestion
import com.armstrang.baeum.data.seed.ExamType
import com.armstrang.baeum.domain.exam.ActiveExamSession
import com.armstrang.baeum.domain.exam.ExamEngine
import com.armstrang.baeum.domain.exam.ExamReport
import com.armstrang.baeum.domain.exam.ExamSessionMode
import com.armstrang.baeum.ui.components.BaeumBrandHeader
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumPrimaryButton
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.BaeumTopBar
import com.armstrang.baeum.ui.components.ProgressBarSlim
import com.armstrang.baeum.ui.components.SeoulCard
import com.armstrang.baeum.ui.theme.BaeumMotion
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.LocalBaeumLang
import com.armstrang.baeum.ui.theme.StaggeredEntrance
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.isIndonesian
import com.armstrang.baeum.ui.theme.localizedLabel
import com.armstrang.baeum.ui.theme.localizedSubtitle
import com.armstrang.baeum.ui.theme.tactileClickable
import kotlinx.coroutines.delay
import java.util.Locale

// Part 2 of ExamScreens.kt, split to keep files reviewable.

// ==================== SCREEN 21 — ACTIVE EXAMINATION (OFFICIAL TOPIK PAPER + OMR) ====================
@Composable
fun ActiveExamScreen(
    session: ActiveExamSession?,
    ttsStatus: TtsStatus,
    speechCaptureState: SpeechCaptureState,
    onAbandonExam: () -> Unit,
    onPlayExamAudio: (String) -> Unit,
    onStopExamAudio: () -> Unit,
    onStartVoiceAnswer: () -> Unit,
    onStopVoiceAnswer: () -> Unit,
    onSelectOption: (String, Int) -> Unit,
    onToggleEliminateOption: (String, Int) -> Unit,
    onOpenResponseChange: (String, String) -> Unit,
    onDualBlankResponseChange: (String, String, String) -> Unit,
    onToggleFlag: (String) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onEnterPeriodTransition: () -> Unit,
    onStartNextPeriod: () -> Unit,
    onSubmitExam: () -> Unit
) {
    DisposableEffect(Unit) {
        onDispose {
            onStopExamAudio()
        }
    }

    if (session == null || session.currentQuestion == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            BaeumTopBar(title = bText("Examination", "Ujian"), onBack = onAbandonExam)
            Text(
                bText("No active examination.", "Tidak ada ujian yang sedang berlangsung."),
                modifier = Modifier.padding(24.dp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        return
    }

    var remainingSec by remember(session.deadlineEpochMs, session.activePeriod) {
        mutableLongStateOf(((session.deadlineEpochMs - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L))
    }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showOmrSheet by remember { mutableStateOf(false) }
    var hasTriggeredAutoSubmit by remember(session.startedAtEpochMs) { mutableStateOf(false) }

    // Speaking per-task phase timer state (Prep -> Speak)
    val q = session.currentQuestion ?: return
    var speakingPhase by remember(q.id) { mutableStateOf("IDLE") } // IDLE, PREP, SPEAK
    var speakingPhaseSec by remember(q.id) { mutableIntStateOf(q.prepSeconds) }

    LaunchedEffect(speakingPhase, q.id) {
        while (speakingPhase == "PREP" || speakingPhase == "SPEAK") {
            if (speakingPhaseSec <= 0) {
                if (speakingPhase == "PREP") {
                    speakingPhase = "SPEAK"
                    speakingPhaseSec = q.speakSeconds.coerceAtLeast(30)
                } else {
                    speakingPhase = "IDLE"
                }
                break
            }
            delay(1000L)
            speakingPhaseSec = (speakingPhaseSec - 1).coerceAtLeast(0)
        }
    }

    // Absolute-clock period countdown survives backgrounding accurately
    LaunchedEffect(session.deadlineEpochMs, session.isSubmitted, session.awaitingPeriodTransition, session.activePeriod) {
        while (!session.isSubmitted && !session.awaitingPeriodTransition) {
            val left = ((session.deadlineEpochMs - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
            remainingSec = left
            if (left == 0L) {
                if (session.hasNextPeriod) {
                    onEnterPeriodTransition()
                } else if (!hasTriggeredAutoSubmit) {
                    hasTriggeredAutoSubmit = true
                    onSubmitExam()
                }
                break
            }
            delay(1000L)
        }
    }

    BackHandler(enabled = !session.isSubmitted) {
        showLeaveDialog = true
    }

    val extended = LocalBaeumColors.current
    val isId = isIndonesian()
    val isMock = session.mode == ExamSessionMode.MOCK

    // TOPIK II Period 1 -> Period 2 Intermission Overlay
    if (session.awaitingPeriodTransition && session.hasNextPeriod) {
        PeriodTransitionScreen(
            session = session,
            onStartNextPeriod = onStartNextPeriod,
            onSubmitEarly = {
                if (!hasTriggeredAutoSubmit) {
                    hasTriggeredAutoSubmit = true
                    onSubmitExam()
                }
            }
        )
        return
    }

    if (showOmrSheet) {
        OmrAnswerSheetDialog(
            session = session,
            onDismiss = { showOmrSheet = false },
            onJump = { idx ->
                showOmrSheet = false
                onJumpToQuestion(idx)
            },
            onTriggerFinish = {
                showOmrSheet = false
                if (session.hasNextPeriod) onEnterPeriodTransition() else showSubmitDialog = true
            }
        )
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text(bText("Leave active exam?", "Keluar dari ujian aktif?")) },
            text = {
                Text(
                    bText(
                        "You have answered ${session.answeredCount} of ${session.questions.size} questions. You can submit for grading now or exit without saving.",
                        "Anda telah menjawab ${session.answeredCount} dari ${session.questions.size} soal. Anda dapat mengumpulkan untuk dinilai sekarang atau keluar tanpa menyimpan."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLeaveDialog = false
                    if (!hasTriggeredAutoSubmit) {
                        hasTriggeredAutoSubmit = true
                        onSubmitExam()
                    }
                }) { Text(bText("Submit & grade", "Kumpulkan & nilai")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showLeaveDialog = false
                    onAbandonExam()
                }) { Text(bText("Exit without saving", "Keluar tanpa menyimpan")) }
            }
        )
    }

    if (showSubmitDialog) {
        val unansweredCount = session.questions.size - session.answeredCount
        val flaggedCount = session.flaggedQuestionIds.size
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text(bText("Submit ${session.examType.title} OMR?", "Kumpulkan OMR ${session.examType.title}?")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        bText(
                            "Answered: ${session.answeredCount} / ${session.questions.size} questions",
                            "Terjawab: ${session.answeredCount} / ${session.questions.size} soal"
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    if (unansweredCount > 0) {
                        Text(
                            bText(
                                "⚠ $unansweredCount unanswered question(s) remain blank on your OMR sheet.",
                                "⚠ Masih ada $unansweredCount soal kosong pada lembar OMR Anda."
                            ),
                            color = extended.cherryPink,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (flaggedCount > 0) {
                        Text(
                            bText(
                                "⚑ $flaggedCount flagged question(s) marked for review.",
                                "⚑ Ada $flaggedCount soal bertanda bendera untuk ditinjau."
                            ),
                            color = extended.gold,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSubmitDialog = false
                    if (!hasTriggeredAutoSubmit) {
                        hasTriggeredAutoSubmit = true
                        onSubmitExam()
                    }
                }) { Text(bText("Submit exam", "Kumpulkan ujian")) }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) { Text(bText("Review OMR", "Tinjau lagi")) }
            }
        )
    }

    val timerText = formatCountdown(remainingSec)
    val isFlagged = q.id in session.flaggedQuestionIds
    val localizedSection = localizeExamSection(q.section, isId)
    val periodBadge = if (session.totalPeriods > 1 && isMock) {
        if (session.activePeriod == 1) bText("Period 1 (1교시)", "Sesi 1 (1교시)")
        else bText("Period 2 (2교시)", "Sesi 2 (2교시)")
    } else {
        session.mode.localizedLabel()
    }

    val isTtsSpeakingThis = ttsStatus is TtsStatus.Speaking && ttsStatus.text == q.audioTranscriptKo
    val remainingAudio = session.remainingAudioPlays(q)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BaeumTopBar(
            title = session.examType.title,
            subtitle = "$periodBadge • $localizedSection",
            onBack = { showLeaveDialog = true },
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showOmrSheet = true }
                            .testTag("exam_omr_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridView,
                                contentDescription = "OMR",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "OMR ${session.activePeriodAnsweredCount}/${session.activePeriodIndices.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    IconButton(
                        onClick = { onToggleFlag(q.id) },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                            contentDescription = bText("Flag question", "Tandai soal"),
                            tint = if (isFlagged) extended.gold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Exam Header Ribbon: Question Number + Weight + Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f))
                    ) {
                        Text(
                            text = if (q.writingTaskNumber != null && q.section == "Writing") {
                                "${q.writingTaskNumber}번"
                            } else {
                                "${session.currentIndex + 1} / ${session.questions.size}"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extended.gold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, extended.gold.copy(alpha = 0.36f))
                    ) {
                        Text(
                            text = "${q.pointWeight}점",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = extended.gold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (q.questionTypeKo.isNotBlank()) {
                        Text(
                            text = q.questionTypeKo,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (remainingSec < 300) extended.cherryPink.copy(alpha = 0.18f) else extended.elevatedSurface,
                    border = BorderStroke(1.dp, if (remainingSec < 300) extended.cherryPink else extended.cardBorder)
                ) {
                    Text(
                        text = timerText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (remainingSec < 300) extended.cherryPink else extended.gold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            ProgressBarSlim(
                progress = session.activePeriodAnsweredCount.toFloat() / session.activePeriodIndices.size.coerceAtLeast(1),
                color = extended.mint
            )

            // Shared Passage / Group Banner (e.g., [25~26] 묶음 듣기 / 묶음 독해)
            if (!q.sharedGroupLabelKo.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = extended.mint.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, extended.mint.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = q.sharedGroupLabelKo,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = extended.mint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Official Listening Audio Controller Card (when audioTranscriptKo != null)
            if (q.audioTranscriptKo != null) {
                SeoulCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isTtsSpeakingThis) MaterialTheme.colorScheme.primary else extended.cardBorder,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = if (isTtsSpeakingThis) MaterialTheme.colorScheme.primary else extended.mint,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isTtsSpeakingThis) {
                                    bText("Playing Korean audio...", "Memutar audio Korea...")
                                } else {
                                    bText("Korean Listening Audio", "Audio Menyimak Korea")
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        val quotaText = when {
                            remainingAudio == null -> bText("Unlimited", "Tak terbatas")
                            remainingAudio > 0 -> bText(
                                "$remainingAudio/${q.maxAudioPlaysInMock} plays left",
                                "Sisa $remainingAudio/${q.maxAudioPlaysInMock}× putar"
                            )
                            else -> bText("Limit reached", "Batas habis")
                        }
                        val quotaColor = when {
                            remainingAudio == null -> extended.mint
                            remainingAudio > 0 -> extended.gold
                            else -> extended.cherryPink
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = quotaColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, quotaColor.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = quotaText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = quotaColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (ttsStatus is TtsStatus.Unavailable) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TtsUnavailableNotice(status = ttsStatus)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val canPlay = session.canPlayAudio(q)
                    BaeumSecondaryButton(
                        text = when {
                            isTtsSpeakingThis -> bText("Stop Audio", "Hentikan Audio")
                            !canPlay -> bText("Playback Completed (Mock Rule)", "Pemutaran Selesai (Aturan Ujian)")
                            else -> bText(
                                "Play Audio (${if (isMock) "${q.maxAudioPlaysInMock}× max" else "ko-KR"})",
                                "Putar Audio (${if (isMock) "maks ${q.maxAudioPlaysInMock}×" else "ko-KR"})"
                            )
                        },
                        enabled = isTtsSpeakingThis || canPlay,
                        onClick = {
                            if (isTtsSpeakingThis) onStopExamAudio() else onPlayExamAudio(q.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "exam_play_audio"
                    )
                }
            }

            // Official TOPIK Paper Stimulus Card (<보기>, [안내문], <자료>, underlined text) with directional glide
            AnimatedContent(
                targetState = session.currentIndex to q,
                transitionSpec = {
                    BaeumMotion.directionalContentTransform(
                        forward = targetState.first >= initialState.first,
                        reducedMotion = extended.reducedMotion,
                        durationMs = 260
                    )
                },
                label = "exam_question_stimulus"
            ) { (_, activeQ) ->
                SeoulCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = korean(activeQ.instructionKo),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (!activeQ.passageBoxKo.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (extended.isDark) {
                                extended.elevatedSurface.copy(alpha = 0.85f)
                            } else {
                                HanjiPaperTint // subtle Hanji paper tint in Light Mode
                            },
                            border = BorderStroke(1.dp, extended.glassHighlightBorder)
                        ) {
                            Text(
                                text = buildUnderlinedKoreanText(
                                    fullText = activeQ.passageBoxKo,
                                    underlinedTarget = activeQ.underlinedText,
                                    highlightColor = MaterialTheme.colorScheme.primary
                                ),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    lineHeight = 26.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = buildUnderlinedKoreanText(
                            fullText = activeQ.stimulusKo,
                            underlinedTarget = activeQ.underlinedText,
                            highlightColor = MaterialTheme.colorScheme.primary
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Answer Input Area: Open-ended (Writing 51-54 / Speaking 1-6) OR MC (① ② ③ ④ + Elimination)
            if (q.isOpenEnded) {
                val draft = session.openResponses[q.id].orEmpty()

                if (q.section == "Speaking") {
                    // Authentic TOPIK Speaking Prep/Speak Timer + Korean STT Voice Capture
                    SeoulCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = bText(
                                        "Prep ${q.prepSeconds}s • Speak ${q.speakSeconds}s",
                                        "Persiapan ${q.prepSeconds}dtk • Jawab ${q.speakSeconds}dtk"
                                    ),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = extended.gold
                                )
                                Text(
                                    text = when (speakingPhase) {
                                        "PREP" -> bText("Preparing... ${speakingPhaseSec}s left", "Persiapan... sisa ${speakingPhaseSec}dtk")
                                        "SPEAK" -> bText("Speaking phase... ${speakingPhaseSec}s left", "Waktu menjawab... sisa ${speakingPhaseSec}dtk")
                                        else -> bText("Tap timer to simulate IBT-style timing", "Ketuk timer untuk simulasi waktu gaya IBT")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .tactileClickable(pressedScale = 0.94f) {
                                        if (speakingPhase == "IDLE") {
                                            speakingPhase = "PREP"
                                            speakingPhaseSec = q.prepSeconds.coerceAtLeast(15)
                                        } else {
                                            speakingPhase = "IDLE"
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = extended.gold.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, extended.gold.copy(alpha = 0.45f))
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (speakingPhase == "IDLE") bText("Start Timer", "Mulai Timer") else bText("Reset", "Ulang"),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = extended.gold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val isListeningVoice = speechCaptureState is SpeechCaptureState.Listening
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .tactileClickable(pressedScale = 0.97f) {
                                    if (isListeningVoice) onStopVoiceAnswer() else onStartVoiceAnswer()
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isListeningVoice) extended.cherryPink.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, if (isListeningVoice) extended.cherryPink else MaterialTheme.colorScheme.primary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isListeningVoice) Icons.Filled.Stop else Icons.Filled.Mic,
                                    contentDescription = null,
                                    tint = if (isListeningVoice) extended.cherryPink else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isListeningVoice) {
                                        bText("Stop Korean Voice Capture", "Hentikan Rekaman Suara Korea")
                                    } else {
                                        bText("Speak Korean Answer (ko-KR Voice)", "Jawab dengan Suara Korea (ko-KR)")
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isListeningVoice) extended.cherryPink else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        if (speechCaptureState is SpeechCaptureState.Listening && speechCaptureState.partialTranscript.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "🎙 ${speechCaptureState.partialTranscript}",
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.mint
                            )
                        }
                    }
                }

                if (q.dualBlanks) {
                    // Authentic TOPIK II 51번 / 52번 Dual Blank Inputs: (ㄱ) and (ㄴ)
                    val (blankG, blankN) = remember(draft) { ExamEngine.parseDualBlankResponse(draft) }
                    SeoulCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = bText("Write your completion for each blank:", "Tulis pelengkap kalimat untuk masing-masing bagian:"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = blankG,
                            onValueChange = { onDualBlankResponseChange(q.id, it, blankN) },
                            label = { Text("( ㄱ )") },
                            placeholder = { Text(bText("Korean phrase for (ㄱ)...", "Frasa Korea untuk (ㄱ)...")) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exam_open_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = blankN,
                            onValueChange = { onDualBlankResponseChange(q.id, blankG, it) },
                            label = { Text("( ㄴ )") },
                            placeholder = { Text(bText("Korean phrase for (ㄴ)...", "Frasa Korea untuk (ㄴ)...")) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exam_open_input_n")
                        )
                    }
                } else {
                    // Single Open Editor + Official 원고지 Character Counter (for 53번 200~300자, 54번 600~700자, Speaking)
                    val charsWithSpaces = remember(draft) {
                        draft.trim().replace(EXAM_WHITESPACE_REGEX, " ").length.takeIf { draft.isNotBlank() } ?: 0
                    }
                    val hangulOnly = draft.count { it.code in 0xAC00..0xD7A3 }
                    val minC = q.targetMinChars
                    val maxC = q.targetMaxChars

                    if (minC > 0) {
                        val inRange = charsWithSpaces >= minC && (maxC <= 0 || charsWithSpaces <= maxC)
                        val overMax = maxC > 0 && charsWithSpaces > maxC
                        val counterColor = when {
                            overMax -> extended.cherryPink
                            inRange -> extended.mint
                            charsWithSpaces >= (minC * 0.6f) -> extended.gold
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        SeoulCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = bText(
                                        "Char count (incl. spaces): ${charsWithSpaces}자",
                                        "Jumlah huruf (termasuk spasi): ${charsWithSpaces}자"
                                    ),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = counterColor
                                )
                                Text(
                                    text = if (maxC > 0) "${minC}~${maxC}자" else "≥${minC}자",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            ProgressBarSlim(
                                progress = (charsWithSpaces.toFloat() / minC.coerceAtLeast(1)).coerceIn(0f, 1f),
                                color = counterColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = bText(
                                    "Hangul syllables: $hangulOnly • Official TOPIK counts spaces & punctuation (원고지 기준)",
                                    "Suku kata Hangul: $hangulOnly • TOPIK resmi menghitung spasi & tanda baca (standar 원고지)"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draft,
                        onValueChange = { onOpenResponseChange(q.id, it) },
                        placeholder = {
                            Text(
                                if (q.section == "Writing") {
                                    bText("Write your Korean composition in formal written style (-는다/ㄴ다)...", "Tulis karangan Korea dengan gaya tulis formal (-는다/ㄴ다)...")
                                } else {
                                    bText("Speak above or type your Korean response here...", "Bicara dengan mikrofon di atas atau ketik jawaban Korea di sini...")
                                }
                            )
                        },
                        minLines = if (q.writingTaskNumber == 54) 9 else 5,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_open_input")
                    )
                }
            } else {
                // Authentic TOPIK Multiple-Choice Options: Circled ① ② ③ ④ + Strike-through Elimination
                // Strictly neutral selection during exam — grading & corrections are revealed ONLY at the end!
                val chosen = session.selectedOptions[q.id]
                val eliminated = session.eliminatedOptions[q.id].orEmpty()

                q.options.forEachIndexed { idx, opt ->
                    val isSelected = chosen == idx
                    val isEliminated = idx in eliminated

                    val containerBg = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.70f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else extended.cardBorder
                    val circleBg = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                    val circleTextColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = { onSelectOption(q.id, idx) }
                            )
                            .testTag("exam_opt_$idx"),
                        shape = RoundedCornerShape(16.dp),
                        color = containerBg,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(circleBg)
                                    .border(
                                        1.2.dp,
                                        if (circleBg == Color.Transparent) MaterialTheme.colorScheme.outline else circleBg,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = CIRCLED_NUMBERS.getOrElse(idx) { "${idx + 1}" },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = circleTextColor
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    textDecoration = if (isEliminated && !isSelected) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(if (isEliminated && !isSelected) 0.42f else 1f)
                            )
                            IconButton(
                                onClick = { onToggleEliminateOption(q.id, idx) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = bText("Strike out option", "Coret pilihan"),
                                    tint = if (isEliminated) extended.cherryPink else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Sticky Bottom Exam Navigation Dock (Previous / OMR / Next or Period Transition or Submit)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = extended.dockSurface,
            border = BorderStroke(1.dp, extended.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val prevIdx = session.previousAccessibleIndex()
                val nextIdx = session.nextAccessibleIndex()
                BaeumSecondaryButton(
                    text = bText("Previous", "Sebelumnya"),
                    enabled = prevIdx != null,
                    onClick = { if (prevIdx != null) onJumpToQuestion(prevIdx) },
                    modifier = Modifier.weight(1f)
                )
                when {
                    nextIdx != null -> {
                        BaeumPrimaryButton(
                            text = bText("Next", "Berikutnya"),
                            onClick = { onJumpToQuestion(nextIdx) },
                            modifier = Modifier.weight(1f),
                            testTag = "exam_next_button"
                        )
                    }
                    session.hasNextPeriod -> {
                        BaeumPrimaryButton(
                            text = bText("Finish Period 1", "Selesai Sesi 1"),
                            onClick = onEnterPeriodTransition,
                            modifier = Modifier.weight(1f),
                            testTag = "exam_finish_period1_button"
                        )
                    }
                    else -> {
                        BaeumPrimaryButton(
                            text = bText("Submit OMR", "Kumpulkan"),
                            onClick = { showSubmitDialog = true },
                            modifier = Modifier.weight(1f),
                            testTag = "exam_submit_button"
                        )
                    }
                }
            }
        }
    }
}
