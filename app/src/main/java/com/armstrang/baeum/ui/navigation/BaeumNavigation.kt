package com.armstrang.baeum.ui.navigation

import com.armstrang.baeum.ui.theme.ProvideInAppLanguageResources
import com.armstrang.baeum.ui.theme.BaeumIcons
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

object BaeumRoutes {
    const val HOME = "home_dashboard"
    const val LEARN = "learning_hub"
    const val SPEAK = "speaking_hub"
    const val EXAM = "exam_center"
    const val PROGRESS = "learning_analytics"

    const val BEGINNER_SYLLABUS = "beginner_syllabus?track={track}"
    const val BEGINNER_LESSON = "beginner_lesson/{lessonId}"
    const val STAGE_BOSS = "stage_boss/{stageNumber}"
    const val MISTAKE_REDEMPTION = "mistake_redemption"
    const val HANGUL_STUDIO = "hangul_studio"
    const val HANGUL_WRITING = "hangul_writing"
    const val TOPIK_CENTER = "topik_center"
    const val EPS_CENTER = "eps_center"
    const val EVERYDAY_KOREAN = "everyday_korean"
    const val VOCABULARY = "vocabulary_library?curriculum={curriculum}&sub={sub}"
    const val WORD_DETAIL = "word_detail/{wordId}"
    const val FLASHCARD = "smart_flashcard"
    const val REVIEW_PLANNER = "review_planner"
    const val QUIZ_CENTER = "quiz_center"
    const val ACTIVE_QUIZ = "active_quiz"
    const val SEOUL_BLITZ = "seoul_blitz"
    const val GRAMMAR_STUDIO = "grammar_studio"
    const val SPEAK_DIFFICULTY = "speak_difficulty"
    const val LIVE_CONVERSATION = "live_conversation"
    const val SPEAK_ASSESSMENT = "speak_assessment"
    const val PRONUNCIATION_LAB = "pronunciation_lab"
    const val SPEAK_HISTORY = "speak_history"
    const val ACTIVE_EXAM = "active_exam"
    const val EXAM_REPORT = "exam_report"
    const val SETTINGS = "settings"

    fun syllabusRoute(track: SyllabusTrack? = null): String {
        val t = Uri.encode(track?.name.orEmpty())
        return "beginner_syllabus?track=$t"
    }

    fun beginnerLessonRoute(lessonId: String): String = "beginner_lesson/${Uri.encode(lessonId)}"

    fun stageBossRoute(stageNumber: Int): String = "stage_boss/$stageNumber"

    fun vocabularyRoute(curriculum: String? = null, sub: String? = null): String {
        val c = Uri.encode(curriculum.orEmpty())
        val s = Uri.encode(sub.orEmpty())
        return "vocabulary_library?curriculum=$c&sub=$s"
    }

    fun wordDetailRoute(wordId: String): String = "word_detail/${Uri.encode(wordId)}"
}

internal data class TopLevelTab(
    val route: String,
    val tagKey: String,
    val labelEn: String,
    val labelId: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

internal val topLevelTabs = listOf(
    TopLevelTab(BaeumRoutes.HOME, "home", "Home", "Beranda", BaeumIcons.Home, BaeumIcons.HomeOff),
    TopLevelTab(BaeumRoutes.LEARN, "learn", "Learn", "Belajar", BaeumIcons.Learn, BaeumIcons.LearnOff),
    TopLevelTab(BaeumRoutes.SPEAK, "speak", "Speak", "Bicara", BaeumIcons.Speak, BaeumIcons.SpeakOff),
    TopLevelTab(BaeumRoutes.EXAM, "exam", "Exam", "Ujian", BaeumIcons.Exam, BaeumIcons.ExamOff),
    TopLevelTab(BaeumRoutes.PROGRESS, "progress", "Progress", "Progres", BaeumIcons.Progress, BaeumIcons.ProgressOff)
)

internal enum class AppRootStage { SPLASH, ONBOARDING, MAIN }

@Composable
fun BaeumAppRoot(
    viewModel: BaeumViewModel,
    flashcardViewModel: FlashcardFsrsViewModel
) {
    val isInitialized by viewModel.isInitialized.collectAsStateWithLifecycle()
    val initError by viewModel.initError.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val extended = LocalBaeumColors.current

    val rootStage = when {
        !isInitialized -> AppRootStage.SPLASH
        !settings.onboardingCompleted -> AppRootStage.ONBOARDING
        else -> AppRootStage.MAIN
    }

    CompositionLocalProvider(LocalBaeumLang provides settings.translationLanguage) {
        ProvideInAppLanguageResources(settings.translationLanguage) {
        AnimatedContent(
            targetState = rootStage,
            transitionSpec = {
                if (extended.reducedMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (fadeIn(tween(420, easing = BaeumMotion.SilkEasing)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(440, easing = BaeumMotion.SilkEasing)))
                        .togetherWith(
                            fadeOut(tween(260, easing = BaeumMotion.VelvetEasing)) +
                                scaleOut(targetScale = 1.03f, animationSpec = tween(280, easing = BaeumMotion.SilkEasing))
                        )
                }
            },
            label = "baeum_app_root_stage"
        ) { stage ->
            when (stage) {
                AppRootStage.SPLASH -> {
                    SeoulAmbientBackdrop {
                        SplashScreen(
                            initError = initError,
                            onRetry = { viewModel.initializeApp() }
                        )
                    }
                }
                AppRootStage.ONBOARDING -> {
                    SeoulAmbientBackdrop {
                        OnboardingScreen(
                            currentLang = settings.translationLanguage,
                            onSelectLang = { viewModel.setTranslationLanguage(it) },
                            onFinish = { goal, level, daily ->
                                viewModel.completeOnboarding(goal, level, daily)
                            }
                        )
                    }
                }
                AppRootStage.MAIN -> {
                    BaeumMainShell(
                        viewModel = viewModel,
                        flashcardViewModel = flashcardViewModel,
                        settings = settings,
                        extended = extended
                    )
                }
            }
        }
        }
}
}
