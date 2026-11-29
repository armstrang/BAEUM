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

// Part 4 of ExamScreens.kt, split to keep files reviewable.

// ==================== SCREEN 22 — OFFICIAL-STYLE EXAM REPORT & REVIEW ====================
@Composable
fun ExamReportScreen(
    report: ExamReport?,
    onBack: () -> Unit,
    onSpeakKorean: (String) -> Unit = {},
    onRetakeExam: (ExamType, ExamSessionMode, ExamPaperLength) -> Unit = { _, _, _ -> }
) {
    if (report == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            BaeumTopBar(title = bText("Exam result", "Hasil ujian"), onBack = onBack)
            Text(bText("No report available.", "Belum ada laporan tersedia."), modifier = Modifier.padding(24.dp))
        }
        return
    }

    var filterMode by remember { mutableStateOf("ALL") } // ALL, INCORRECT, or section name
    var showAnswerReport by remember { mutableStateOf(true) }
    val extended = LocalBaeumColors.current
    val isId = isIndonesian()
    val lang = LocalBaeumLang.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BaeumTopBar(
            title = bText("${report.mode.localizedLabel()} Certificate", "Laporan ${report.mode.localizedLabel()}"),
            subtitle = "${report.examType.title} (${report.examType.badgeKo})",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Official-Style Score Certificate Hero Card (모의 성적표)
            BaeumGlassCard(
                modifier = Modifier.fillMaxWidth(),
                style = BaeumGlassStyle.STANDARD,
                accentGlowColor = MaterialTheme.colorScheme.primary
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = bText("SIMULATED SCORE REPORT • 모의 성적표", "LAPORAN SKOR SIMULASI • 모의 성적표"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = extended.gold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${report.totalScore} / ${report.maxScore}",
                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = bText("Grade ${report.grade.label} • ${report.estimatedLevel}", "Nilai ${report.grade.label} • ${report.estimatedLevel}"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = extended.mint,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bText(
                            "Accuracy ${report.accuracyPercent}% • ${report.avgSecondsPerQuestion}s/q • Practice simulation (Not official)",
                            "Akurasi ${report.accuracyPercent}% • ${report.avgSecondsPerQuestion}d/soal • Simulasi latihan (Bukan resmi)"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (report.cutoffLadder.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            report.cutoffLadder.forEach { band ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (band.achieved) extended.mint.copy(alpha = 0.2f) else extended.elevatedSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (band.achieved) extended.mint else extended.cardBorder
                                    )
                                ) {
                                    Text(
                                        text = if (band.achieved) "✓ ${band.label}" else band.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (band.achieved) extended.mint else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section Breakdown Card
            SeoulCard(modifier = Modifier.fillMaxWidth()) {
                report.sectionScores.forEachIndexed { idx, sec ->
                    val secName = localizeExamSection(sec.sectionName, isId)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (sec.isEstimated) {
                                bText("$secName (Rubric est.)", "$secName (Est. rubrik)")
                            } else {
                                "$secName (${sec.correctCount}/${sec.totalCount})"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${sec.earned}/${sec.max}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    ProgressBarSlim(progress = sec.earned.toFloat() / sec.max.coerceAtLeast(1))
                    if (idx < report.sectionScores.lastIndex) Spacer(modifier = Modifier.height(14.dp))
                }
            }

            if (report.tierBreakdowns.size >= 2) {
                SeoulCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        bText("Difficulty tier performance", "Performa tingkat kesulitan"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    report.tierBreakdowns.forEachIndexed { idx, tier ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tier.tierLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${tier.correct}/${tier.total} (${tier.percent}%)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        ProgressBarSlim(progress = tier.percent / 100f, color = extended.mint)
                        if (idx < report.tierBreakdowns.lastIndex) Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            SeoulCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    bText("Performance analysis", "Analisis performa"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(report.analysisSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (report.recommendations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    report.recommendations.forEach { rec ->
                        Text("• $rec", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }

            val wrongCount = report.questionReviews.count { !it.isCorrect }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BaeumPrimaryButton(
                    text = bText("Review mistakes ($wrongCount)", "Koreksi salah ($wrongCount)"),
                    onClick = {
                        filterMode = "INCORRECT"
                        showAnswerReport = true
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "exam_review_incorrect"
                )
                BaeumSecondaryButton(
                    text = bText("Retake exam", "Ulangi ujian"),
                    onClick = { onRetakeExam(report.examType, report.mode, report.paperLength) },
                    modifier = Modifier.weight(1f),
                    testTag = "exam_retake_button"
                )
            }

            // End-of-Exam Full Corrections, Answer Keys & Explanations (Always visible by default!)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = bText("ANSWER CORRECTIONS & EXPLANATIONS", "KOREKSI JAWABAN BENAR & PEMBAHASAN"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = bText(
                        "Compare your answers with the answer keys, scripts, model answers, and explanations below.",
                        "Bandingkan jawaban Anda dengan kunci jawaban benar, transkrip audio, contoh jawaban, serta pembahasan lengkap di bawah ini."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (showAnswerReport) {
                val sectionKeys = report.sectionScores.map { it.sectionName }.distinct()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = listOf(
                        "ALL" to bText("All (${report.questionReviews.size})", "Semua (${report.questionReviews.size})"),
                        "INCORRECT" to bText("Corrections ($wrongCount)", "Perlu Koreksi ($wrongCount)")
                    ) + sectionKeys.map { sec -> sec to localizeExamSection(sec, isId) }

                    chips.forEach { (key, label) ->
                        val active = filterMode == key
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { filterMode = key },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else extended.elevatedSurface,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else extended.cardBorder)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                val indexedItems = report.questionReviews.mapIndexed { idx, rev -> idx to rev }.filter { (_, rev) ->
                    when (filterMode) {
                        "INCORRECT" -> !rev.isCorrect
                        "ALL" -> true
                        else -> rev.question.section == filterMode
                    }
                }

                if (indexedItems.isEmpty()) {
                    SeoulCard(modifier = Modifier.fillMaxWidth(), borderColor = extended.mint) {
                        Text(
                            bText(
                                "Zero mistakes in this filter! Every question met the target standard.",
                                "Tanpa kesalahan pada filter ini! Semua soal memenuhi standar target."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.mint
                        )
                    }
                } else {
                    indexedItems.forEach { (origIdx, rev) ->
                        val q = rev.question
                        SeoulCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (rev.isCorrect) extended.mint.copy(alpha = 0.6f) else extended.cherryPink.copy(alpha = 0.6f)
                        ) {
                            val secLabel = localizeExamSection(q.section, isId)
                            val numLabel = if (q.writingTaskNumber != null && q.section == "Writing") "${q.writingTaskNumber}번" else "Q${origIdx + 1}"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$numLabel • $secLabel (${q.pointWeight}점) • ${
                                        if (rev.isCorrect) bText("Correct", "Benar") else bText("Needs review", "Perlu ditinjau")
                                    }",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (rev.isCorrect) extended.mint else extended.cherryPink
                                )
                                if (q.audioTranscriptKo != null) {
                                    Surface(
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSpeakKorean(q.audioTranscriptKo) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = bText("Replay", "Putar"),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            if (!q.audioTranscriptKo.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = extended.elevatedSurface
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = bText("LISTENING SCRIPT (듣기 대본)", "TRANSKRIP AUDIO (듣기 대본)"),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = korean(q.audioTranscriptKo),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            if (!q.passageBoxKo.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = buildUnderlinedKoreanText(q.passageBoxKo, q.underlinedText, MaterialTheme.colorScheme.primary),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = buildUnderlinedKoreanText(q.stimulusKo, q.underlinedText, MaterialTheme.colorScheme.primary),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            if (q.isOpenEnded) {
                                Text(
                                    bText(
                                        "Your response: ${rev.openResponseText.orEmpty().ifBlank { "(blank)" }}",
                                        "Jawaban Anda: ${rev.openResponseText.orEmpty().ifBlank { "(kosong)" }}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                rev.rubricScore?.let { rub ->
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = bText(
                                            "Rubric (${rub.totalCharCountWithSpaces}자) • Relevance ${rub.relevanceScore}% • Length ${rub.completenessScore}% • Grammar ${rub.grammarScore}% • Register ${rub.registerScore}%",
                                            "Rubrik (${rub.totalCharCountWithSpaces}자) • Relevansi ${rub.relevanceScore}% • Panjang ${rub.completenessScore}% • Tata bahasa ${rub.grammarScore}% • Ragam ${rub.registerScore}%"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(rub.feedback, style = MaterialTheme.typography.bodySmall, color = extended.gold)
                                }
                                if (!q.modelAnswerKo.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        color = extended.mint.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, extended.mint.copy(alpha = 0.35f))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = bText("MODEL ANSWER (모범 답안)", "CONTOH JAWABAN (모범 답안)"),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = extended.mint
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = korean(q.modelAnswerKo),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            } else {
                                val pickedBadge = rev.selectedOptionIndex?.let { CIRCLED_NUMBERS.getOrElse(it) { "${it + 1}" } } ?: ""
                                val pickedStr = rev.selectedOptionIndex?.let { "$pickedBadge ${q.options.getOrNull(it).orEmpty()}" }
                                    ?: bText("(unanswered)", "(tidak dijawab)")
                                val correctBadge = CIRCLED_NUMBERS.getOrElse(q.correctOptionIndex) { "${q.correctOptionIndex + 1}" }
                                val correctStr = "$correctBadge ${q.options.getOrNull(q.correctOptionIndex).orEmpty()}"
                                Text(
                                    bText("Your answer: $pickedStr", "Jawaban Anda: $pickedStr"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    bText("Correct answer: $correctStr", "Jawaban benar: $correctStr"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = extended.mint
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = q.explanationFor(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun buildUnderlinedKoreanText(
    fullText: String,
    underlinedTarget: String?,
    highlightColor: Color
): AnnotatedString {
    if (underlinedTarget.isNullOrBlank()) return AnnotatedString(fullText)
    val startIdx = fullText.indexOf(underlinedTarget)
    if (startIdx < 0) return AnnotatedString(fullText)
    return buildAnnotatedString {
        append(fullText)
        addStyle(
            style = SpanStyle(
                textDecoration = TextDecoration.Underline,
                fontWeight = FontWeight.Bold,
                color = highlightColor
            ),
            start = startIdx,
            end = startIdx + underlinedTarget.length
        )
    }
}

internal fun formatCountdown(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

internal fun localizeExamSection(section: String, isIndonesian: Boolean): String {
    if (!isIndonesian) return section
    return when (section.lowercase()) {
        "listening" -> "Menyimak"
        "reading" -> "Membaca"
        "writing" -> "Menulis"
        "speaking" -> "Berbicara"
        else -> section
    }
}
