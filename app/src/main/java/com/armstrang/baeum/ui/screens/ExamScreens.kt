package com.armstrang.baeum.ui.screens

import com.armstrang.baeum.ui.icons.HanjiIcons
import com.armstrang.baeum.ui.motion.EmptyStateMark
import com.armstrang.baeum.ui.theme.BaeumShapes
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.selection.selectable
import com.armstrang.baeum.ui.components.korean
import com.armstrang.baeum.ui.theme.HanjiPaperTint
import com.armstrang.baeum.ui.components.TtsUnavailableNotice
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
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
import com.armstrang.baeum.ui.components.FitText
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumPrimaryButton
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.BaeumTopBar
import com.armstrang.baeum.ui.components.ProgressBarSlim
import com.armstrang.baeum.ui.components.SeoulCard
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

internal val CIRCLED_NUMBERS = listOf("①", "②", "③", "④", "⑤")

internal val EXAM_WHITESPACE_REGEX = Regex("\\s+")
private val LEADING_NUMBER = Regex("""^\d+""")

// ==================== SCREEN 20 — EXAMINATION CENTER ====================
@Composable
fun ExamCenterScreen(
    attempts: List<ExamAttemptEntity>,
    onOpenSettings: () -> Unit,
    onStartExam: (ExamType, ExamSessionMode, ExamPaperLength) -> Unit,
    recommendedExam: ExamType = ExamType.TOPIK_I
) {
    var showHistory by remember { mutableStateOf(false) }
    var expandedAttemptId by remember { mutableStateOf<Long?>(null) }
    var briefingExamType by remember { mutableStateOf<ExamType?>(null) }
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary
    val isId = isIndonesian()

    briefingExamType?.let { targetType ->
        ExamBriefingDialog(
            examType = targetType,
            onDismiss = { briefingExamType = null },
            onStartMock = { chosenLength ->
                briefingExamType = null
                onStartExam(targetType, ExamSessionMode.MOCK, chosenLength)
            },
            onStartPractice = if (targetType == recommendedExam) null else {
                {
                    briefingExamType = null
                    onStartExam(targetType, ExamSessionMode.PRACTICE, ExamPaperLength.STANDARD)
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StaggeredEntrance(index = 0) {
                BaeumBrandHeader(
                    title = bText("Exam Center", "Pusat Ujian"),
                    subtitle = bText(
                        "TOPIK-style exam practice",
                        "Latihan ujian bergaya TOPIK"
                    ),
                    onSettingsClick = onOpenSettings
                )
            }

            val ordered = remember(recommendedExam) { listOf(recommendedExam) + ExamType.entries.filter { it != recommendedExam } }
            fun accentFor(t: ExamType) = when (ExamType.entries.indexOf(t) % 3) {
                0 -> primary
                1 -> extended.mint
                else -> extended.gold
            }
            fun bestFor(t: ExamType) = attempts.filter { it.examType == t.name }.maxByOrNull { it.totalScore }
            StaggeredEntrance(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamSectionLabel(bText("RECOMMENDED FOR YOU", "DIREKOMENDASIKAN UNTUKMU"), MaterialTheme.colorScheme.primary)
                    ExamTypeCard(
                        examType = recommendedExam,
                        accent = accentFor(recommendedExam),
                        bestAttempt = bestFor(recommendedExam),
                        recommended = true,
                        onStartExam = onStartExam,
                        onOpenBriefing = { briefingExamType = it }
                    )
                }
            }
            StaggeredEntrance(index = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamSectionLabel(bText("OTHER EXAMS", "UJIAN LAINNYA"), MaterialTheme.colorScheme.onSurfaceVariant)
                    ordered.drop(1).forEach { t ->
                        ExamCompactCard(
                            examType = t,
                            accent = accentFor(t),
                            bestAttempt = bestFor(t),
                            onOpen = { briefingExamType = t }
                        )
                    }
                }
            }

            StaggeredEntrance(index = 3) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExamSectionLabel(bText("RECENT ATTEMPTS", "PERCOBAAN TERAKHIR"), MaterialTheme.colorScheme.onSurfaceVariant)
                        if (attempts.size > 3) {
                            TextButton(
                                onClick = { showHistory = !showHistory },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("exam_history_toggle")
                            ) {
                                Text(
                                    text = if (showHistory) bText("Show less", "Ringkas") else bText("See all (${attempts.size})", "Lihat semua (${attempts.size})"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    if (attempts.isEmpty()) {
                        SeoulCard(modifier = Modifier.fillMaxWidth().testTag("exam_history_empty")) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EmptyStateMark(icon = HanjiIcons.Exam, accent = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    bText(
                                        "No attempts yet. Your scores and section breakdowns will appear here after your first Practice or Mock exam.",
                                        "Belum ada percobaan. Skor dan rincian per bagian akan muncul di sini setelah Latihan atau Simulasi pertamamu."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        val visible = if (showHistory) attempts else attempts.take(3)
                        visible.forEach { a ->
                            ExamAttemptCard(
                                a = a,
                                isExpanded = expandedAttemptId == a.id,
                                onToggle = { expandedAttemptId = if (expandedAttemptId == a.id) null else a.id }
                            )
                        }
                    }
                }
            }
            Text(
                text = examDisclaimer(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("exam_disclaimer")
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun examDisclaimer(): String = bText(
    "Independent practice. Not affiliated with NIIED or HRD Korea; scores are estimates, not certificates.",
    "Latihan mandiri. Tidak berafiliasi dengan NIIED atau HRD Korea; skor hanya perkiraan, bukan sertifikat."
)

@Composable
private fun ExamType.localizedReferenceNote(): String = if (!isIndonesian()) officialReferenceNote else when (this) {
    ExamType.TOPIK_I -> "Simulasi latihan mandiri bergaya TOPIK I (70 soal, 100 menit, audio diputar 2×)."
    ExamType.TOPIK_II -> "Simulasi latihan mandiri 2 sesi bergaya TOPIK II (Sesi 1 Menyimak + Menulis 51–54, Sesi 2 Membaca). Tulisan dinilai dengan rubrik lokal."
    ExamType.EPS_TOPIK -> "Latihan UBT dunia kerja bergaya EPS-TOPIK (40 soal, 50 menit, Membaca lalu Menyimak)."
    ExamType.TOPIK_SPEAKING -> "Latihan 6 tugas bergaya TOPIK Speaking IBT dengan rekaman suara & penilaian rubrik lokal."
}

/** Short format line for compact cards, e.g. "64 Qs · 150 min". Details live in the briefing. */
@Composable
private fun ExamType.shortFormat(): String {
    val count = LEADING_NUMBER.find(fullQuestionSummaryEn)?.value ?: "?"
    return if (this == ExamType.TOPIK_SPEAKING) {
        bText("$count tasks · $fullDurationMinutes min", "$count tugas · $fullDurationMinutes mnt")
    } else {
        bText("$count questions · $fullDurationMinutes min", "$count soal · $fullDurationMinutes mnt")
    }
}

/** One exam card. The recommended exam gets the screen's only primary button. */
@Composable
internal fun ExamTypeCard(
    examType: ExamType,
    accent: Color,
    bestAttempt: ExamAttemptEntity?,
    recommended: Boolean,
    onStartExam: (ExamType, ExamSessionMode, ExamPaperLength) -> Unit,
    onOpenBriefing: (ExamType) -> Unit,
) {
    val extended = LocalBaeumColors.current
    val isId = isIndonesian()
    BaeumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_card_${examType.name}"),
        style = BaeumGlassStyle.STANDARD,
        accentGlowColor = if (recommended) accent else Color.Transparent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = examType.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = examType.localizedSubtitle(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(BaeumShapes.M)
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.36f), BaeumShapes.M)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = examType.badgeKo,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Official format spec strip
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = BaeumShapes.M,
            color = extended.elevatedSurface.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, extended.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isId) examType.fullQuestionSummaryId else examType.fullQuestionSummaryEn,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bText("Pass ", "Lulus ") + if (isId) examType.passingBandsId else examType.passingBandsEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (bestAttempt != null) bText(
                            "Best ${bestAttempt.totalScore}/${bestAttempt.maxScore}",
                            "Terbaik ${bestAttempt.totalScore}/${bestAttempt.maxScore}"
                        ) else bText("No score yet", "Belum ada skor"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (bestAttempt != null) extended.mint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (recommended) {
                BaeumPrimaryButton(
                    text = bText("Practice", "Latihan"),
                    onClick = { onStartExam(examType, ExamSessionMode.PRACTICE, ExamPaperLength.STANDARD) },
                    modifier = Modifier.weight(1f),
                    testTag = "exam_practice_${examType.name}"
                )
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(BaeumShapes.M)
                        .background(extended.elevatedSurface.copy(alpha = 0.78f))
                        .border(1.dp, extended.glassHighlightBorder, BaeumShapes.M)
                        .tactileClickable(pressedScale = 0.95f) {
                            onStartExam(examType, ExamSessionMode.PRACTICE, ExamPaperLength.STANDARD)
                        }
                        .testTag("exam_practice_${examType.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = bText("Practice", "Latihan"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(BaeumShapes.M)
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent.copy(alpha = 0.24f), accent.copy(alpha = 0.12f))
                        )
                    )
                    .border(1.dp, accent.copy(alpha = 0.52f), BaeumShapes.M)
                    .tactileClickable(pressedScale = 0.95f) {
                        onOpenBriefing(examType)
                    }
                    .testTag("exam_mock_${examType.name}"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = bText("Mock exam", "Simulasi"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamSectionLabel(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = color,
        modifier = Modifier.semantics { heading() }
    )
}

/** Compact, always-visible card for a non-recommended exam: one tap opens the briefing. */
@Composable
internal fun ExamCompactCard(
    examType: ExamType,
    accent: Color,
    bestAttempt: ExamAttemptEntity?,
    onOpen: () -> Unit
) {
    SeoulCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_card_${examType.name}"),
        onClick = onOpen
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(78.dp)
                    .clip(BaeumShapes.M)
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.36f), BaeumShapes.M)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                FitText(
                    text = examType.badgeKo,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = examType.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = examType.shortFormat(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (bestAttempt != null) {
                    Text(
                        text = bText(
                            "Best ${bestAttempt.totalScore}/${bestAttempt.maxScore}",
                            "Terbaik ${bestAttempt.totalScore}/${bestAttempt.maxScore}"
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = LocalBaeumColors.current.mint
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ExamAttemptCard(
    a: ExamAttemptEntity,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    val extended = LocalBaeumColors.current
    val isId = isIndonesian()
    val parsedSections = remember(a.sectionScoresSerialized) {
        a.sectionScoresSerialized.split("||").mapNotNull { row ->
            val p = row.split("::")
            if (p.size == 3) Triple(p[0], p[1].toIntOrNull() ?: 0, p[2].toIntOrNull() ?: 100) else null
        }
    }
    SeoulCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onToggle
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${a.examType.replace('_', ' ')} • ${a.mode}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${a.estimatedLevel} • ${a.dayKey}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${a.totalScore}/${a.maxScore}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = extended.mint
            )
        }
        if (isExpanded) {
            Spacer(modifier = Modifier.height(10.dp))
            val correctCount = (a.totalQuestions - a.wrongCount).coerceAtLeast(0)
            val mins = (a.durationSec / 60).coerceAtLeast(1)
            Text(
                text = bText(
                    "Correct: $correctCount/${a.totalQuestions} • Duration: ${mins} min",
                    "Benar: $correctCount/${a.totalQuestions} • Durasi: ${mins} menit"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (parsedSections.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                parsedSections.forEach { (secName, earned, max) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            localizeExamSection(secName, isId),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "$earned/$max",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    ProgressBarSlim(progress = earned.toFloat() / max.coerceAtLeast(1))
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
            if (a.analysisSummary.isNotBlank()) {
                Text(
                    text = a.analysisSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

}

// ==================== PRE-EXAM OFFICIAL TOPIK BRIEFING DIALOG ====================
@Composable
internal fun ExamBriefingDialog(
    examType: ExamType,
    onDismiss: () -> Unit,
    onStartMock: (ExamPaperLength) -> Unit,
    onStartPractice: (() -> Unit)? = null
) {
    var selectedLength by remember { mutableStateOf(ExamPaperLength.STANDARD) }
    val extended = LocalBaeumColors.current
    val isId = isIndonesian()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 18.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            shape = BaeumShapes.XL,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extended.glassHighlightBorder)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bText("EXAMINATION BRIEFING", "PANDUAN SIMULASI"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extended.gold
                        )
                        Text(
                            text = "${examType.title} (${examType.badgeKo})",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = bText("Close", "Tutup"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Select Paper Length: Compact Mock vs Full Official Simulation
                Text(
                    text = bText("Select simulation length", "Pilih durasi & paket soal"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                listOf(ExamPaperLength.STANDARD, ExamPaperLength.FULL_SIMULATION).forEach { length ->
                    val isSelected = selectedLength == length
                    val summary = when (length) {
                        ExamPaperLength.STANDARD -> if (isId) examType.standardQuestionSummaryId else examType.standardQuestionSummaryEn
                        ExamPaperLength.FULL_SIMULATION -> if (isId) examType.fullQuestionSummaryId else examType.fullQuestionSummaryEn
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .clip(BaeumShapes.M)
                            .clickable { selectedLength = length }
                            .testTag("exam_length_${length.name}"),
                        shape = BaeumShapes.M,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else extended.elevatedSurface,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else extended.cardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (isId) length.titleId else length.titleEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = length.badgeKo,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else extended.gold
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Official Rules Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = BaeumShapes.M,
                    color = extended.elevatedSurface.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, extended.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = bText("EXAM RULES", "ATURAN SIMULASI"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        val audioRule = when (examType) {
                            ExamType.TOPIK_II -> bText(
                                "• Listening playback cap: 1× for Part 1 (short dialogues), 2× for Part 2 (interviews & lectures).",
                                "• Batas putar audio Menyimak: 1× untuk bagian awal, 2× untuk bagian wawancara & ceramah."
                            )
                            ExamType.TOPIK_SPEAKING -> bText(
                                "• Timed preparation & response phases with optional Korean voice dictation (ko-KR).",
                                "• Fase waktu persiapan & menjawab disertai dikte suara Korea (ko-KR) atau ketik manual."
                            )
                            else -> bText(
                                "• Listening playback cap: maximum 2× per question (matches official TOPIK/EPS audio).",
                                "• Batas putar audio Menyimak: maksimal 2× per soal (sesuai ketentuan resmi TOPIK/EPS)."
                            )
                        }
                        Text(audioRule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        if (examType.hasTwoPeriods) {
                            Text(
                                bText(
                                    "• Two separate timed periods: Period 1 (Listening + Writing 51–54) locks before Period 2 (Reading).",
                                    "• Dua sesi terpisah: Sesi 1 (Menyimak + Menulis 51–54) dikunci sebelum masuk Sesi 2 (Membaca)."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            bText(
                                "• End-of-exam grading only — zero right/wrong alerts during the test so you stay calm and focused. Your score, correct answers, listening scripts, and full explanations appear right after submitting.",
                                "• Penilaian hanya di akhir ujian — tidak ada notifikasi benar/salah di tengah soal agar fokus & mental tetap tenang. Skor, kunci koreksi yang benar, transkrip, dan pembahasan lengkap langsung tampil setelah Anda mengumpulkan."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            bText(
                                "• Grade cutoffs: ${examType.passingBandsEn}",
                                "• Ambang kelulusan: ${examType.passingBandsId}"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.mint
                        )
                    }
                }

                Text(
                    text = examType.localizedReferenceNote() + " " + examDisclaimer(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                BaeumPrimaryButton(
                    text = bText("Start mock exam", "Mulai simulasi"),
                    onClick = { onStartMock(selectedLength) },
                    testTag = "exam_briefing_start"
                )
                if (onStartPractice != null) {
                    BaeumSecondaryButton(
                        text = bText("Practice instead (no timer)", "Latihan saja (tanpa timer)"),
                        onClick = onStartPractice,
                        testTag = "exam_briefing_practice"
                    )
                }
            }
        }
    }
}
