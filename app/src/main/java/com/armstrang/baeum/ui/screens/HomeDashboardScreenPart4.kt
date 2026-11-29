package com.armstrang.baeum.ui.screens

import com.armstrang.baeum.ui.components.IconLabel
import androidx.compose.ui.text.style.TextAlign
import com.armstrang.baeum.ui.components.korean
import com.armstrang.baeum.ui.theme.HeroScrimLight
import com.armstrang.baeum.ui.theme.HeroScrimDark
import com.armstrang.baeum.ui.theme.HeroScrimNight
import com.armstrang.baeum.ui.theme.HeroSkyPalette
import com.armstrang.baeum.ui.theme.HeroSkyMorning
import com.armstrang.baeum.ui.theme.HeroSkyDay
import com.armstrang.baeum.ui.theme.HeroSkyNight
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.armstrang.baeum.R
import com.armstrang.baeum.data.repository.DayForecastPoint
import com.armstrang.baeum.domain.curriculum.BeginnerSyllabusCatalog
import com.armstrang.baeum.domain.curriculum.SyllabusTrack
import com.armstrang.baeum.domain.engagement.DailyAtelierQuest
import com.armstrang.baeum.domain.engagement.DailySeoulSpark
import com.armstrang.baeum.domain.engagement.HabitDashboardSnapshot
import com.armstrang.baeum.domain.engagement.RhythmDayBead
import com.armstrang.baeum.ui.components.BaeumBrandHeader
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumPrimaryButton
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.CircularGoalRing
import com.armstrang.baeum.ui.components.ProgressBarSlim
import com.armstrang.baeum.ui.components.SevenDayForecastChart
import com.armstrang.baeum.ui.theme.BaeumMotion
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.StaggeredEntrance
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.gentleShake
import com.armstrang.baeum.ui.theme.rememberAnimatedInt
import com.armstrang.baeum.ui.theme.tactileClickable
import com.armstrang.baeum.viewmodel.DashboardSummary
import java.util.Calendar

// Part 4 of HomeDashboardScreen.kt, split to keep files reviewable.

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
        accentGlowColor = if (canClaimSeal) extended.gold else primary
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = bText("DAILY ATELIER QUESTS · 오늘의 미션", "MISI HARIAN ATELIER · 오늘의 미션"),
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = bText("$completedCount / ${quests.size} complete", "$completedCount / ${quests.size} selesai"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                modifier = Modifier
                    .clip(HabitPillShape)
                    .background((if (isSealClaimed) extended.mint else extended.gold).copy(alpha = 0.16f))
                    .border(
                        1.dp,
                        (if (isSealClaimed) extended.mint else extended.gold).copy(alpha = 0.42f),
                        HabitPillShape
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = if (isSealClaimed) extended.mint else extended.gold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (isSealClaimed) bText("Sealed ✓", "Distempel ✓") else "+100 XP & +1",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isSealClaimed) extended.mint else extended.gold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            quests.forEach { quest ->
                val done = quest.isCompleted
                val accent = if (done) extended.mint else primary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(SparkOptionShape)
                        .background(
                            if (done) extended.mint.copy(alpha = 0.08f)
                            else extended.elevatedSurface.copy(alpha = 0.55f)
                        )
                        .border(
                            1.dp,
                            if (done) extended.mint.copy(alpha = 0.35f) else extended.glassHighlightBorder,
                            SparkOptionShape
                        )
                        .then(
                            if (!done) Modifier.tactileClickable(pressedScale = 0.98f) { onQuestClick(quest.actionRoute) }
                            else Modifier
                        )
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (done) extended.mint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = bText(quest.titleEn, quest.titleId),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = bText(quest.subtitleEn, quest.subtitleId),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "${quest.current}/${quest.target}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = accent
                        )
                    }
                    ProgressBarSlim(
                        progress = quest.progressFraction,
                        color = accent,
                        height = 4.dp
                    )
                }
            }
        }

        if (canClaimSeal) {
            Spacer(modifier = Modifier.height(14.dp))
            BaeumPrimaryButton(
                text = bText("Stamp Daily Seal · +100 XP & +1 Shield", "Stempel Harian · +100 XP & +1 Perisai"),
                onClick = onClaimSeal,
                testTag = "home_claim_daily_seal_button"
            )
        }
    }
}

@Composable
internal fun BeginnerSyllabusHomeCard(
    completedIds: Set<String>,
    perfectIds: Set<String>,
    mistakeCount: Int = 0,
    onOpenTrack: (SyllabusTrack?) -> Unit,
    onOpenMistakeRedemption: () -> Unit = {},
    onStartNextLesson: (String) -> Unit
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary
    val activeTrack = remember(completedIds) { BeginnerSyllabusCatalog.activeTrackFor(completedIds) }
    val doneCount = remember(completedIds, activeTrack) {
        BeginnerSyllabusCatalog.completionCount(completedIds, activeTrack)
    }
    val totalLessons = remember(activeTrack) {
        BeginnerSyllabusCatalog.lessonsForTrack(activeTrack).size
    }
    val perfectCount = remember(perfectIds, activeTrack) {
        BeginnerSyllabusCatalog.perfectCount(perfectIds, activeTrack)
    }
    val progress = remember(completedIds, activeTrack) {
        BeginnerSyllabusCatalog.completionFraction(completedIds, activeTrack)
    }
    val nextLesson = remember(completedIds, activeTrack) {
        BeginnerSyllabusCatalog.nextRecommendedLesson(completedIds, activeTrack)
    }
    val allGraduated = remember(completedIds) {
        BeginnerSyllabusCatalog.isAllTracksGraduated(completedIds)
    }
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
        accentGlowColor = accent,
        borderColor = accent.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${activeTrack.badgeKo} · " + bText(activeTrack.titleEn, activeTrack.titleId).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(HabitPillShape)
                    .tactileClickable(pressedScale = 0.94f) { onOpenTrack(activeTrack) },
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    modifier = Modifier
                        .clip(HabitPillShape)
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.36f), HabitPillShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$doneCount/$totalLessons",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = accent
                    )
                    if (perfectCount > 0) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = extended.gold,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "$perfectCount",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extended.gold
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = bText("View full syllabus", "Lihat seluruh silabus"),
                        tint = accent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (allGraduated) {
                bText("All 3 Korean Syllabi Mastered!", "Seluruh 3 Silabus Korea Lulus!")
            } else {
                bText(
                    "Lesson ${nextLesson.number}: ${nextLesson.titleEn}",
                    "Pelajaran ${nextLesson.number}: ${nextLesson.titleId}"
                )
            },
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = bText(
                "${nextLesson.goalEn} (~${nextLesson.estimatedMinutes} min · Build + Listen)",
                "${nextLesson.goalId} (~${nextLesson.estimatedMinutes} mnt · Susun + Dengar)"
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))
        ProgressBarSlim(progress = progress, color = accent, height = 5.dp)
        Spacer(modifier = Modifier.height(10.dp))

        // 3 Clear Guided Track Direction Pills: Pemula Nol -> TOPIK I -> TOPIK II
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SyllabusTrack.entries.forEach { track ->
                val isCurrent = track == activeTrack
                val tAccent = when (track) {
                    SyllabusTrack.BEGINNER -> extended.mint
                    SyllabusTrack.TOPIK_I -> primary
                    SyllabusTrack.TOPIK_II -> extended.gold
                }
                val tDone = BeginnerSyllabusCatalog.completionCount(completedIds, track)
                val tTotal = BeginnerSyllabusCatalog.lessonsForTrack(track).size
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(HabitPillShape)
                        .background(
                            if (isCurrent) tAccent.copy(alpha = 0.16f)
                            else extended.elevatedSurface.copy(alpha = 0.48f)
                        )
                        .border(
                            1.dp,
                            if (isCurrent) tAccent.copy(alpha = 0.55f) else extended.glassHighlightBorder,
                            HabitPillShape
                        )
                        .tactileClickable(pressedScale = 0.95f) { onOpenTrack(track) }
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Label and count on separate lines so nothing gets ellipsized on narrow phones.
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = bText(track.shortLabelEn, track.shortLabelId),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (isCurrent) tAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                        Text(
                            text = "$tDone/$tTotal",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = (if (isCurrent) tAccent else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        if (mistakeCount > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HabitPillShape)
                    .background(extended.cherryPink.copy(alpha = 0.14f))
                    .border(1.dp, extended.cherryPink.copy(alpha = 0.45f), HabitPillShape)
                    .tactileClickable(pressedScale = 0.96f, onClick = onOpenMistakeRedemption)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = bText(
                        "🔥 Redeem $mistakeCount past mistake(s) (+20 XP each)",
                        "🔥 Balas Dendam $mistakeCount soal salah (+20 XP/soal)"
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = extended.cherryPink
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = extended.cherryPink,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BaeumPrimaryButton(
                text = if (doneCount == 0) {
                    bText("Start Lesson 1", "Mulai Pelajaran 1")
                } else {
                    bText("Continue L${nextLesson.number}", "Lanjut P${nextLesson.number}")
                },
                onClick = { onStartNextLesson(nextLesson.id) },
                modifier = Modifier.weight(1.25f),
                testTag = "home_beginner_start_next_btn"
            )
            BaeumSecondaryButton(
                text = bText("3 Syllabi", "3 Jalur Silabus"),
                onClick = { onOpenTrack(activeTrack) },
                modifier = Modifier.weight(1f),
                testTag = "home_beginner_view_all_btn"
            )
        }
    }
}
