package com.armstrang.baeum.domain.focus

/** What Home should push the learner to do right now — exactly one thing. */
enum class NextStepKind { REVIEW_DUE, CONTINUE_LESSON, REDEEM_MISTAKES, LEARN_NEW, DONE_FOR_TODAY }

data class NextStepInput(
    val dueCount: Int,
    val todayWords: Int,
    val dailyGoal: Int,
    val nextLessonId: String?,
    val nextLessonTitleEn: String?,
    val nextLessonTitleId: String?,
    val nextLessonMinutes: Int,
    val lessonStartedToday: Boolean,
    val allLessonsDone: Boolean,
    val mistakeCount: Int,
    val nextLessonNumber: Int = 0,
)

data class NextStep(
    val kind: NextStepKind,
    val titleEn: String,
    val titleId: String,
    val reasonEn: String,
    val reasonId: String,
    val ctaEn: String,
    val ctaId: String,
    val etaMinutes: Int,
    /** Lesson to open for CONTINUE_LESSON. */
    val lessonId: String? = null,
)

/**
 * Picks the single most valuable action, in this order:
 * 1. many due reviews (≥ 10) — forgetting is happening now;
 * 2. the next syllabus lesson (structured progress);
 * 3. a full mistake vault (≥ 5) — fix weak spots;
 * 4. some due reviews (1–9) or daily goal not met — learn/review a few words;
 * 5. done for today.
 * Pure and deterministic, so it is unit-tested and cheap to recompute.
 */
object NextStepEngine {
    private const val HEAVY_DUE = 10
    private const val VAULT_THRESHOLD = 5
    private const val SECONDS_PER_REVIEW = 12

    fun pick(i: NextStepInput): NextStep {
        val reviewMinutes = ((i.dueCount * SECONDS_PER_REVIEW) / 60).coerceAtLeast(1)
        if (i.dueCount >= HEAVY_DUE) return review(i.dueCount, reviewMinutes)

        if (!i.allLessonsDone && i.nextLessonId != null && !i.lessonStartedToday) {
            return NextStep(
                kind = NextStepKind.CONTINUE_LESSON,
                titleEn = i.nextLessonTitleEn ?: "Next lesson",
                titleId = i.nextLessonTitleId ?: "Pelajaran berikutnya",
                reasonEn = (if (i.nextLessonNumber > 0) "Lesson ${i.nextLessonNumber}" else "Next lesson") + " · ~${i.nextLessonMinutes} min",
                reasonId = (if (i.nextLessonNumber > 0) "Pelajaran ${i.nextLessonNumber}" else "Pelajaran berikutnya") + " · ~${i.nextLessonMinutes} menit",
                ctaEn = "Start lesson",
                ctaId = "Mulai pelajaran",
                etaMinutes = i.nextLessonMinutes,
                lessonId = i.nextLessonId
            )
        }

        if (i.mistakeCount >= VAULT_THRESHOLD) {
            return NextStep(
                kind = NextStepKind.REDEEM_MISTAKES,
                titleEn = "Fix ${i.mistakeCount} mistakes",
                titleId = "Perbaiki ${i.mistakeCount} kesalahan",
                reasonEn = "Turn weak spots into strengths · ~3 min",
                reasonId = "Ubah titik lemah jadi kekuatan · ~3 menit",
                ctaEn = "Start review",
                ctaId = "Mulai ulang",
                etaMinutes = 3
            )
        }

        if (i.dueCount > 0) return review(i.dueCount, reviewMinutes)

        if (i.todayWords < i.dailyGoal) {
            val left = i.dailyGoal - i.todayWords
            return NextStep(
                kind = NextStepKind.LEARN_NEW,
                titleEn = "Learn $left more words",
                titleId = "Pelajari $left kata lagi",
                reasonEn = "${i.todayWords} of ${i.dailyGoal} done today",
                reasonId = "${i.todayWords} dari ${i.dailyGoal} selesai hari ini",
                ctaEn = "Continue",
                ctaId = "Lanjutkan",
                etaMinutes = ((left * SECONDS_PER_REVIEW) / 60).coerceAtLeast(1)
            )
        }

        return NextStep(
            kind = NextStepKind.DONE_FOR_TODAY,
            titleEn = "You're done for today",
            titleId = "Target hari ini selesai",
            reasonEn = "Come back tomorrow, or play a 60-second Blitz",
            reasonId = "Kembali besok, atau main Blitz 60 detik",
            ctaEn = "Play Blitz",
            ctaId = "Main Blitz",
            etaMinutes = 1
        )
    }

    private fun review(due: Int, minutes: Int) = NextStep(
        kind = NextStepKind.REVIEW_DUE,
        titleEn = "Review $due ${if (due == 1) "card" else "cards"}",
        titleId = "Ulas $due kartu",
        reasonEn = "Due today · ~$minutes min",
        reasonId = "Jatuh tempo hari ini · ~$minutes menit",
        ctaEn = "Start review",
        ctaId = "Mulai ulas",
        etaMinutes = minutes
    )
}
