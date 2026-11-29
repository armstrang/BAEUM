package com.armstrang.baeum.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.armstrang.baeum.domain.curriculum.BeginnerSyllabusCatalog
import com.armstrang.baeum.domain.curriculum.SyllabusTrack
import com.armstrang.baeum.domain.engagement.DailyAtelierQuest
import com.armstrang.baeum.domain.engagement.DailySeoulSpark
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.ProgressBarSlim
import com.armstrang.baeum.ui.components.korean
import com.armstrang.baeum.ui.icons.HanjiIcons
import com.armstrang.baeum.ui.theme.BaeumShapes
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.Motion
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.gentleShake
import com.armstrang.baeum.ui.theme.localizedSubCategory
import com.armstrang.baeum.ui.theme.tactileClickable

/*
 * Home "Today" cards. Design rules (docs/FOCUS.md):
 *  - calm secondary weight: no glow, one border per card, flat rows inside (no card-in-card);
 *  - one UI language per label (Hangul only for learning content);
 *  - nothing repeats what the Next Step hero already shows.
 */

/** Small section caption used inside Today cards (title case, readable size). */
@Composable
private fun TodayCardHeader(title: String, color: Color, trailing: String? = null, trailingColor: Color = color, icon: (@Composable () -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            icon()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = trailingColor
            )
        }
    }
}

// ---------------------------------------------------------------- Phrase of the day

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DailySeoulSparkCard(
    spark: DailySeoulSpark,
    isCompleted: Boolean,
    onSpeakKorean: (String) -> Unit,
    onAnswerResult: (Boolean) -> Unit
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary
    var wrongShakeSeq by remember(spark.dayKey) { mutableIntStateOf(0) }
    var wrongOption by remember(spark.dayKey) { mutableStateOf<String?>(null) }
    val tone = if (isCompleted) extended.mint else extended.gold

    BaeumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .gentleShake(wrongShakeSeq)
            .animateContentSize(Motion.spatialDefault())
            .testTag("home_daily_spark_card"),
        style = BaeumGlassStyle.STANDARD,
        accentGlowColor = Color.Transparent
    ) {
        TodayCardHeader(
            title = bText("Phrase of the day", "Frasa hari ini"),
            color = tone,
            trailing = if (isCompleted) bText("Done", "Selesai") else "+${spark.xpReward} XP",
            icon = { Icon(HanjiIcons.Xp, contentDescription = null, tint = tone, modifier = Modifier.size(18.dp)) }
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = korean(spark.hangul),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                val meta = listOf(spark.romanization, localizedSubCategory(spark.curriculumBadge)).filter { it.isNotBlank() }
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta.joinToString("  ·  "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(BaeumShapes.Circle)
                    .background(primary.copy(alpha = 0.14f))
                    .tactileClickable(pressedScale = 0.90f) { onSpeakKorean(spark.hangul) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = HanjiIcons.Audio,
                    contentDescription = bText("Listen", "Dengarkan"),
                    tint = primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (isCompleted) {
            // Answered: shrink to the meaning + one example line.
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = extended.mint, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = spark.correctMeaning,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (spark.exampleKo.isNotBlank()) {
                        Text(
                            text = korean(spark.exampleKo),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (spark.exampleTranslation.isNotBlank()) {
                        Text(
                            text = spark.exampleTranslation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            Text(
                text = bText("What does it mean?", "Apa artinya?"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                spark.options.forEachIndexed { idx, option ->
                    val isWrongPick = wrongOption == option
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(BaeumShapes.Pill)
                            .background(
                                if (isWrongPick) extended.cherryPink.copy(alpha = 0.14f)
                                else extended.elevatedSurface.copy(alpha = 0.7f)
                            )
                            .border(
                                1.dp,
                                if (isWrongPick) extended.cherryPink.copy(alpha = 0.7f) else extended.glassHighlightBorder,
                                BaeumShapes.Pill
                            )
                            .tactileClickable(pressedScale = 0.95f) {
                                if (option == spark.correctMeaning) {
                                    wrongOption = null
                                    onAnswerResult(true)
                                } else {
                                    wrongOption = option
                                    wrongShakeSeq += 1
                                    onAnswerResult(false)
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("home_daily_spark_option_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isWrongPick) extended.cherryPink else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Daily missions

@Composable
internal fun DailyAtelierQuestsCard(
    quests: List<DailyAtelierQuest>,
    completedCount: Int,
    isSealClaimed: Boolean,
    canClaimSeal: Boolean,
    onQuestClick: (String) -> Unit,
    onClaimSeal: () -> Unit
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary

    BaeumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_quests_card"),
        style = BaeumGlassStyle.STANDARD,
        accentGlowColor = Color.Transparent,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp)
    ) {
        TodayCardHeader(
            title = bText("Daily missions", "Misi harian"),
            color = MaterialTheme.colorScheme.onSurface,
            trailing = "$completedCount/${quests.size}",
            trailingColor = if (completedCount >= quests.size) extended.mint else primary,
            icon = {
                Icon(
                    HanjiIcons.Stamp,
                    contentDescription = null,
                    tint = if (isSealClaimed) extended.mint else extended.gold,
                    modifier = Modifier.size(18.dp)
                )
            }
        )
        Text(
            text = if (isSealClaimed) {
                bText("Today's seal is stamped. See you tomorrow!", "Stempel hari ini sudah didapat. Sampai besok!")
            } else {
                bText("Finish all 3 for the daily seal: +100 XP & 1 streak shield", "Selesaikan ketiganya untuk stempel harian: +100 XP & 1 perisai runtutan")
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        ProgressBarSlim(
            progress = completedCount.toFloat() / quests.size.coerceAtLeast(1),
            color = if (completedCount >= quests.size) extended.mint else primary,
            height = 4.dp
        )
        Spacer(modifier = Modifier.height(4.dp))

        quests.forEachIndexed { index, quest ->
            val done = quest.isCompleted
            if (index > 0) HorizontalDivider(thickness = 1.dp, color = extended.cardBorder.copy(alpha = 0.6f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clip(BaeumShapes.S)
                    .then(
                        if (!done) Modifier.tactileClickable(pressedScale = 0.98f) { onQuestClick(quest.actionRoute) }
                        else Modifier
                    )
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = if (done) bText("Done", "Selesai") else null,
                    tint = if (done) extended.mint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bText(quest.titleEn, quest.titleId),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = bText(quest.subtitleEn, quest.subtitleId),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${quest.current}/${quest.target}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (done) extended.mint else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (canClaimSeal) {
            Spacer(modifier = Modifier.height(8.dp))
            BaeumSecondaryButton(
                text = bText("Stamp daily seal", "Ambil stempel harian"),
                onClick = onClaimSeal,
                testTag = "home_claim_daily_seal_button"
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// ---------------------------------------------------------------- Syllabus path

/**
 * Track progress + the next lessons *after* the one the hero already offers.
 * One tap target (the card) opens the syllabus; a mistake-vault row appears only when needed.
 */
@Composable
internal fun SyllabusPathCard(
    completedIds: Set<String>,
    heroLessonId: String?,
    mistakeCount: Int,
    onOpenTrack: (SyllabusTrack?) -> Unit,
    onOpenMistakeRedemption: () -> Unit
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary
    val activeTrack = remember(completedIds) { BeginnerSyllabusCatalog.activeTrackFor(completedIds) }
    val lessons = remember(activeTrack) { BeginnerSyllabusCatalog.lessonsForTrack(activeTrack) }
    val doneCount = remember(completedIds, activeTrack) { BeginnerSyllabusCatalog.completionCount(completedIds, activeTrack) }
    val progress = remember(completedIds, activeTrack) { BeginnerSyllabusCatalog.completionFraction(completedIds, activeTrack) }
    val upcoming = remember(completedIds, heroLessonId, lessons) {
        lessons.filter { it.id !in completedIds && it.id != heroLessonId }.take(3)
    }
    val allGraduated = remember(completedIds) { BeginnerSyllabusCatalog.isAllTracksGraduated(completedIds) }
    val accent = when (activeTrack) {
        SyllabusTrack.BEGINNER -> extended.mint
        SyllabusTrack.TOPIK_I -> primary
        SyllabusTrack.TOPIK_II -> extended.gold
    }

    BaeumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_beginner_syllabus_card"),
        style = BaeumGlassStyle.STANDARD,
        accentGlowColor = Color.Transparent,
        onClick = { onOpenTrack(activeTrack) }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(HanjiIcons.Learn, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bText("Your path", "Jalur kamu"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = bText(activeTrack.titleEn, activeTrack.titleId),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = bText("$doneCount/${lessons.size} lessons", "$doneCount/${lessons.size} pelajaran"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        ProgressBarSlim(progress = progress, color = accent, height = 5.dp)

        if (allGraduated) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = bText("All 3 syllabi complete. Amazing work!", "Ketiga silabus selesai. Luar biasa!"),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = extended.mint
            )
        } else if (upcoming.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = bText("Coming up", "Berikutnya"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                upcoming.forEach { lesson ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(BaeumShapes.Circle)
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${lesson.number}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = bText(lesson.titleEn, lesson.titleId),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = bText("~${lesson.estimatedMinutes} min", "~${lesson.estimatedMinutes} mnt"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (mistakeCount > 0) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = extended.cardBorder.copy(alpha = 0.6f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(BaeumShapes.S)
                    .tactileClickable(pressedScale = 0.97f, onClick = onOpenMistakeRedemption)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bText("Fix $mistakeCount past mistakes · +20 XP each", "Perbaiki $mistakeCount soal salah · +20 XP/soal"),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = extended.cherryPink,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = extended.cherryPink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
