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

/**
 * Owns the mock/practice exam session state (TOPIK I/II, EPS-TOPIK, Speaking) and its
 * actions. Extracted from BaeumViewModel; the ViewModel exposes the same API by delegating.
 */
class ExamSessionController(
    private val scope: kotlinx.coroutines.CoroutineScope,
    private val repository: BaeumRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val audioController: KoreanAudioController,
    private val allVocab: () -> List<VocabEntity>,
    private val translationLang: () -> String,
    private val onExamStarted: () -> Unit
) {
    private val _activeExam = MutableStateFlow<ActiveExamSession?>(null)
    val activeExam: StateFlow<ActiveExamSession?> = _activeExam.asStateFlow()

    private val _lastExamReport = MutableStateFlow<ExamReport?>(null)
    val lastExamReport: StateFlow<ExamReport?> = _lastExamReport.asStateFlow()

    fun startExam(
        examType: ExamType,
        mode: ExamSessionMode,
        paperLength: ExamPaperLength = ExamPaperLength.STANDARD
    ) {
        audioController.stopSpeaking()
        audioController.resetCapture()
        onExamStarted()
        _activeExam.value = ExamEngine.startExam(
            examType = examType,
            mode = mode,
            allVocab = allVocab(),
            translationLang = translationLang(),
            paperLength = paperLength
        )
        _lastExamReport.value = null
    }

    fun playExamAudio(questionId: String) {
        val session = _activeExam.value ?: return
        if (session.isSubmitted) return
        val q = session.questions.firstOrNull { it.id == questionId } ?: return
        val script = q.audioTranscriptKo ?: return
        if (!session.canPlayAudio(q)) return

        val key = session.audioQuotaKey(q)
        val nextCount = (session.audioPlayCounts[key] ?: 0) + 1
        _activeExam.update { cur ->
            if (cur == null || cur.isSubmitted) cur
            else cur.copy(audioPlayCounts = cur.audioPlayCounts + (key to nextCount))
        }
        audioController.speakKorean(script)
    }

    fun stopExamAudio() {
        audioController.stopSpeaking()
    }

    fun startExamVoiceAnswer() {
        val session = _activeExam.value ?: return
        if (session.isSubmitted || session.currentQuestion?.section != "Speaking") return
        audioController.stopSpeaking()
        audioController.startKoreanListening()
    }

    fun stopExamVoiceAnswer() {
        audioController.stopListening()
    }

    fun selectExamOption(questionId: String, optionIndex: Int) {
        _activeExam.update { session ->
            if (session == null || session.isSubmitted) session
            else {
                val updatedElims = session.eliminatedOptions[questionId]?.minus(optionIndex)
                val nextElimMap = if (updatedElims.isNullOrEmpty()) {
                    session.eliminatedOptions - questionId
                } else {
                    session.eliminatedOptions + (questionId to updatedElims)
                }
                session.copy(
                    selectedOptions = session.selectedOptions + (questionId to optionIndex),
                    eliminatedOptions = nextElimMap
                )
            }
        }
    }

    fun toggleEliminateExamOption(questionId: String, optionIndex: Int) {
        _activeExam.update { session ->
            if (session == null || session.isSubmitted) session
            else {
                val curSet = session.eliminatedOptions[questionId].orEmpty().toMutableSet()
                val added = curSet.add(optionIndex)
                if (!added) curSet.remove(optionIndex)
                val nextElimMap = if (curSet.isEmpty()) {
                    session.eliminatedOptions - questionId
                } else {
                    session.eliminatedOptions + (questionId to curSet)
                }
                val nextSelected = if (added && session.selectedOptions[questionId] == optionIndex) {
                    session.selectedOptions - questionId
                } else {
                    session.selectedOptions
                }
                session.copy(
                    selectedOptions = nextSelected,
                    eliminatedOptions = nextElimMap
                )
            }
        }
    }

    fun updateExamOpenResponse(questionId: String, text: String) {
        _activeExam.update { session ->
            if (session == null || session.isSubmitted) session
            else session.copy(openResponses = session.openResponses + (questionId to text))
        }
    }

    fun updateExamDualBlankResponse(questionId: String, blankG: String, blankN: String) {
        val formatted = ExamEngine.formatDualBlankResponse(blankG, blankN)
        updateExamOpenResponse(questionId, formatted)
    }

    fun toggleExamFlag(questionId: String) {
        _activeExam.update { session ->
            if (session == null || session.isSubmitted) session
            else {
                val flags = session.flaggedQuestionIds.toMutableSet()
                if (!flags.add(questionId)) flags.remove(questionId)
                session.copy(flaggedQuestionIds = flags)
            }
        }
    }

    fun jumpToExamQuestion(index: Int) {
        audioController.stopSpeaking()
        audioController.resetCapture()
        _activeExam.update { session ->
            if (session == null) null
            else if (!session.isQuestionAccessible(index)) session
            else session.copy(currentIndex = index.coerceIn(0, session.questions.lastIndex.coerceAtLeast(0)))
        }
    }

    fun enterExamPeriodTransition() {
        audioController.stopSpeaking()
        audioController.resetCapture()
        _activeExam.update { session ->
            if (session == null) null else ExamEngine.enterPeriodTransition(session)
        }
    }

    fun startNextExamPeriod() {
        audioController.stopSpeaking()
        audioController.resetCapture()
        _activeExam.update { session ->
            if (session == null) null else ExamEngine.startNextPeriod(session)
        }
    }

    fun abandonActiveExam() {
        audioController.stopSpeaking()
        audioController.resetCapture()
        _activeExam.value = null
    }

    fun submitActiveExam(): ExamReport? {
        val session = _activeExam.value ?: return null
        if (session.isSubmitted) return _lastExamReport.value

        audioController.stopSpeaking()
        audioController.resetCapture()

        val report = ExamEngine.gradeSession(
            session = session,
            translationLang = translationLang()
        )
        _activeExam.value = session.copy(isSubmitted = true, awaitingPeriodTransition = false)
        _lastExamReport.value = report

        scope.launch {
            val now = System.currentTimeMillis()
            val serializedSections = report.sectionScores.joinToString("||") { "${it.sectionName}::${it.earned}::${it.max}" }
            repository.saveExamAttempt(
                ExamAttemptEntity(
                    examType = report.examType.name,
                    mode = report.mode.name,
                    totalScore = report.totalScore,
                    maxScore = report.maxScore,
                    sectionScoresSerialized = serializedSections,
                    estimatedLevel = report.estimatedLevel,
                    analysisSummary = report.analysisSummary,
                    wrongCount = report.questionReviews.count { !it.isCorrect },
                    totalQuestions = report.questionReviews.size,
                    durationSec = report.durationSec,
                    timestampEpochMs = now,
                    dayKey = BaeumRepository.localDayKey(now)
                )
            )
            val examXp = if (report.mode == ExamSessionMode.MOCK) {
                BaeumHabitEngine.EXAM_MOCK_XP
            } else {
                BaeumHabitEngine.EXAM_PRACTICE_XP
            }
            userPreferencesRepository.awardXp(examXp)
        }
        return report
    }
}
