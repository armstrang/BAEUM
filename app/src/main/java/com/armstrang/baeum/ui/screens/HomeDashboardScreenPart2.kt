package com.armstrang.baeum.ui.screens

import com.armstrang.baeum.ui.theme.BaeumIcons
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

// Part 2 of HomeDashboardScreen.kt, split to keep files reviewable.

// SCREEN 03 / 24 — Home Dashboard (Living Seoul Sky Atelier Command Center)
@Composable
fun HomeDashboardScreen(
    summary: DashboardSummary,
    habitSnapshot: HabitDashboardSnapshot = HabitDashboardSnapshot(),
    onOpenSettings: () -> Unit,
    onResumeLearning: () -> Unit,
    onReviewDue: () -> Unit,
    onOpenReviewPlanner: () -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenQuizCenter: () -> Unit,
    onOpenGrammarStudio: () -> Unit,
    onStartSeoulBlitz: () -> Unit = {},
    onCompleteDailySpark: (Boolean) -> Unit = {},
    onClaimDailySeal: () -> Unit = {},
    onSpeakKorean: (String) -> Unit = {},
    onQuestAction: (String) -> Unit = {},
    onOpenBeginnerSyllabus: () -> Unit = {},
    onOpenSyllabusTrack: (SyllabusTrack?) -> Unit = { onOpenBeginnerSyllabus() },
    onOpenMistakeRedemption: () -> Unit = {},
    onStartNextBeginnerLesson: (String) -> Unit = {}
) {
    val extended = LocalBaeumColors.current
    val scrollState = rememberScrollState()
    val goalProgress = (summary.todayWords.toFloat() / summary.dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val goalPercent = (goalProgress * 100).toInt()
    val animatedTodayWords by rememberAnimatedInt(summary.todayWords, label = "hero_today_words")
    val animatedGoalPercent by rememberAnimatedInt(goalPercent, label = "hero_goal_pct")
    val pathwayProgress = if (summary.activePathwayTotal > 0) {
        summary.activePathwayLearned.toFloat() / summary.activePathwayTotal
    } else 0f

    var selectedForecastDay by remember(summary.sevenDayForecast) {
        mutableStateOf<DayForecastPoint?>(summary.sevenDayForecast.firstOrNull())
    }

    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val activeSky = remember(currentHour, extended.isDark) {
        if (extended.isDark) {
            SeoulSkyAtmosphere.NIGHT
        } else if (currentHour in 11..16) {
            SeoulSkyAtmosphere.DAY
        } else {
            SeoulSkyAtmosphere.MORNING
        }
    }

    // What the clock says (drives the pill label + greeting), independent of the
    // theme-driven visual sky: dark mode always paints the night sky.
    val timeOfDay = when (currentHour) {
        in 5..10 -> SeoulSkyAtmosphere.MORNING
        in 11..16 -> SeoulSkyAtmosphere.DAY
        else -> SeoulSkyAtmosphere.NIGHT
    }

    val (greetingKo, greetingSub) = when {
        currentHour in 5..10 -> "좋은 아침이에요!" to bText(
            "Fresh Seoul morning momentum for Korean.",
            "Semangat pagi Seoul untuk belajar bahasa Korea."
        )
        currentHour in 11..16 -> "안녕하세요!" to bText(
            "Bright afternoon focus for today's Korean.",
            "Fokus siang yang cerah untuk bahasa Korea hari ini."
        )
        else -> "좋은 저녁이에요!" to bText(
            "Unwind with a calm Seoul night session.",
            "Tenangkan diri dengan sesi belajar malam ala Seoul."
        )
    }

    val targetPalette = when (activeSky) {
        SeoulSkyAtmosphere.MORNING -> HeroSkyMorning
        SeoulSkyAtmosphere.DAY -> HeroSkyDay
        SeoulSkyAtmosphere.NIGHT -> HeroSkyNight
    }

    val colorMs = if (extended.reducedMotion) 0 else 400
    val eyebrowColor by animateColorAsState(targetPalette.eyebrowColor, tween(colorMs), label = "hero_eyebrow")
    val countColor by animateColorAsState(targetPalette.countColor, tween(colorMs), label = "hero_count")
    val subCountColor by animateColorAsState(targetPalette.subCountColor, tween(colorMs), label = "hero_subcount")
    val streakBg by animateColorAsState(targetPalette.streakBg, tween(colorMs), label = "hero_streak_bg")
    val streakBorder by animateColorAsState(targetPalette.streakBorder, tween(colorMs), label = "hero_streak_border")
    val streakText by animateColorAsState(targetPalette.streakText, tween(colorMs), label = "hero_streak_text")
    val dueIconTint by animateColorAsState(targetPalette.dueIconTint, tween(colorMs), label = "hero_due_icon")
    val dueText by animateColorAsState(targetPalette.dueText, tween(colorMs), label = "hero_due_text")
    val ringAccent by animateColorAsState(targetPalette.ringAccent, tween(colorMs), label = "hero_ring_accent")
    val ringTrack by animateColorAsState(targetPalette.ringTrack, tween(colorMs), label = "hero_ring_track")
    val skyPillBg by animateColorAsState(targetPalette.skyPillBg, tween(colorMs), label = "hero_sky_pill_bg")
    val skyPillBorder by animateColorAsState(targetPalette.skyPillBorder, tween(colorMs), label = "hero_sky_pill_border")
    val skyPillContent by animateColorAsState(targetPalette.skyPillContent, tween(colorMs), label = "hero_sky_pill_content")

    val heroShape = remember { RoundedCornerShape(26.dp) }
    val heroBorderBrush = remember(activeSky) { Brush.linearGradient(targetPalette.borderColors) }
    val heroScrimBrush = remember(activeSky) { Brush.horizontalGradient(colors = targetPalette.scrimColors) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    Column(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        StaggeredEntrance(index = 0) {
            BaeumBrandHeader(
                title = greetingKo,
                subtitle = greetingSub,
                onSettingsClick = onOpenSettings
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bespoke Living Seoul Sky Hero Card (Morning / Day / Night) with smooth Crossfade & Parallax
        StaggeredEntrance(index = 1) {
            val heroShadow = when {
                activeSky == SeoulSkyAtmosphere.NIGHT -> HeroScrimNight
                extended.isDark -> HeroScrimDark
                else -> HeroScrimLight
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 14.dp, shape = heroShape, ambientColor = heroShadow, spotColor = heroShadow)
                    .clip(heroShape)
                    .tactileClickable(pressedScale = 0.985f, onClick = onReviewDue)
                    .border(
                        width = 1.dp,
                        brush = heroBorderBrush,
                        shape = heroShape
                    )
            ) {
                Crossfade(
                    targetState = activeSky,
                    animationSpec = tween(if (extended.reducedMotion) 0 else 500, easing = BaeumMotion.SilkEasing),
                    modifier = Modifier.matchParentSize(),
                    label = "seoul_sky_banner_crossfade"
                ) { sky ->
                    Image(
                        painter = painterResource(id = sky.bannerRes),
                        contentDescription = "Seoul ${sky.labelEn.lowercase()} atmospheric backdrop",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (!extended.reducedMotion) {
                                    val parallax = (scrollState.value * 0.22f).coerceIn(0f, 68f)
                                    translationY = parallax
                                    scaleX = 1.08f
                                    scaleY = 1.08f
                                }
                            }
                    )
                }

                // Harmonized translucent sky scrim
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(heroScrimBrush)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp)
                ) {
                    // Top header row: DAILY GOAL eyebrow + Interactive Sky Mood Pill (>= 48dp touch target)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bText("DAILY GOAL", "TARGET HARIAN"),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = eyebrowColor
                        )
                        val activeSkyLabel = bText(timeOfDay.labelEn, timeOfDay.labelId)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(skyPillBg)
                                .border(1.dp, skyPillBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                .testTag("home_sky_atmosphere_badge"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = timeOfDay.icon,
                                contentDescription = null,
                                tint = skyPillContent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${timeOfDay.labelKo} · $activeSkyLabel",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = skyPillContent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "$animatedTodayWords",
                                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                    color = countColor
                                )
                                Text(
                                    text = bText(" / ${summary.dailyGoal} words", " / ${summary.dailyGoal} kata"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = subCountColor,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            // Streak Pill Badge
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(streakBg)
                                    .border(1.dp, streakBorder, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = bText("Study streak", "Runtutan belajar"),
                                    tint = streakText,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = when {
                                        summary.streakDays > 0 && summary.longestStreakDays > summary.streakDays ->
                                            bText(
                                                "${summary.streakDays}-day streak · Best ${summary.longestStreakDays}d",
                                                "Runtutan ${summary.streakDays} hari · Rekor ${summary.longestStreakDays}h"
                                            )
                                        summary.streakDays > 0 ->
                                            bText("${summary.streakDays}-day streak", "Runtutan ${summary.streakDays} hari")
                                        summary.longestStreakDays > 0 ->
                                            bText(
                                                "Best ${summary.longestStreakDays}d · Start today",
                                                "Rekor ${summary.longestStreakDays}h · Mulai hari ini"
                                            )
                                        else -> bText("Start your streak today", "Mulai runtutan hari ini")
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = streakText
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Effortless 1-Tap Live Due Status Whisper
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = dueIconTint,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (summary.dueTodayCount > 0) {
                                        bText(
                                            "${summary.dueTodayCount} review${if (summary.dueTodayCount == 1) "" else "s"} ready · Tap to begin",
                                            "${summary.dueTodayCount} ulasan siap · Ketuk untuk mulai"
                                        )
                                    } else {
                                        bText(
                                            "All due reviews complete · Tap to study",
                                            "Semua ulasan selesai · Ketuk untuk belajar"
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = dueText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        CircularGoalRing(
                            progress = goalProgress,
                            centerLabel = "$animatedGoalPercent%",
                            centerSubLabel = bText("today", "hari ini"),
                            size = 94.dp,
                            strokeWidth = 8.5.dp,
                            accentColor = ringAccent,
                            centerTextColor = countColor,
                            centerSubTextColor = subCountColor,
                            trackColor = ringTrack
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    SeoulHeroRankAndRhythmStrip(
                        habitSnapshot = habitSnapshot,
                        accentColor = ringAccent,
                        textColor = countColor,
                        subTextColor = subCountColor,
                        pillBg = skyPillBg,
                        pillBorder = skyPillBorder,
                        streakTextColor = streakText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Studio Shortcut Pebbles (Words • Cards • Quiz • Grammar)
        StaggeredEntrance(index = 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickStudioPebble(
                    label = bText("Words", "Kosakata"),
                    icon = BaeumIcons.Words,
                    accent = MaterialTheme.colorScheme.primary,
                    testTag = "shortcut_words",
                    onClick = onOpenVocabulary,
                    modifier = Modifier.weight(1f)
                )
                QuickStudioPebble(
                    label = bText("Cards", "Kartu"),
                    icon = BaeumIcons.Cards,
                    accent = extended.mint,
                    testTag = "shortcut_cards",
                    onClick = onOpenFlashcards,
                    modifier = Modifier.weight(1f)
                )
                QuickStudioPebble(
                    label = bText("Quiz", "Kuis"),
                    icon = BaeumIcons.Quiz,
                    accent = extended.gold,
                    testTag = "shortcut_quiz",
                    onClick = onOpenQuizCenter,
                    modifier = Modifier.weight(1f)
                )
                QuickStudioPebble(
                    label = bText("Grammar", "Tata Bahasa"),
                    icon = BaeumIcons.Grammar,
                    accent = extended.cherryPink,
                    testTag = "shortcut_grammar",
                    onClick = onOpenGrammarStudio,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Multi-Track Guided Learning Path Card (auto-progresses: Pemula Nol -> TOPIK I -> TOPIK II)
        Spacer(modifier = Modifier.height(18.dp))
        StaggeredEntrance(index = 3) {
            BeginnerSyllabusHomeCard(
                completedIds = habitSnapshot.completedBeginnerLessonIds,
                perfectIds = habitSnapshot.perfectSyllabusLessonIds,
                mistakeCount = habitSnapshot.mistakeVaultKeys.size,
                onOpenTrack = onOpenSyllabusTrack,
                onOpenMistakeRedemption = onOpenMistakeRedemption,
                onStartNextLesson = onStartNextBeginnerLesson
            )
        }

        // Instant 1-Tap Playable "Daily Seoul Spark" (오늘의 한마디) Hook
        habitSnapshot.dailySpark?.let { spark ->
            Spacer(modifier = Modifier.height(18.dp))
            StaggeredEntrance(index = 3) {
                DailySeoulSparkCard(
                    spark = spark,
                    isCompleted = habitSnapshot.isDailySparkCompleted,
                    onSpeakKorean = onSpeakKorean,
                    onAnswerResult = onCompleteDailySpark
                )
            }
        }

        // High-Flow 60-Second Seoul Blitz Launch Card (Beat Your Personal Record!)
        Spacer(modifier = Modifier.height(16.dp))
        StaggeredEntrance(index = 4) {
            SeoulBlitzLaunchCard(
                bestScore = habitSnapshot.blitzBestScore,
                bestCombo = habitSnapshot.bestComboEver,
                onStartBlitz = onStartSeoulBlitz
            )
        }

        // Daily Atelier Quests (3 Bite-Sized Missions + Daily Seal Stamp & Streak Shield)
        if (habitSnapshot.dailyQuests.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            StaggeredEntrance(index = 5) {
                DailyAtelierQuestsCard(
                    quests = habitSnapshot.dailyQuests,
                    completedCount = habitSnapshot.completedQuestsCount,
                    isSealClaimed = habitSnapshot.isDailySealClaimed,
                    canClaimSeal = habitSnapshot.canClaimDailySeal,
                    onQuestClick = onQuestAction,
                    onClaimSeal = onClaimDailySeal
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Active Curriculum Journey Card + Primary CTA
        StaggeredEntrance(index = 6) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bText("Continue learning", "Lanjutkan belajar"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "오늘도 한 걸음",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                BaeumGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    style = BaeumGlassStyle.STANDARD,
                    onClick = onResumeLearning
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bText("ACTIVE CURRICULUM", "KURIKULUM AKTIF"),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = bText("Daily vocabulary", "Kosakata harian"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = summary.activePathwayLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (summary.activePathwayLearned == 0) {
                            bText(
                                "0 / ${summary.activePathwayTotal} words studied — begin your first set",
                                "0 / ${summary.activePathwayTotal} kata dipelajari — mulai set pertamamu"
                            )
                        } else {
                            bText(
                                "${summary.activePathwayLearned} / ${summary.activePathwayTotal} words studied",
                                "${summary.activePathwayLearned} / ${summary.activePathwayTotal} kata dipelajari"
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    ProgressBarSlim(progress = pathwayProgress)
                }

                Spacer(modifier = Modifier.height(14.dp))

                BaeumPrimaryButton(
                    text = if (summary.activePathwayLearned == 0) bText("Start learning", "Mulai belajar") else bText("Resume learning", "Lanjutkan belajar"),
                    onClick = onResumeLearning,
                    testTag = "home_resume_learning_button"
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Interactive 7-Day FSRS Review Forecast Card
        StaggeredEntrance(index = 4) {
            Column {
                BaeumGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    style = BaeumGlassStyle.STANDARD,
                    accentGlowColor = extended.mint
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = bText("FSRS FORECAST", "PREDIKSI FSRS"),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = bText("Next 7 days", "7 hari ke depan"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .tactileClickable(pressedScale = 0.94f, onClick = onOpenReviewPlanner),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = bText("Planner", "Jadwal"),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = bText("Open review planner", "Buka perencana ulasan"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    SevenDayForecastChart(
                        points = summary.sevenDayForecast,
                        selectedOffset = selectedForecastDay?.dayOffset,
                        onBarClick = { selectedForecastDay = it }
                    )
                    selectedForecastDay?.let { pt ->
                        Spacer(modifier = Modifier.height(12.dp))
                        AnimatedContent(
                            targetState = pt,
                            transitionSpec = {
                                if (extended.reducedMotion) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else {
                                    (fadeIn(tween(220, easing = BaeumMotion.SilkEasing)) +
                                        slideInVertically(tween(220, easing = BaeumMotion.SilkEasing)) { it / 4 })
                                        .togetherWith(
                                            fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 4 }
                                        )
                                }
                            },
                            label = "home_forecast_day_detail"
                        ) { activeDay ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(extended.elevatedSurface.copy(alpha = 0.72f))
                                    .border(1.dp, extended.glassHighlightBorder, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeDay.shortLabel} • ${activeDay.dateKey}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = bText("${activeDay.dueCount} scheduled", "${activeDay.dueCount} terjadwal"),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (activeDay.dueCount > 0) extended.mint else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                BaeumSecondaryButton(
                    text = if (summary.dueTodayCount > 0) {
                        bText(
                            "Review ${summary.dueTodayCount} scheduled word${if (summary.dueTodayCount == 1) "" else "s"}",
                            "Ulas ${summary.dueTodayCount} kata terjadwal"
                        )
                    } else {
                        bText("All caught up • Study new cards", "Semua selesai • Pelajari kartu baru")
                    },
                    onClick = onReviewDue,
                    testTag = "home_review_due_button"
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
    }
}
