package com.armstrang.baeum.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.armstrang.baeum.data.audio.BaeumSoundEffects
import com.armstrang.baeum.data.audio.KoreanAudioController
import com.armstrang.baeum.data.audio.SpeechCaptureState
import com.armstrang.baeum.data.audio.SpeechRecognitionState
import com.armstrang.baeum.data.audio.TtsStatus
import com.armstrang.baeum.data.local.CurriculumPathway
import com.armstrang.baeum.data.local.DailyStudyEntity
import com.armstrang.baeum.data.local.ExamAttemptEntity
import com.armstrang.baeum.data.local.GrammarBookmarkEntity
import com.armstrang.baeum.data.local.QuizRecordEntity
import com.armstrang.baeum.data.local.RomanizationMode
import com.armstrang.baeum.data.local.SpeakingSessionEntity
import com.armstrang.baeum.data.local.UserSettings
import com.armstrang.baeum.data.local.VocabEntity
import com.armstrang.baeum.data.repository.BaeumRepository
import com.armstrang.baeum.data.repository.CurriculumPreferences
import com.armstrang.baeum.data.repository.DataStoreUserPreferencesRepository
import com.armstrang.baeum.data.repository.DayForecastPoint
import com.armstrang.baeum.data.repository.LearningStreakState
import com.armstrang.baeum.data.repository.ThemePreferences
import com.armstrang.baeum.data.repository.UserPreferencesRepository
import com.armstrang.baeum.data.seed.ExamPaperLength
import com.armstrang.baeum.data.seed.ExamType
import com.armstrang.baeum.data.seed.SpeakingDifficulty
import com.armstrang.baeum.data.seed.SpeakingScenario
import com.armstrang.baeum.domain.engagement.BaeumHabitEngine
import com.armstrang.baeum.domain.engagement.CelebrationBannerEvent
import com.armstrang.baeum.domain.engagement.CelebrationKind
import com.armstrang.baeum.domain.engagement.HabitDashboardSnapshot
import com.armstrang.baeum.domain.engagement.SeoulBlitzEngine
import com.armstrang.baeum.domain.engagement.SeoulBlitzState
import com.armstrang.baeum.domain.exam.ActiveExamSession
import com.armstrang.baeum.domain.exam.ExamEngine
import com.armstrang.baeum.domain.exam.ExamReport
import com.armstrang.baeum.domain.exam.ExamSessionMode
import com.armstrang.baeum.domain.fsrs.CardMemoryStage
import com.armstrang.baeum.domain.fsrs.FsrsRating
import com.armstrang.baeum.domain.quiz.ModeProgressStats
import com.armstrang.baeum.domain.quiz.QuizManager
import com.armstrang.baeum.domain.quiz.QuizMode
import com.armstrang.baeum.domain.quiz.QuizSessionState
import com.armstrang.baeum.domain.scoring.LearnerReadinessProfile
import com.armstrang.baeum.domain.scoring.LearningScoringEngine
import com.armstrang.baeum.data.seed.localizedTitle
import com.armstrang.baeum.domain.speaking.ConversationEngine
import com.armstrang.baeum.domain.speaking.ConversationPhase
import com.armstrang.baeum.domain.speaking.FinalSpeakingAssessment
import com.armstrang.baeum.domain.speaking.KoreanPronunciationEvaluator
import com.armstrang.baeum.domain.speaking.LiveConversationState
import com.armstrang.baeum.domain.speaking.PronunciationAttemptResult
import com.armstrang.baeum.domain.speaking.PronunciationDrillCategory
import com.armstrang.baeum.domain.speaking.PronunciationDrillItem
import com.armstrang.baeum.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DashboardSummary(
    val todayWords: Int = 0,
    val dailyGoal: Int = 20,
    val streakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val dueTodayCount: Int = 0,
    val overdueCount: Int = 0,
    val sevenDayForecast: List<DayForecastPoint> = emptyList(),
    val masteredCount: Int = 0,
    val totalVocabCount: Int = 0,
    val totalStudySeconds: Int = 0,
    val quizAccuracyPercent: Int? = null,
    val activePathwayLabel: String = "TOPIK I",
    val activePathwayLearned: Int = 0,
    val activePathwayTotal: Int = 0,
    val recommendedFocus: String = "Start Hangul or TOPIK I flashcards"
)

data class PronunciationPracticeState(
    val drills: List<PronunciationDrillItem> = KoreanPronunciationEvaluator.defaultDrills,
    val selectedCategory: PronunciationDrillCategory? = null,
    val activeDrill: PronunciationDrillItem = KoreanPronunciationEvaluator.defaultDrills.first(),
    val recognitionState: SpeechRecognitionState = SpeechRecognitionState.Idle,
    val lastAttempt: PronunciationAttemptResult? = null,
    val passedDrillIds: Set<String> = emptySet(),
    val totalAttempts: Int = 0,
    val isSpeechServiceAvailable: Boolean = true,
    val isOnDeviceAvailable: Boolean = false
)
