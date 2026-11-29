package com.armstrang.baeum.domain.exam

import com.armstrang.baeum.data.local.VocabEntity
import com.armstrang.baeum.data.seed.EpsAndSpeakingMockBank
import com.armstrang.baeum.data.seed.ExamPaperLength
import com.armstrang.baeum.data.seed.ExamQuestion
import com.armstrang.baeum.data.seed.ExamType
import com.armstrang.baeum.data.seed.Topik1MockBank
import com.armstrang.baeum.data.seed.Topik2MockBank
import com.armstrang.baeum.domain.scoring.KoreanRegisterTarget
import com.armstrang.baeum.domain.scoring.LearningScoringEngine
import com.armstrang.baeum.domain.scoring.LetterGrade
import com.armstrang.baeum.domain.scoring.OpenResponseRubricScore
import kotlin.math.roundToInt
import kotlin.random.Random

enum class ExamSessionMode(val label: String) {
    PRACTICE("Practice mode"),
    MOCK("Mock exam")
}

data class ExamCutoffBand(
    val label: String,
    val minScore: Int,
    val achieved: Boolean
)

data class ActiveExamSession(
    val examType: ExamType,
    val mode: ExamSessionMode,
    val questions: List<ExamQuestion>,
    val currentIndex: Int = 0,
    val selectedOptions: Map<String, Int> = emptyMap(),
    val openResponses: Map<String, String> = emptyMap(),
    val flaggedQuestionIds: Set<String> = emptySet(),
    val startedAtEpochMs: Long = System.currentTimeMillis(),
    val deadlineEpochMs: Long = System.currentTimeMillis() + (examType.mockDurationMinutes * 60_000L),
    val isSubmitted: Boolean = false,
    val paperLength: ExamPaperLength = ExamPaperLength.STANDARD,
    val eliminatedOptions: Map<String, Set<Int>> = emptyMap(),
    val audioPlayCounts: Map<String, Int> = emptyMap(),
    val activePeriod: Int = 1,
    val totalPeriods: Int = 1,
    val awaitingPeriodTransition: Boolean = false,
    val period1DurationMinutes: Int = examType.mockDurationMinutes,
    val period2DurationMinutes: Int = 0
) {
    val currentQuestion: ExamQuestion? get() = questions.getOrNull(currentIndex)

    val activePeriodIndices: List<Int>
        get() = if (mode == ExamSessionMode.MOCK && totalPeriods > 1) {
            questions.indices.filter { questions[it].period == activePeriod }
        } else {
            questions.indices.toList()
        }

    fun isQuestionAnswered(q: ExamQuestion): Boolean {
        return if (q.isOpenEnded) {
            val raw = openResponses[q.id].orEmpty()
            if (q.dualBlanks) {
                val (g, n) = ExamEngine.parseDualBlankResponse(raw)
                g.isNotBlank() || n.isNotBlank()
            } else {
                raw.isNotBlank()
            }
        } else {
            selectedOptions.containsKey(q.id)
        }
    }

    val answeredCount: Int get() = questions.count { isQuestionAnswered(it) }

    val activePeriodAnsweredCount: Int
        get() = activePeriodIndices.count { isQuestionAnswered(questions[it]) }

    fun isQuestionAccessible(index: Int): Boolean {
        if (index !in questions.indices) return false
        if (mode == ExamSessionMode.MOCK && totalPeriods > 1) {
            return questions[index].period == activePeriod
        }
        return true
    }

    fun isQuestionLocked(index: Int): Boolean {
        if (index !in questions.indices) return true
        return mode == ExamSessionMode.MOCK && totalPeriods > 1 && questions[index].period < activePeriod
    }

    fun audioQuotaKey(q: ExamQuestion): String = q.sharedGroupId ?: q.id

    fun audioPlaysUsed(q: ExamQuestion): Int = audioPlayCounts[audioQuotaKey(q)] ?: 0

    /**
     * Returns null in Practice mode (unlimited replays), or remaining plays (0..maxAudioPlaysInMock) in Mock mode.
     */
    fun remainingAudioPlays(q: ExamQuestion): Int? {
        if (q.audioTranscriptKo == null) return 0
        if (mode == ExamSessionMode.PRACTICE) return null
        return (q.maxAudioPlaysInMock - audioPlaysUsed(q)).coerceAtLeast(0)
    }

    fun canPlayAudio(q: ExamQuestion): Boolean {
        if (q.audioTranscriptKo == null) return false
        val remaining = remainingAudioPlays(q)
        return remaining == null || remaining > 0
    }

    fun previousAccessibleIndex(): Int? {
        val pos = activePeriodIndices.indexOf(currentIndex)
        return if (pos > 0) activePeriodIndices[pos - 1] else null
    }

    fun nextAccessibleIndex(): Int? {
        val pos = activePeriodIndices.indexOf(currentIndex)
        return if (pos >= 0 && pos < activePeriodIndices.lastIndex) activePeriodIndices[pos + 1] else null
    }

    val isLastInActivePeriod: Boolean
        get() = nextAccessibleIndex() == null

    val hasNextPeriod: Boolean
        get() = mode == ExamSessionMode.MOCK && activePeriod < totalPeriods
}

data class ExamSectionScore(
    val sectionName: String,
    val earned: Int,
    val max: Int,
    val isEstimated: Boolean = false,
    val correctCount: Int = 0,
    val totalCount: Int = 0
)

data class ExamTierAccuracy(
    val tierLabel: String,
    val correct: Int,
    val total: Int,
    val percent: Int
)

data class ExamQuestionReview(
    val question: ExamQuestion,
    val selectedOptionIndex: Int?,
    val openResponseText: String?,
    val isCorrect: Boolean,
    val earnedWeight: Double = if (isCorrect) question.pointWeight.toDouble() else 0.0,
    val rubricScore: OpenResponseRubricScore? = null
)

data class ExamReport(
    val examType: ExamType,
    val mode: ExamSessionMode,
    val totalScore: Int,
    val maxScore: Int,
    val estimatedLevel: String,
    val sectionScores: List<ExamSectionScore>,
    val analysisSummary: String,
    val questionReviews: List<ExamQuestionReview>,
    val durationSec: Int,
    val accuracyPercent: Int = 0,
    val avgSecondsPerQuestion: Int = 0,
    val pacingNote: String = "",
    val grade: LetterGrade = LetterGrade.B,
    val tierBreakdowns: List<ExamTierAccuracy> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val cutoffLadder: List<ExamCutoffBand> = emptyList(),
    val paperLength: ExamPaperLength = ExamPaperLength.STANDARD
)
