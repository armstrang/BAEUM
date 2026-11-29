package com.armstrang.baeum

import com.armstrang.baeum.domain.focus.NextStepEngine
import com.armstrang.baeum.domain.focus.NextStepInput
import com.armstrang.baeum.domain.focus.NextStepKind
import org.junit.Assert.assertEquals
import org.junit.Test

class NextStepEngineTest {
    private fun input(
        due: Int = 0, today: Int = 0, goal: Int = 20, lesson: String? = "l1",
        startedToday: Boolean = false, allDone: Boolean = false, mistakes: Int = 0
    ) = NextStepInput(due, today, goal, lesson, "Lesson 1", "Pelajaran 1", 3, startedToday, allDone, mistakes)

    @Test fun heavyDueReviewsWin() = assertEquals(NextStepKind.REVIEW_DUE, NextStepEngine.pick(input(due = 12, mistakes = 9)).kind)
    @Test fun newUserGetsFirstLesson() {
        val s = NextStepEngine.pick(input())
        assertEquals(NextStepKind.CONTINUE_LESSON, s.kind)
        assertEquals("l1", s.lessonId)
    }
    @Test fun mistakesAfterLessonDoneToday() = assertEquals(NextStepKind.REDEEM_MISTAKES, NextStepEngine.pick(input(startedToday = true, mistakes = 6)).kind)
    @Test fun lightDueAfterLesson() = assertEquals(NextStepKind.REVIEW_DUE, NextStepEngine.pick(input(due = 3, startedToday = true)).kind)
    @Test fun goalNotMet() {
        val s = NextStepEngine.pick(input(today = 5, startedToday = true))
        assertEquals(NextStepKind.LEARN_NEW, s.kind)
        assertEquals("Learn 15 more words", s.titleEn)
    }
    @Test fun allDone() = assertEquals(NextStepKind.DONE_FOR_TODAY, NextStepEngine.pick(input(today = 20, allDone = true)).kind)
    @Test fun singularCard() = assertEquals("Review 1 card", NextStepEngine.pick(input(due = 1, startedToday = true)).titleEn)
}
