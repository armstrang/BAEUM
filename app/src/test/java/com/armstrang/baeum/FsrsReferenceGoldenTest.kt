package com.armstrang.baeum

import com.armstrang.baeum.domain.fsrs.CardMemoryStage
import com.armstrang.baeum.domain.fsrs.FsrsCardSnapshot
import com.armstrang.baeum.domain.fsrs.FsrsRating
import com.armstrang.baeum.domain.fsrs.FsrsScheduler
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Golden values computed independently from the published FSRS-5 formulas with the
 * 19 FSRS-5 default parameters (py-fsrs / ts-fsrs defaults).
 */
class FsrsReferenceGoldenTest {

    private val tol = 1e-3

    @Test
    fun usesTheNineteenFsrs5Defaults() {
        assertEquals(19, FsrsScheduler.w.size)
        assertEquals(3.173, FsrsScheduler.w[2], 1e-9)
        assertEquals(0.6621, FsrsScheduler.w[18], 1e-9)
    }

    @Test
    fun initialDifficulty_matchesFsrs5() {
        assertEquals(7.1949, FsrsScheduler.initDifficulty(FsrsRating.AGAIN), tol)
        assertEquals(5.282434, FsrsScheduler.initDifficulty(FsrsRating.GOOD), tol)
        assertEquals(3.224502, FsrsScheduler.initDifficulty(FsrsRating.EASY), tol)
    }

    @Test
    fun nextDifficulty_appliesLinearDampingAndMeanReversionToEasy() {
        val d0Good = FsrsScheduler.initDifficulty(FsrsRating.GOOD)
        assertEquals(6.796933, FsrsScheduler.nextDifficulty(d0Good, FsrsRating.AGAIN), tol)
        assertEquals(4.510986, FsrsScheduler.nextDifficulty(d0Good, FsrsRating.EASY), tol)
    }

    @Test
    fun reviewAtNinetyPercentRetrievability_matchesReferenceStability() {
        val dayMs = 86_400_000L
        val s = 3.173
        val last = 1_700_000_000_000L
        // With DECAY = -0.5 and FACTOR = 19/81, R = 0.9 exactly when elapsed days == S.
        val now = last + (s * dayMs).toLong()
        val card = FsrsCardSnapshot(
            stability = s,
            difficulty = FsrsScheduler.initDifficulty(FsrsRating.GOOD),
            reps = 1,
            stage = CardMemoryStage.REVIEW,
            lastReviewEpochMs = last
        )
        val good = FsrsScheduler.schedule(card, FsrsRating.GOOD, now)
        assertEquals(11.13126, good.nextState.stability, 1e-2)
        val again = FsrsScheduler.schedule(card, FsrsRating.AGAIN, now)
        assertEquals(1.066878, again.nextState.stability, 1e-2)
    }
}
