package com.armstrang.baeum.ui.navigation

import com.armstrang.baeum.ui.components.FitText
import kotlin.math.roundToInt
import androidx.compose.runtime.derivedStateOf
import com.armstrang.baeum.ui.theme.Motion
import com.armstrang.baeum.ui.theme.BaeumShapes
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import kotlin.math.abs
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.armstrang.baeum.data.local.CurriculumPathway
import com.armstrang.baeum.data.local.RomanizationMode
import com.armstrang.baeum.data.seed.ExamType
import com.armstrang.baeum.data.seed.SpeakingDifficulty
import com.armstrang.baeum.domain.curriculum.BeginnerPracticeAction
import com.armstrang.baeum.domain.curriculum.BeginnerSyllabusCatalog
import com.armstrang.baeum.domain.curriculum.SyllabusTrack
import com.armstrang.baeum.domain.exam.ExamSessionMode
import com.armstrang.baeum.domain.fsrs.FsrsRating
import com.armstrang.baeum.domain.quiz.QuizMode
import com.armstrang.baeum.ui.components.GlobalCelebrationToast
import com.armstrang.baeum.ui.screens.ActiveExamScreen
import com.armstrang.baeum.ui.screens.ActiveQuizScreen
import com.armstrang.baeum.ui.screens.AnalyticsScreen
import com.armstrang.baeum.ui.screens.BeginnerLessonScreen
import com.armstrang.baeum.ui.screens.BeginnerSyllabusScreen
import com.armstrang.baeum.ui.screens.DifficultySelectionScreen
import com.armstrang.baeum.ui.screens.EpsTopikCenterScreen
import com.armstrang.baeum.ui.screens.EverydayKoreanScreen
import com.armstrang.baeum.ui.screens.ExamCenterScreen
import com.armstrang.baeum.ui.screens.ExamReportScreen
import com.armstrang.baeum.ui.screens.GrammarStudioScreen
import com.armstrang.baeum.ui.screens.HangulStudioScreen
import com.armstrang.baeum.ui.screens.HangulWritingScreen
import com.armstrang.baeum.ui.screens.HomeDashboardScreen
import com.armstrang.baeum.ui.screens.LearningHubScreen
import com.armstrang.baeum.ui.screens.LiveConversationScreen
import com.armstrang.baeum.ui.screens.MistakeRedemptionScreen
import com.armstrang.baeum.ui.screens.OnboardingScreen
import com.armstrang.baeum.ui.screens.PronunciationLabScreen
import com.armstrang.baeum.ui.screens.QuizCenterScreen
import com.armstrang.baeum.ui.screens.ReviewPlannerScreen
import com.armstrang.baeum.ui.screens.SeoulBlitzScreen
import com.armstrang.baeum.ui.screens.SettingsScreen
import com.armstrang.baeum.ui.screens.SmartFlashcardScreen
import com.armstrang.baeum.ui.screens.SpeakingAssessmentScreen
import com.armstrang.baeum.ui.screens.SpeakingHistoryScreen
import com.armstrang.baeum.ui.screens.SpeakingHubScreen
import com.armstrang.baeum.ui.screens.SplashScreen
import com.armstrang.baeum.ui.screens.StageBossScreen
import com.armstrang.baeum.ui.screens.TopikCenterScreen
import com.armstrang.baeum.ui.screens.VocabularyLibraryScreen
import com.armstrang.baeum.ui.screens.WordDetailScreen
import com.armstrang.baeum.ui.theme.BaeumMotion
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.LocalBaeumLang
import com.armstrang.baeum.ui.theme.SeoulAmbientBackdrop
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.tactileClickable
import com.armstrang.baeum.viewmodel.BaeumViewModel
import com.armstrang.baeum.viewmodel.FlashcardFsrsViewModel

// Part 3 of BaeumNavigation.kt, split to keep files reviewable.

/**
 * Refined Seoul Atelier floating capsule dock (zero real-time `Modifier.blur` for crisp 60/120fps scrolling),
 * with hairline beveled border, spring-gliding active capsule using draw-phase `graphicsLayer`,
 * and guaranteed >= 54dp touch targets.
 */
internal val DockOuterShape = BaeumShapes.XL

internal val DockPillShape = BaeumShapes.L

@Composable
internal fun SeoulFloatingGlassDock(
    tabs: List<TopLevelTab>,
    currentDestinationRoute: String?,
    isSelected: (TopLevelTab) -> Boolean,
    onSelectTab: (TopLevelTab) -> Unit
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary
    val density = LocalDensity.current
    val shadowTint = if (extended.isDark) Color(0x88000000) else Color(0x28192138)
    val selectedIndex = tabs.indexOfFirst { isSelected(it) || currentDestinationRoute == it.route }.coerceAtLeast(0)

    val dockFillBrush = remember(extended.isDark, extended.dockSurface, extended.glassFillBottom) {
        Brush.verticalGradient(
            if (extended.isDark) {
                listOf(extended.dockSurface, extended.glassFillBottom.copy(alpha = 0.98f))
            } else {
                listOf(Color(0xFFFFFFFF), Color(0xFFF8F7FD))
            }
        )
    }
    val dockBorderBrush = remember(extended.isDark, extended.glassHighlightBorder, extended.cardBorder, primary) {
        Brush.linearGradient(
            if (extended.isDark) {
                listOf(
                    extended.glassHighlightBorder,
                    extended.cardBorder.copy(alpha = 0.60f),
                    extended.glassHighlightBorder.copy(alpha = 0.25f)
                )
            } else {
                listOf(
                    extended.cardBorder,
                    extended.cardBorder.copy(alpha = 0.85f),
                    primary.copy(alpha = 0.25f)
                )
            }
        )
    }
    val pillFillBrush = remember(extended.isDark, primary, extended.mint) {
        Brush.verticalGradient(
            listOf(
                primary.copy(alpha = if (extended.isDark) 0.22f else 0.14f),
                extended.mint.copy(alpha = if (extended.isDark) 0.08f else 0.07f)
            )
        )
    }
    val pillBorderBrush = remember(extended.isDark, primary, extended.mint) {
        Brush.linearGradient(
            listOf(
                primary.copy(alpha = if (extended.isDark) 0.42f else 0.35f),
                extended.mint.copy(alpha = if (extended.isDark) 0.18f else 0.20f)
            )
        )
    }
    val pillAccentBarBrush = remember(primary, extended.mint) {
        Brush.horizontalGradient(listOf(primary, extended.mint))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (extended.isDark) 16.dp else 12.dp,
                    shape = DockOuterShape,
                    ambientColor = shadowTint,
                    spotColor = shadowTint
                )
                .clip(DockOuterShape)
                .background(dockFillBrush)
                .border(width = 1.dp, brush = dockBorderBrush, shape = DockOuterShape)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabWidth = maxWidth / tabs.size.coerceAtLeast(1)
                val tabWidthPx = with(density) { tabWidth.toPx() }
                val indicatorIndexState = animateFloatAsState(
                    targetValue = selectedIndex.toFloat(),
                    animationSpec = if (extended.reducedMotion) Motion.spatialFast() else BaeumMotion.liquidSpring(),
                    label = "dock_liquid_pill_offset"
                )

                // Shape morph: a soft squircle at rest becomes a full pill while it travels,
                // then settles back — the indicator "flows" between tabs.
                val travelPill by remember {
                    derivedStateOf {
                        val t = abs(indicatorIndexState.value - selectedIndex.toFloat()).coerceIn(0f, 1f)
                        (t * 6f).roundToInt() / 6f // quantized to 7 shapes: no per-frame Path churn
                    }
                }
                val indicatorShape = remember(travelPill) {
                    com.armstrang.baeum.ui.theme.SoftShape((20f + (27f - 20f) * travelPill).dp)
                }

                // Gliding active indicator pill with travel-reactive liquid stretch (zero relayout)
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            val currentPos = indicatorIndexState.value
                            val travel = abs(currentPos - selectedIndex.toFloat()).coerceIn(0f, 1f)
                            translationX = currentPos * tabWidthPx
                            if (!extended.reducedMotion) {
                                scaleX = 1f + (0.14f * travel)
                                scaleY = 1f - (0.06f * travel)
                            }
                        }
                        .width(tabWidth)
                        .height(54.dp)
                        .clip(indicatorShape)
                        .background(pillFillBrush)
                        .border(width = 1.dp, brush = pillBorderBrush, shape = indicatorShape),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .width(20.dp)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(pillAccentBarBrush)
                    )
                }

                // Foreground interactive tab buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { idx, tab ->
                        val selected = idx == selectedIndex
                        val tabLabel = bText(tab.labelEn, tab.labelId)
                        val focusProgressState = animateFloatAsState(
                            targetValue = if (selected) 1f else 0f,
                            animationSpec = if (extended.reducedMotion) Motion.spatialFast() else BaeumMotion.playfulSpring(),
                            label = "dock_icon_focus_${tab.tagKey}"
                        )
                        val contentTint by animateColorAsState(
                            targetValue = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = Motion.effectsDefault(reduced = extended.reducedMotion),
                            label = "dock_tint_${tab.tagKey}"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 54.dp)
                                .clip(DockPillShape)
                                .tactileClickable(pressedScale = 0.93f) { onSelectTab(tab) }
                                .testTag("nav_tab_${tab.tagKey}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                // Off → On: the duotone tone layer fades in as the tab is selected.
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            if (!extended.reducedMotion) {
                                                val p = focusProgressState.value
                                                val s = 1f + 0.10f * p
                                                scaleX = s
                                                scaleY = s
                                                translationY = (-1.5f * p).dp.toPx()
                                            }
                                        }
                                ) {
                                    Icon(
                                        imageVector = tab.unselectedIcon,
                                        contentDescription = tabLabel,
                                        tint = contentTint,
                                        modifier = Modifier.matchParentSize()
                                    )
                                    Icon(
                                        imageVector = tab.selectedIcon,
                                        contentDescription = null,
                                        tint = contentTint,
                                        modifier = Modifier
                                            .matchParentSize()
                                            .graphicsLayer { alpha = focusProgressState.value.coerceIn(0f, 1f) }
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                FitText(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = contentTint
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
