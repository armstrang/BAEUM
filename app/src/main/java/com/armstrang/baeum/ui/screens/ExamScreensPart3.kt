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

// Part 3 of ExamScreens.kt, split to keep files reviewable.

// ==================== TOPIK II PERIOD 1 -> PERIOD 2 INTERMISSION SCREEN ====================
@Composable
internal fun PeriodTransitionScreen(
    session: ActiveExamSession,
    onStartNextPeriod: () -> Unit,
    onSubmitEarly: () -> Unit
) {
    val extended = LocalBaeumColors.current
    val p1Count = session.questions.count { it.period == 1 }
    val p1Answered = session.questions.count { it.period == 1 && session.isQuestionAnswered(it) }
    val p2Count = session.questions.count { it.period == 2 }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        BaeumGlassCard(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            style = BaeumGlassStyle.STANDARD,
            accentGlowColor = extended.gold
        ) {
            Text(
                text = bText("TOPIK II • PERIOD INTERMISSION", "TOPIK II • JEDA ANTAR SESI"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = extended.gold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = bText("Period 1 Complete (1교시 종료)", "Sesi 1 Selesai (1교시 종료)"),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = bText(
                    "Listening & Writing (51–54) answered: $p1Answered / $p1Count.\nOnce you start Period 2 (Reading), Period 1 answers are sealed just like the official NIIED exam.",
                    "Menyimak & Menulis (51–54) terjawab: $p1Answered / $p1Count.\nSetelah memulai Sesi 2 (Membaca), lembar Sesi 1 akan dikunci persis seperti ujian TOPIK II resmi."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = extended.elevatedSurface,
                border = BorderStroke(1.dp, extended.cardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = bText("Next: Period 2 — Reading (2교시 읽기)", "Berikutnya: Sesi 2 — Membaca (2교시 읽기)"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = bText(
                            "$p2Count questions • ${session.period2DurationMinutes} minutes",
                            "$p2Count soal • ${session.period2DurationMinutes} menit"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            BaeumPrimaryButton(
                text = bText("Start Period 2: Reading (2교시 시작)", "Mulai Sesi 2: Membaca (2교시 시작)"),
                onClick = onStartNextPeriod,
                testTag = "exam_start_period2_button"
            )
            Spacer(modifier = Modifier.height(8.dp))
            BaeumSecondaryButton(
                text = bText("Submit Exam Now", "Kumpulkan Ujian Sekarang"),
                onClick = onSubmitEarly
            )
        }
    }
}

// ==================== OFFICIAL OMR ANSWER SHEET MODAL ====================
@Composable
internal fun OmrAnswerSheetDialog(
    session: ActiveExamSession,
    onDismiss: () -> Unit,
    onJump: (Int) -> Unit,
    onTriggerFinish: () -> Unit
) {
    var filter by remember { mutableStateOf("ALL") } // ALL, UNANSWERED, FLAGGED
    val extended = LocalBaeumColors.current
    val isId = isIndonesian()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extended.glassHighlightBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = bText("OMR ANSWER SHEET (답안지)", "LEMBAR JAWABAN OMR (답안지)"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = bText(
                                "Answered ${session.answeredCount}/${session.questions.size} • Flagged ${session.flaggedQuestionIds.size}",
                                "Terjawab ${session.answeredCount}/${session.questions.size} • Ditandai ${session.flaggedQuestionIds.size}"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = bText("Close", "Tutup"))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "ALL" to bText("All", "Semua"),
                        "UNANSWERED" to bText("Blank", "Kosong"),
                        "FLAGGED" to bText("Flagged", "Ditandai")
                    ).forEach { (key, label) ->
                        val active = filter == key
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { filter = key },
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

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val groupedIndices = session.questions.indices.groupBy { session.questions[it].section }
                    groupedIndices.forEach { (sectionName, indices) ->
                        val filteredIndices = indices.filter { idx ->
                            val q = session.questions[idx]
                            when (filter) {
                                "UNANSWERED" -> !session.isQuestionAnswered(q)
                                "FLAGGED" -> q.id in session.flaggedQuestionIds
                                else -> true
                            }
                        }
                        if (filteredIndices.isEmpty()) return@forEach

                        Text(
                            text = "${localizeExamSection(sectionName, isId)} (${indices.count { session.isQuestionAnswered(session.questions[it]) }}/${indices.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            filteredIndices.forEach { idx ->
                                val item = session.questions[idx]
                                val isCur = idx == session.currentIndex
                                val isLocked = session.isQuestionLocked(idx)
                                val isAccessible = session.isQuestionAccessible(idx)
                                val isFlag = item.id in session.flaggedQuestionIds
                                val chosen = session.selectedOptions[item.id]
                                val isAns = session.isQuestionAnswered(item)

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = isAccessible) { onJump(idx) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isCur -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                        isLocked -> extended.elevatedSurface.copy(alpha = 0.45f)
                                        else -> extended.elevatedSurface
                                    },
                                    border = BorderStroke(
                                        if (isCur || isFlag) 1.5.dp else 1.dp,
                                        when {
                                            isCur -> MaterialTheme.colorScheme.primary
                                            isFlag -> extended.gold
                                            else -> extended.cardBorder
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = if (item.writingTaskNumber != null && item.section == "Writing") {
                                                    "${item.writingTaskNumber}번"
                                                } else {
                                                    String.format(Locale.US, "%02d", idx + 1)
                                                },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = if (isCur) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isLocked) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            if (isFlag) {
                                                Icon(
                                                    imageVector = Icons.Filled.Flag,
                                                    contentDescription = null,
                                                    tint = extended.gold,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }

                                        if (item.isOpenEnded) {
                                            Text(
                                                text = if (isAns) bText("Written ✓", "Terisi ✓") else bText("Blank", "Kosong"),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (isAns) extended.mint else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                for (b in 0 until item.options.size.coerceAtMost(4)) {
                                                    val filled = chosen == b
                                                    Box(
                                                        modifier = Modifier
                                                            .size(26.dp)
                                                            .clip(CircleShape)
                                                            .background(if (filled) MaterialTheme.colorScheme.primary else Color.Transparent)
                                                            .border(
                                                                1.dp,
                                                                if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                                CircleShape
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "${b + 1}",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                BaeumPrimaryButton(
                    text = if (session.hasNextPeriod) {
                        bText("Finish Period 1 → Period 2", "Selesai Sesi 1 → Sesi 2")
                    } else {
                        bText("Submit OMR Sheet", "Kumpulkan Lembar OMR")
                    },
                    onClick = onTriggerFinish
                )
            }
        }
    }
}
