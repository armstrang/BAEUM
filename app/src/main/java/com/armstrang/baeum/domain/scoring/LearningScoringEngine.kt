package com.armstrang.baeum.domain.scoring

import com.armstrang.baeum.data.local.ExamAttemptEntity
import com.armstrang.baeum.data.local.QuizRecordEntity
import com.armstrang.baeum.data.local.SpeakingSessionEntity
import com.armstrang.baeum.data.local.VocabEntity
import com.armstrang.baeum.domain.fsrs.CardMemoryStage
import com.armstrang.baeum.domain.fsrs.FsrsRating
import com.armstrang.baeum.domain.fsrs.FsrsScheduler
import com.armstrang.baeum.domain.hangul.HangulUnicodeEngine
import com.armstrang.baeum.domain.hangul.KoreanLinguisticsEngine
import kotlin.math.min
import kotlin.math.roundToInt

enum class LetterGrade(val label: String, val summary: String) {
    S("S", "Mastery level"),
    A("A", "Strong proficiency"),
    B("B", "Solid progress"),
    C("C", "Building foundations"),
    D("D", "Needs focused review");

    companion object {
        fun fromScore(score0To100: Int): LetterGrade = when {
            score0To100 >= 92 -> S
            score0To100 >= 82 -> A
            score0To100 >= 70 -> B
            score0To100 >= 55 -> C
            else -> D
        }
    }
}

enum class KoreanRegisterTarget {
    FORMAL_WRITTEN, // TOPIK II essay: -(으)ㄴ/는다, -이다, -된다 (also accepts 합니다체)
    FORMAL_POLITE,  // 합니다체 (-ㅂ/습니다, -ㅂ/습니까)
    POLITE_EVERYDAY // 해요체 (-아요/어요, -세요) or 합니다체
}

data class OpenResponseRubricScore(
    val totalRatio: Double,       // 0.0..1.0
    val relevanceScore: Int,      // 0..100
    val completenessScore: Int,   // 0..100
    val grammarScore: Int,        // 0..100
    val registerScore: Int,       // 0..100
    val hangulCharCount: Int,
    val keywordMatches: Int,
    val feedback: String,
    val totalCharCountWithSpaces: Int = hangulCharCount
)

data class JamoAnswerEvaluation(
    val isCorrect: Boolean,
    val similarity: Double,       // 0.0..1.0 Jamo-level similarity
    val isNearMiss: Boolean,
    val feedbackHint: String
)

data class FlashcardRatingOutcome(
    val vocabId: String,
    val hangul: String,
    val rating: FsrsRating,
    val stabilityBefore: Double,
    val stabilityAfter: Double,
    val lapsesAfter: Int,
    val stageBefore: String,
    val stageAfter: String
)

data class FlashcardSessionEvaluation(
    val totalReviews: Int,
    val againCount: Int,
    val hardCount: Int,
    val goodCount: Int,
    val easyCount: Int,
    val recallRatePercent: Int,
    val avgStabilityGainDays: Double,
    val newlyMasteredCount: Int,
    val leechWarnings: List<String>,
    val masteryScore: Int,
    val grade: LetterGrade,
    val avgSecondsPerCard: Int,
    val recommendation: String
)

data class QuizAnswerTelemetry(
    val questionId: String,
    val skillTag: String,
    val difficultyLevel: Int,
    val points: Int,
    val isCorrect: Boolean,
    val jamoSimilarity: Double = if (isCorrect) 1.0 else 0.0
)

data class SkillAccuracyBreakdown(
    val skillTag: String,
    val correct: Int,
    val total: Int,
    val accuracyPercent: Int
)

data class QuizSessionEvaluation(
    val totalQuestions: Int,
    val correctCount: Int,
    val rawAccuracyPercent: Int,
    val earnedPoints: Int,
    val maxPoints: Int,
    val weightedMasteryScore: Int, // 0..100 including difficulty weight & streak bonus
    val maxStreak: Int,
    val avgSecondsPerQuestion: Int,
    val grade: LetterGrade,
    val skillBreakdowns: List<SkillAccuracyBreakdown>,
    val weakestSkill: String?,
    val recommendation: String
)

data class LearnerReadinessProfile(
    val overallReadiness: Int,       // 0..100 composite index
    val vocabRetentionScore: Int,    // 0..100 from FSRS retrievability & mastery ratio
    val quizMasteryScore: Int,       // 0..100 from recent quiz accuracy
    val examReadinessScore: Int,     // 0..100 from mock exam scores
    val speakingFluencyScore: Int,   // 0..100 from speaking evaluations
    val estimatedPracticeTier: String,
    val leechCount: Int,
    val avgRetrievabilityPercent: Int,
    val nextRecommendedFocus: String,
    val estimatedPracticeTierId: String = estimatedPracticeTier,
    val nextRecommendedFocusId: String = nextRecommendedFocus
)
