@file:OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)

package com.armstrang.baeum.ui.navigation

import androidx.compose.animation.SharedTransitionLayout
import com.armstrang.baeum.ui.motion.LocalSharedTransitionScope
import com.armstrang.baeum.ui.motion.baeumComposable
import com.armstrang.baeum.ui.theme.Motion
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

// Part 2 of BaeumNavigation.kt, split to keep files reviewable.

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BaeumMainShell(
    viewModel: BaeumViewModel,
    flashcardViewModel: FlashcardFsrsViewModel,
    settings: com.armstrang.baeum.data.local.UserSettings,
    extended: com.armstrang.baeum.ui.theme.BaeumExtendedColors
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val topRoutes = remember { topLevelTabs.map { it.route }.toSet() }
    val showPrimaryNav = currentDest?.route in topRoutes

    val topSafeInsets = WindowInsets.statusBars
        .union(WindowInsets.statusBarsIgnoringVisibility)
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Top)

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val tabIndexByRoute = remember { topLevelTabs.mapIndexed { idx, tab -> tab.route to idx }.toMap() }

    SeoulAmbientBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 720.dp

            val navHostContent: @Composable (Modifier) -> Unit = { contentModifier ->
                Box(
                    modifier = contentModifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    // Shared-element root: tiles bloom into their screens (container transform).
                    SharedTransitionLayout {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            NavHost(
                                navController = navController,
                                startDestination = BaeumRoutes.HOME,
                                enterTransition = {
                                    val fromIdx = tabIndexByRoute[initialState.destination.route]
                                    val toIdx = tabIndexByRoute[targetState.destination.route]
                                    if (fromIdx != null && toIdx != null) {
                                        BaeumMotion.tabEnter(
                                            forward = toIdx >= fromIdx,
                                            reducedMotion = extended.reducedMotion
                                        )
                                    } else {
                                        BaeumMotion.routePushEnter(extended.reducedMotion)
                                    }
                                },
                                exitTransition = {
                                    val fromIdx = tabIndexByRoute[initialState.destination.route]
                                    val toIdx = tabIndexByRoute[targetState.destination.route]
                                    if (fromIdx != null && toIdx != null) {
                                        BaeumMotion.tabExit(
                                            forward = toIdx >= fromIdx,
                                            reducedMotion = extended.reducedMotion
                                        )
                                    } else {
                                        BaeumMotion.routePushExit(extended.reducedMotion)
                                    }
                                },
                                popEnterTransition = {
                                    val fromIdx = tabIndexByRoute[initialState.destination.route]
                                    val toIdx = tabIndexByRoute[targetState.destination.route]
                                    if (fromIdx != null && toIdx != null) {
                                        BaeumMotion.tabEnter(
                                            forward = toIdx >= fromIdx,
                                            reducedMotion = extended.reducedMotion
                                        )
                                    } else {
                                        BaeumMotion.routePopEnter(extended.reducedMotion)
                                    }
                                },
                                popExitTransition = {
                                    val fromIdx = tabIndexByRoute[initialState.destination.route]
                                    val toIdx = tabIndexByRoute[targetState.destination.route]
                                    if (fromIdx != null && toIdx != null) {
                                        BaeumMotion.tabExit(
                                            forward = toIdx >= fromIdx,
                                            reducedMotion = extended.reducedMotion
                                        )
                                    } else {
                                        BaeumMotion.routePopExit(extended.reducedMotion)
                                    }
                                }
                            ) {
                                baeumComposable(BaeumRoutes.HOME) {
                                    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
                                    val habitSnapshot by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    HomeDashboardScreen(
                                        summary = summary,
                                        habitSnapshot = habitSnapshot,
                                        onOpenSettings = { navController.navigate(BaeumRoutes.SETTINGS) },
                                        onResumeLearning = {
                                            flashcardViewModel.startSession(curriculumFilter = settings.activePathway, dueOnly = false)
                                            navController.navigate(BaeumRoutes.FLASHCARD)
                                        },
                                        onReviewDue = {
                                            val dueOnly = summary.dueTodayCount > 0
                                            flashcardViewModel.startSession(dueOnly = dueOnly)
                                            navController.navigate(BaeumRoutes.FLASHCARD)
                                        },
                                        onOpenReviewPlanner = { navController.navigate(BaeumRoutes.REVIEW_PLANNER) },
                                        onOpenVocabulary = { navController.navigate(BaeumRoutes.vocabularyRoute(settings.activePathway, null)) },
                                        onOpenFlashcards = {
                                            flashcardViewModel.startSession(curriculumFilter = settings.activePathway, dueOnly = false)
                                            navController.navigate(BaeumRoutes.FLASHCARD)
                                        },
                                        onOpenQuizCenter = { navController.navigate(BaeumRoutes.QUIZ_CENTER) },
                                        onOpenGrammarStudio = { navController.navigate(BaeumRoutes.GRAMMAR_STUDIO) },
                                        onStartSeoulBlitz = {
                                            viewModel.startSeoulBlitz()
                                            navController.navigate(BaeumRoutes.SEOUL_BLITZ)
                                        },
                                        onCompleteDailySpark = { isCorrect -> viewModel.completeDailySpark(isCorrect) },
                                        onClaimDailySeal = { viewModel.claimDailySeal() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onQuestAction = { route ->
                                            when (route) {
                                                BaeumRoutes.FLASHCARD -> {
                                                    flashcardViewModel.startSession(dueOnly = summary.dueTodayCount > 0)
                                                    navController.navigate(BaeumRoutes.FLASHCARD)
                                                }
                                                BaeumRoutes.SEOUL_BLITZ -> {
                                                    viewModel.startSeoulBlitz()
                                                    navController.navigate(BaeumRoutes.SEOUL_BLITZ)
                                                }
                                                BaeumRoutes.SPEAK -> navigateTopTab(BaeumRoutes.SPEAK)
                                                else -> navController.navigate(BaeumRoutes.QUIZ_CENTER)
                                            }
                                        },
                                        onOpenBeginnerSyllabus = { navController.navigate(BaeumRoutes.syllabusRoute()) },
                                        onOpenSyllabusTrack = { track -> navController.navigate(BaeumRoutes.syllabusRoute(track)) },
                                        onOpenMistakeRedemption = { navController.navigate(BaeumRoutes.MISTAKE_REDEMPTION) },
                                        onStartNextBeginnerLesson = { lessonId ->
                                            navController.navigate(BaeumRoutes.beginnerLessonRoute(lessonId))
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.LEARN) {
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    val habitSnapshot by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    LearningHubScreen(
                                        allVocab = allVocab,
                                        completedBeginnerLessons = habitSnapshot.completedBeginnerLessonIds,
                                        onOpenSettings = { navController.navigate(BaeumRoutes.SETTINGS) },
                                        onOpenBeginnerSyllabus = { navController.navigate(BaeumRoutes.syllabusRoute()) },
                                        onOpenSyllabusTrack = { track -> navController.navigate(BaeumRoutes.syllabusRoute(track)) },
                                        onSelectHangul = {
                                            viewModel.setActivePathway(CurriculumPathway.HANGUL)
                                            navController.navigate(BaeumRoutes.HANGUL_STUDIO)
                                        },
                                        onSelectTopik = {
                                            viewModel.setActivePathway(CurriculumPathway.TOPIK)
                                            navController.navigate(BaeumRoutes.TOPIK_CENTER)
                                        },
                                        onSelectEpsTopik = {
                                            viewModel.setActivePathway(CurriculumPathway.EPS_TOPIK)
                                            navController.navigate(BaeumRoutes.EPS_CENTER)
                                        },
                                        onSelectEveryday = {
                                            viewModel.setActivePathway(CurriculumPathway.EVERYDAY)
                                            navController.navigate(BaeumRoutes.EVERYDAY_KOREAN)
                                        },
                                        onOpenGrammarStudio = { navController.navigate(BaeumRoutes.GRAMMAR_STUDIO) },
                                        onOpenQuizCenter = { navController.navigate(BaeumRoutes.QUIZ_CENTER) }
                                    )
                                }

                                baeumComposable(BaeumRoutes.SPEAK) {
                                    val speakingSessions by viewModel.speakingSessions.collectAsStateWithLifecycle()
                                    SpeakingHubScreen(
                                        historyCount = speakingSessions.size,
                                        onOpenSettings = { navController.navigate(BaeumRoutes.SETTINGS) },
                                        onStartConversationFlow = { navController.navigate(BaeumRoutes.SPEAK_DIFFICULTY) },
                                        onOpenPronunciationLab = { navController.navigate(BaeumRoutes.PRONUNCIATION_LAB) },
                                        onStartWorkplaceSpeaking = {
                                            viewModel.startAutoConversation(SpeakingDifficulty.INTERMEDIATE, categoryFilter = "Workplace")
                                            navController.navigate(BaeumRoutes.LIVE_CONVERSATION)
                                        },
                                        onStartTopikSpeaking = {
                                            viewModel.startAutoConversation(SpeakingDifficulty.INTERMEDIATE, categoryFilter = "TOPIK Speaking")
                                            navController.navigate(BaeumRoutes.LIVE_CONVERSATION)
                                        },
                                        onOpenSessionHistory = { navController.navigate(BaeumRoutes.SPEAK_HISTORY) }
                                    )
                                }

                                baeumComposable(BaeumRoutes.EXAM) {
                                    val examAttempts by viewModel.examAttempts.collectAsStateWithLifecycle()
                                    val examHabit by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    ExamCenterScreen(
                                        attempts = examAttempts,
                                        // Onboarding goal decides which exam is featured; others stay one tap away.
                                        recommendedExam = when (settings.selectedGoal) {
                                            com.armstrang.baeum.data.local.CurriculumPathway.EPS_TOPIK -> com.armstrang.baeum.data.seed.ExamType.EPS_TOPIK
                                            else -> if (com.armstrang.baeum.domain.curriculum.BeginnerSyllabusCatalog.isTrackGraduated(
                                                    examHabit.completedBeginnerLessonIds,
                                                    com.armstrang.baeum.domain.curriculum.SyllabusTrack.TOPIK_I
                                                )) com.armstrang.baeum.data.seed.ExamType.TOPIK_II else com.armstrang.baeum.data.seed.ExamType.TOPIK_I
                                        },
                                        onOpenSettings = { navController.navigate(BaeumRoutes.SETTINGS) },
                                        onStartExam = { type, mode, length ->
                                            viewModel.startExam(type, mode, length)
                                            navController.navigate(BaeumRoutes.ACTIVE_EXAM)
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.PROGRESS) {
                                    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
                                    val habitSnapshot by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    val dailyStats by viewModel.dailyStats.collectAsStateWithLifecycle()
                                    val speakingSessions by viewModel.speakingSessions.collectAsStateWithLifecycle()
                                    val examAttempts by viewModel.examAttempts.collectAsStateWithLifecycle()
                                    val readinessProfile by viewModel.readinessProfile.collectAsStateWithLifecycle()
                                    AnalyticsScreen(
                                        summary = summary,
                                        allVocab = allVocab,
                                        dailyStats = dailyStats,
                                        speakingCount = speakingSessions.size,
                                        examCount = examAttempts.size,
                                        readinessProfile = readinessProfile,
                                        habitSnapshot = habitSnapshot,
                                        onOpenSettings = { navController.navigate(BaeumRoutes.SETTINGS) },
                                        onRecommendedAction = {
                                            if (summary.dueTodayCount > 0) {
                                                flashcardViewModel.startSession(dueOnly = true)
                                                navController.navigate(BaeumRoutes.FLASHCARD)
                                            } else {
                                                navController.navigate(BaeumRoutes.QUIZ_CENTER)
                                            }
                                        }
                                    )
                                }

                                // ==================== 3-TRACK GUIDED SYLLABUS ====================
                                baeumComposable(
                                    route = BaeumRoutes.BEGINNER_SYLLABUS,
                                    arguments = listOf(
                                        navArgument("track") {
                                            type = NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { entry ->
                                    val habitSnapshot by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    val trackArg = SyllabusTrack.fromKey(entry.arguments?.getString("track"))
                                    BeginnerSyllabusScreen(
                                        completedLessonIds = habitSnapshot.completedBeginnerLessonIds,
                                        perfectLessonIds = habitSnapshot.perfectSyllabusLessonIds,
                                        defeatedStageBossNumbers = habitSnapshot.defeatedStageBossNumbers,
                                        mistakeVaultKeys = habitSnapshot.mistakeVaultKeys,
                                        initialTrack = trackArg,
                                        onBack = { navController.popBackStack() },
                                        onOpenLesson = { lessonId ->
                                            navController.navigate(BaeumRoutes.beginnerLessonRoute(lessonId))
                                        },
                                        onOpenStageBoss = { stageNum ->
                                            navController.navigate(BaeumRoutes.stageBossRoute(stageNum))
                                        },
                                        onOpenMistakeRedemption = {
                                            navController.navigate(BaeumRoutes.MISTAKE_REDEMPTION)
                                        }
                                    )
                                }

                                baeumComposable(
                                    route = BaeumRoutes.BEGINNER_LESSON,
                                    arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                                ) { entry ->
                                    val habitSnapshot by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                                    val lesson = remember(lessonId) { BeginnerSyllabusCatalog.lessonById(lessonId) }
                                    BeginnerLessonScreen(
                                        lesson = lesson,
                                        isAlreadyCompleted = lessonId in habitSnapshot.completedBeginnerLessonIds,
                                        isAlreadyPerfect = lessonId in habitSnapshot.perfectSyllabusLessonIds,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onCheckSound = { ok, step -> viewModel.playBeginnerCheckSound(ok, step) },
                                        onLessonCompleted = { id, isPerfect -> viewModel.completeBeginnerLesson(id, isPerfect) },
                                        onMistakeRecorded = { key -> viewModel.recordSyllabusMistake(key) },
                                        onOpenNextLesson = { nextId ->
                                            navController.navigate(BaeumRoutes.beginnerLessonRoute(nextId)) {
                                                popUpTo(BaeumRoutes.BEGINNER_LESSON) { inclusive = true }
                                            }
                                        },
                                        onOpenNextTrack = { nextTrack ->
                                            navController.navigate(BaeumRoutes.syllabusRoute(nextTrack)) {
                                                popUpTo(BaeumRoutes.BEGINNER_LESSON) { inclusive = true }
                                            }
                                        },
                                        onOpenPracticeAction = { action ->
                                            when (action) {
                                                BeginnerPracticeAction.HANGUL_WRITING -> navController.navigate(BaeumRoutes.HANGUL_WRITING)
                                                BeginnerPracticeAction.HANGUL_STUDIO -> navController.navigate(BaeumRoutes.HANGUL_STUDIO)
                                                BeginnerPracticeAction.BEGINNER_FLASHCARDS -> {
                                                    flashcardViewModel.startSession(curriculumFilter = CurriculumPathway.TOPIK, subCategoryFilter = "1급", dueOnly = false)
                                                    navController.navigate(BaeumRoutes.FLASHCARD)
                                                }
                                                BeginnerPracticeAction.GRAMMAR_STUDIO -> navController.navigate(BaeumRoutes.GRAMMAR_STUDIO)
                                                BeginnerPracticeAction.EVERYDAY_SPEAKING -> {
                                                    viewModel.startAutoConversation(SpeakingDifficulty.BEGINNER)
                                                    navController.navigate(BaeumRoutes.LIVE_CONVERSATION)
                                                }
                                                BeginnerPracticeAction.TOPIK_I_EXAM -> {
                                                    viewModel.startExam(ExamType.TOPIK_I, ExamSessionMode.PRACTICE)
                                                    navController.navigate(BaeumRoutes.ACTIVE_EXAM)
                                                }
                                                BeginnerPracticeAction.TOPIK_II_FLASHCARDS -> {
                                                    flashcardViewModel.startSession(curriculumFilter = CurriculumPathway.TOPIK, subCategoryFilter = "3급", dueOnly = false)
                                                    navController.navigate(BaeumRoutes.FLASHCARD)
                                                }
                                                BeginnerPracticeAction.TOPIK_II_EXAM -> {
                                                    viewModel.startExam(ExamType.TOPIK_II, ExamSessionMode.PRACTICE)
                                                    navController.navigate(BaeumRoutes.ACTIVE_EXAM)
                                                }
                                            }
                                        }
                                    )
                                }

                                baeumComposable(
                                    route = BaeumRoutes.STAGE_BOSS,
                                    arguments = listOf(navArgument("stageNumber") { type = NavType.IntType })
                                ) { entry ->
                                    val habitSnapshot by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    val stageNumber = entry.arguments?.getInt("stageNumber") ?: 1
                                    StageBossScreen(
                                        stageNumber = stageNumber,
                                        isAlreadyDefeated = stageNumber in habitSnapshot.defeatedStageBossNumbers,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onCheckSound = { ok, step -> viewModel.playBeginnerCheckSound(ok, step) },
                                        onBossFinished = { stg, passed, correct, total ->
                                            viewModel.completeStageBoss(stg, passed, correct, total)
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.MISTAKE_REDEMPTION) {
                                    val habitSnapshot by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    MistakeRedemptionScreen(
                                        mistakeKeys = habitSnapshot.mistakeVaultKeys,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onCheckSound = { ok, step -> viewModel.playBeginnerCheckSound(ok, step) },
                                        onRedeemMistake = { key -> viewModel.redeemSyllabusMistake(key) }
                                    )
                                }

                                // ==================== LEARNING SUB-SCREENS ====================
                                baeumComposable(BaeumRoutes.HANGUL_STUDIO) {
                                    val ttsStatus by viewModel.ttsStatus.collectAsStateWithLifecycle()
                                    HangulStudioScreen(
                                        showRomanization = settings.romanizationMode != RomanizationMode.HIDDEN,
                                        ttsStatus = ttsStatus,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onStartPractice = {
                                            viewModel.startQuiz(QuizMode.BATCHIM)
                                            navController.navigate(BaeumRoutes.ACTIVE_QUIZ)
                                        },
                                        onOpenWritingStudio = { navController.navigate(BaeumRoutes.HANGUL_WRITING) }
                                    )
                                }

                                baeumComposable(BaeumRoutes.HANGUL_WRITING) {
                                    HangulWritingScreen(
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onPracticeCompleted = { viewModel.recordWritingPracticeCompleted() }
                                    )
                                }

                                baeumComposable(BaeumRoutes.TOPIK_CENTER) {
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    val habitSnapshot by viewModel.habitSnapshot.collectAsStateWithLifecycle()
                                    TopikCenterScreen(
                                        allVocab = allVocab,
                                        completedSyllabusLessons = habitSnapshot.completedBeginnerLessonIds,
                                        onBack = { navController.popBackStack() },
                                        onOpenLevelVocab = { level ->
                                            navController.navigate(BaeumRoutes.vocabularyRoute(CurriculumPathway.TOPIK, level))
                                        },
                                        onStartLevelFlashcards = { level ->
                                            flashcardViewModel.startSession(CurriculumPathway.TOPIK, level)
                                            navController.navigate(BaeumRoutes.FLASHCARD)
                                        },
                                        onOpenGrammar = { navController.navigate(BaeumRoutes.GRAMMAR_STUDIO) },
                                        onOpenExam = {
                                            viewModel.startExam(ExamType.TOPIK_I, ExamSessionMode.MOCK)
                                            navController.navigate(BaeumRoutes.ACTIVE_EXAM)
                                        },
                                        onOpenSyllabusTrack = { track ->
                                            navController.navigate(BaeumRoutes.syllabusRoute(track))
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.EPS_CENTER) {
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    EpsTopikCenterScreen(
                                        allVocab = allVocab,
                                        onBack = { navController.popBackStack() },
                                        onOpenCategoryVocab = { cat ->
                                            navController.navigate(BaeumRoutes.vocabularyRoute(CurriculumPathway.EPS_TOPIK, cat))
                                        },
                                        onStartEpsFlashcards = {
                                            flashcardViewModel.startSession(CurriculumPathway.EPS_TOPIK, null)
                                            navController.navigate(BaeumRoutes.FLASHCARD)
                                        },
                                        onOpenEpsExam = {
                                            viewModel.startExam(ExamType.EPS_TOPIK, ExamSessionMode.MOCK)
                                            navController.navigate(BaeumRoutes.ACTIVE_EXAM)
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.EVERYDAY_KOREAN) {
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    EverydayKoreanScreen(
                                        allVocab = allVocab,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onOpenCategoryVocab = { cat ->
                                            navController.navigate(BaeumRoutes.vocabularyRoute(CurriculumPathway.EVERYDAY, cat))
                                        },
                                        onStartConversation = { navController.navigate(BaeumRoutes.SPEAK_DIFFICULTY) }
                                    )
                                }

                                baeumComposable(
                                    route = BaeumRoutes.VOCABULARY,
                                    arguments = listOf(
                                        navArgument("curriculum") { type = NavType.StringType; defaultValue = "" },
                                        navArgument("sub") { type = NavType.StringType; defaultValue = "" }
                                    )
                                ) { entry ->
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    val cur = entry.arguments?.getString("curriculum")?.ifBlank { null }
                                    val sub = entry.arguments?.getString("sub")?.ifBlank { null }
                                    VocabularyLibraryScreen(
                                        allVocab = allVocab,
                                        initialCurriculum = cur,
                                        initialSubCategory = sub,
                                        romanizationMode = settings.romanizationMode,
                                        translationLang = settings.translationLanguage,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onToggleBookmark = { viewModel.toggleBookmark(it) },
                                        onOpenWordDetail = { wordId -> navController.navigate(BaeumRoutes.wordDetailRoute(wordId)) },
                                        onStudyFilteredCards = { fCur, fSub ->
                                            flashcardViewModel.startSession(fCur, fSub, dueOnly = false)
                                            navController.navigate(BaeumRoutes.FLASHCARD)
                                        }
                                    )
                                }

                                baeumComposable(
                                    route = BaeumRoutes.WORD_DETAIL,
                                    arguments = listOf(navArgument("wordId") { type = NavType.StringType })
                                ) { entry ->
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    val wordId = entry.arguments?.getString("wordId").orEmpty()
                                    val word = remember(allVocab, wordId) { allVocab.firstOrNull { it.id == wordId } }
                                    WordDetailScreen(
                                        word = word,
                                        romanizationMode = settings.romanizationMode,
                                        translationLang = settings.translationLanguage,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onToggleBookmark = { viewModel.toggleBookmark(it) }
                                    )
                                }

                                baeumComposable(BaeumRoutes.FLASHCARD) {
                                    val flashcardSession by flashcardViewModel.sessionState.collectAsStateWithLifecycle()
                                    SmartFlashcardScreen(
                                        session = flashcardSession,
                                        romanizationMode = settings.romanizationMode,
                                        translationLang = settings.translationLanguage,
                                        onBack = { navController.popBackStack() },
                                        onReveal = {
                                            viewModel.playCardFlipSound()
                                            flashcardViewModel.revealCard()
                                        },
                                        onRate = { rating ->
                                            val nextCombo = when (rating) {
                                                FsrsRating.GOOD, FsrsRating.EASY -> flashcardSession.sessionCombo + 1
                                                FsrsRating.HARD -> flashcardSession.sessionCombo
                                                FsrsRating.AGAIN -> 0
                                            }
                                            viewModel.playFlashcardRatingSound(rating, nextCombo)
                                            flashcardViewModel.rateCurrentCard(rating)
                                        },
                                        onUndo = { flashcardViewModel.undoLastRating() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onToggleRomanization = {
                                            val next = if (settings.romanizationMode == RomanizationMode.ALWAYS) {
                                                RomanizationMode.HIDDEN
                                            } else {
                                                RomanizationMode.ALWAYS
                                            }
                                            viewModel.setRomanizationMode(next)
                                        },
                                        onStartNewSession = { flashcardViewModel.startSession(dueOnly = false) }
                                    )
                                }

                                baeumComposable(BaeumRoutes.SEOUL_BLITZ) {
                                    val blitzState by viewModel.blitzSession.collectAsStateWithLifecycle()
                                    SeoulBlitzScreen(
                                        state = blitzState,
                                        onBack = { navController.popBackStack() },
                                        onStartOrReplay = { viewModel.startSeoulBlitz() },
                                        onSelectOption = { viewModel.answerBlitzOption(it) },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onAbandon = { viewModel.abandonSeoulBlitz() }
                                    )
                                }

                                baeumComposable(BaeumRoutes.REVIEW_PLANNER) {
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    ReviewPlannerScreen(
                                        allVocab = allVocab,
                                        onBack = { navController.popBackStack() },
                                        onStartDueReview = {
                                            flashcardViewModel.startSession(dueOnly = true)
                                            navController.navigate(BaeumRoutes.FLASHCARD)
                                        },
                                        onStartNewStudy = {
                                            flashcardViewModel.startSession(dueOnly = false)
                                            navController.navigate(BaeumRoutes.FLASHCARD)
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.QUIZ_CENTER) {
                                    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
                                    val quizModeProgress by viewModel.quizModeProgress.collectAsStateWithLifecycle()
                                    QuizCenterScreen(
                                        allVocab = allVocab,
                                        modeProgress = quizModeProgress,
                                        onBack = { navController.popBackStack() },
                                        onSelectQuizMode = { mode, weakOnly ->
                                            viewModel.startQuiz(mode, weakOnly = weakOnly)
                                            navController.navigate(BaeumRoutes.ACTIVE_QUIZ)
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.ACTIVE_QUIZ) {
                                    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
                                    ActiveQuizScreen(
                                        state = activeQuiz,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onSelectOption = { viewModel.selectQuizOption(it) },
                                        onTypedChange = { viewModel.updateQuizTypedInput(it) },
                                        onAppendToken = { viewModel.appendArrangementToken(it) },
                                        onRemoveToken = { viewModel.removeArrangementToken(it) },
                                        onClearTokens = { viewModel.clearArrangement() },
                                        onCheckAnswer = { viewModel.checkQuizAnswer() },
                                        onNextQuestion = { viewModel.nextQuizQuestion() },
                                        onRestart = {
                                            val mode = activeQuiz?.mode ?: QuizMode.RECALL
                                            viewModel.startQuiz(mode)
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.GRAMMAR_STUDIO) {
                                    val grammarBookmarks by viewModel.grammarBookmarks.collectAsStateWithLifecycle()
                                    GrammarStudioScreen(
                                        bookmarks = grammarBookmarks,
                                        translationLang = settings.translationLanguage,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onToggleBookmark = { viewModel.toggleGrammarBookmark(it) },
                                        onPracticeGrammar = { gId ->
                                            viewModel.startQuiz(QuizMode.GRAMMAR, focusGrammarId = gId)
                                            navController.navigate(BaeumRoutes.ACTIVE_QUIZ)
                                        }
                                    )
                                }

                                // ==================== SPEAKING SUB-SCREENS ====================
                                baeumComposable(BaeumRoutes.SPEAK_DIFFICULTY) {
                                    DifficultySelectionScreen(
                                        onBack = { navController.popBackStack() },
                                        onSelectDifficulty = { diff ->
                                            viewModel.startAutoConversation(diff)
                                            navController.navigate(BaeumRoutes.LIVE_CONVERSATION)
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.LIVE_CONVERSATION) {
                                    val liveConversation by viewModel.liveConversation.collectAsStateWithLifecycle()
                                    val isPlayingRecording by viewModel.isPlayingRecording.collectAsStateWithLifecycle()
                                    LiveConversationScreen(
                                        state = liveConversation,
                                        isPlayingRecording = isPlayingRecording,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onStartRecording = { viewModel.startVoiceCapture() },
                                        onStopRecording = { viewModel.stopVoiceCapture() },
                                        onRedoRecording = { viewModel.redoVoiceCapture() },
                                        onEnterManualMode = { viewModel.enterManualTranscriptMode() },
                                        onDraftChange = { viewModel.updateDraftTranscript(it) },
                                        onPlayRecording = { viewModel.playDraftRecording() },
                                        onToggleHint = { viewModel.toggleConversationHint() },
                                        onSubmitAnswer = { viewModel.submitConversationTurn() },
                                        onCompletedNavigate = {
                                            navController.navigate(BaeumRoutes.SPEAK_ASSESSMENT) {
                                                popUpTo(BaeumRoutes.LIVE_CONVERSATION) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.SPEAK_ASSESSMENT) {
                                    val lastAssessment by viewModel.lastSpeakingAssessment.collectAsStateWithLifecycle()
                                    SpeakingAssessmentScreen(
                                        assessment = lastAssessment,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onNewScenario = {
                                            val diff = lastAssessment?.difficulty ?: SpeakingDifficulty.BEGINNER
                                            viewModel.startAutoConversation(diff)
                                            navController.navigate(BaeumRoutes.LIVE_CONVERSATION) {
                                                popUpTo(BaeumRoutes.SPEAK_ASSESSMENT) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.PRONUNCIATION_LAB) {
                                    val pronunciationPractice by viewModel.pronunciationPractice.collectAsStateWithLifecycle()
                                    PronunciationLabScreen(
                                        state = pronunciationPractice,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onSelectCategory = { viewModel.selectPronunciationCategory(it) },
                                        onSelectDrill = { viewModel.selectPronunciationDrill(it) },
                                        onNextDrill = { viewModel.selectNextPronunciationDrill() },
                                        onStartListening = { viewModel.startPronunciationListening() },
                                        onStopListening = { viewModel.stopPronunciationListening() },
                                        onCancelListening = { viewModel.cancelPronunciationListening() },
                                        onRetryDrill = { viewModel.clearPronunciationResult() }
                                    )
                                }

                                baeumComposable(BaeumRoutes.SPEAK_HISTORY) {
                                    val speakingSessions by viewModel.speakingSessions.collectAsStateWithLifecycle()
                                    SpeakingHistoryScreen(
                                        sessions = speakingSessions,
                                        onBack = { navController.popBackStack() },
                                        onOpenSession = { sessionEntity ->
                                            viewModel.loadHistoricalSpeakingAssessment(sessionEntity)
                                            navController.navigate(BaeumRoutes.SPEAK_ASSESSMENT)
                                        }
                                    )
                                }

                                // ==================== EXAM SUB-SCREENS ====================
                                baeumComposable(BaeumRoutes.ACTIVE_EXAM) {
                                    val activeExam by viewModel.activeExam.collectAsStateWithLifecycle()
                                    val ttsStatus by viewModel.ttsStatus.collectAsStateWithLifecycle()
                                    val speechCaptureState by viewModel.speechCaptureState.collectAsStateWithLifecycle()
                                    ActiveExamScreen(
                                        session = activeExam,
                                        ttsStatus = ttsStatus,
                                        speechCaptureState = speechCaptureState,
                                        onAbandonExam = {
                                            viewModel.abandonActiveExam()
                                            navController.popBackStack()
                                        },
                                        onPlayExamAudio = { qId -> viewModel.playExamAudio(qId) },
                                        onStopExamAudio = { viewModel.stopExamAudio() },
                                        onStartVoiceAnswer = { viewModel.startExamVoiceAnswer() },
                                        onStopVoiceAnswer = { viewModel.stopExamVoiceAnswer() },
                                        onSelectOption = { qId, idx -> viewModel.selectExamOption(qId, idx) },
                                        onToggleEliminateOption = { qId, idx -> viewModel.toggleEliminateExamOption(qId, idx) },
                                        onOpenResponseChange = { qId, txt -> viewModel.updateExamOpenResponse(qId, txt) },
                                        onDualBlankResponseChange = { qId, g, n -> viewModel.updateExamDualBlankResponse(qId, g, n) },
                                        onToggleFlag = { qId -> viewModel.toggleExamFlag(qId) },
                                        onJumpToQuestion = { idx -> viewModel.jumpToExamQuestion(idx) },
                                        onEnterPeriodTransition = { viewModel.enterExamPeriodTransition() },
                                        onStartNextPeriod = { viewModel.startNextExamPeriod() },
                                        onSubmitExam = {
                                            viewModel.submitActiveExam()
                                            navController.navigate(BaeumRoutes.EXAM_REPORT) {
                                                popUpTo(BaeumRoutes.ACTIVE_EXAM) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                baeumComposable(BaeumRoutes.EXAM_REPORT) {
                                    val lastExamReport by viewModel.lastExamReport.collectAsStateWithLifecycle()
                                    ExamReportScreen(
                                        report = lastExamReport,
                                        onBack = { navController.popBackStack() },
                                        onSpeakKorean = { viewModel.speakKorean(it) },
                                        onRetakeExam = { type, mode, length ->
                                            viewModel.startExam(type, mode, length)
                                            navController.navigate(BaeumRoutes.ACTIVE_EXAM) {
                                                popUpTo(BaeumRoutes.EXAM_REPORT) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                // ==================== SETTINGS ====================
                                baeumComposable(BaeumRoutes.SETTINGS) {
                                    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
                                    SettingsScreen(
                                        settings = settings,
                                        statusMessage = statusMessage,
                                        onBack = { navController.popBackStack() },
                                        onThemeChange = { viewModel.setThemeMode(it) },
                                        onTranslationLangChange = { viewModel.setTranslationLanguage(it) },
                                        onFontScaleChange = { viewModel.setFontScale(it) },
                                        onDailyGoalChange = { viewModel.setDailyGoal(it) },
                                        onRomanizationChange = { viewModel.setRomanizationMode(it) },
                                        onFsrsRetentionChange = { viewModel.setFsrsRetention(it) },
                                        onSpeechRateChange = { viewModel.setSpeechRate(it) },
                                        onReducedMotionChange = { viewModel.setReducedMotion(it) },
                                        onSoundEffectsChange = { viewModel.setSoundEffectsEnabled(it) },
                                        onDailyReminderChange = { enabled, hour, minute ->
                                            viewModel.updateDailyReminder(enabled, hour, minute)
                                        },
                                        onSendTestReminder = { viewModel.sendTestStudyReminder() },
                                        onExportBackupJson = { viewModel.generateBackupJson() },
                                        onRestoreBackupJson = { viewModel.restoreFromBackupJson(it) },
                                        onReportStatus = { viewModel.reportStatusMessage(it) },
                                        onReplayOnboarding = { viewModel.replayOnboarding() },
                                        onClearStatus = { viewModel.clearStatusMessage() }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (useNavRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (showPrimaryNav) {
                        NavigationRail(
                            containerColor = extended.dockSurface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(topSafeInsets)
                                .navigationBarsPadding()
                        ) {
                            topLevelTabs.forEach { tab ->
                                val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                                val tabLabel = bText(tab.labelEn, tab.labelId)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel
                                        )
                                    },
                                    label = { Text(tabLabel) },
                                    modifier = Modifier.testTag("nav_tab_${tab.tagKey}")
                                )
                            }
                        }
                    }
                    navHostContent(
                        Modifier
                            .weight(1f)
                            .windowInsetsPadding(topSafeInsets)
                            .navigationBarsPadding()
                    )
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = topSafeInsets,
                    bottomBar = {
                        AnimatedVisibility(
                            visible = showPrimaryNav,
                            enter = slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = Motion.spatialDefault(reduced = extended.reducedMotion)
                            ) + fadeIn(Motion.effectsDefault(reduced = extended.reducedMotion)),
                            exit = slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = Motion.spatialDefault(reduced = extended.reducedMotion)
                            ) + fadeOut(Motion.effectsFast(reduced = extended.reducedMotion))
                        ) {
                            SeoulFloatingGlassDock(
                                tabs = topLevelTabs,
                                currentDestinationRoute = currentDest?.route,
                                isSelected = { tab ->
                                    currentDest?.hierarchy?.any { it.route == tab.route } == true
                                },
                                onSelectTab = { navigateTopTab(it.route) }
                            )
                        }
                    }
                ) { innerPadding ->
                    navHostContent(
                        Modifier
                            .padding(innerPadding)
                            .then(if (!showPrimaryNav) Modifier.navigationBarsPadding() else Modifier)
                    )
                }
            }

            val celebrationEvent by viewModel.celebrationEvent.collectAsStateWithLifecycle()
            GlobalCelebrationToast(
                event = if (currentDest?.route == BaeumRoutes.ACTIVE_EXAM) null else celebrationEvent,
                onDismiss = { viewModel.dismissCelebration() }
            )
        }
    }
}
