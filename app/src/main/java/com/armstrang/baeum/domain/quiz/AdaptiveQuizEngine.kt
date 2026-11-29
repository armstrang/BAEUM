package com.armstrang.baeum.domain.quiz

import com.armstrang.baeum.data.local.VocabEntity
import com.armstrang.baeum.data.seed.KoreanGrammarSeed
import com.armstrang.baeum.domain.fsrs.FsrsScheduler
import com.armstrang.baeum.domain.hangul.HangulUnicodeEngine
import com.armstrang.baeum.domain.hangul.KoreanLinguisticsEngine
import com.armstrang.baeum.domain.scoring.JamoAnswerEvaluation
import com.armstrang.baeum.domain.scoring.LearningScoringEngine
import kotlin.math.abs
import kotlin.random.Random

enum class QuizMode(
    val title: String,
    val subtitle: String,
    val shortBadge: String
) {
    RECALL("Recall", "Vocabulary recall", "Vocab"),
    SENTENCE_ARRANGEMENT("Arrange", "Sentence arrangement", "어순"),
    LISTENING("Listening", "Audio recognition", "Audio"),
    BATCHIM("Batchim", "Final consonants", "받침"),
    SENTENCE("Sentence", "Fill in the blank", "Context"),
    GRAMMAR("Grammar", "Grammar patterns", "문법"),
    MIXED("Mixed Quiz", "Adaptive practice", "Adaptive"),
    WRITING("Writing", "Type Korean words", "Typing"),
    CONJUGATION("Conjugation", "Verb transformation", "활용")
}

data class QuizQuestion(
    val id: String,
    val vocabId: String?,
    val mode: QuizMode,
    val promptLabel: String,
    val stimulusText: String,
    val audioTextKo: String? = null,
    val options: List<String> = emptyList(), // Scrambled tokens for SENTENCE_ARRANGEMENT; empty for Writing
    val correctAnswer: String,
    val isTypingMode: Boolean = false,
    val isArrangementMode: Boolean = false,
    val arrangedTokens: List<String> = emptyList(), // Expected Korean token order for SENTENCE_ARRANGEMENT
    val explanationKo: String,
    val explanationTranslation: String,
    val difficultyLevel: Int = 1, // 1 = Foundation (10 pts), 2 = Intermediate (15 pts), 3 = Challenge (20 pts)
    val points: Int = 10,
    val skillTag: String = mode.title
)
