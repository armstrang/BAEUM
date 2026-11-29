package com.armstrang.baeum

import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.armstrang.baeum.ui.components.PrimaryActionKey
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Focus rules (docs/FOCUS.md), checked on every tab of a 411×891dp phone:
 *  1. At most ONE filled primary button on the whole screen, so the next action is obvious.
 *  2. No row of more than [MAX_EQUAL_IN_ROW] equal-sized tappables side by side.
 *  3. A loose first-screen budget of tappables / text blocks (bottom nav excluded) that
 *     catches regressions without forcing screens to look empty. Raise only with a reason.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ClutterBudgetTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private data class Budget(val tappables: Int, val texts: Int)

    private val budgets = linkedMapOf(
        "home" to Budget(tappables = BUDGET_HOME_TAPS, texts = BUDGET_HOME_TEXTS),
        "learn" to Budget(tappables = BUDGET_LEARN_TAPS, texts = BUDGET_LEARN_TEXTS),
        "speak" to Budget(tappables = BUDGET_SPEAK_TAPS, texts = BUDGET_SPEAK_TEXTS),
        "exam" to Budget(tappables = BUDGET_EXAM_TAPS, texts = BUDGET_EXAM_TEXTS),
        "progress" to Budget(tappables = BUDGET_PROGRESS_TAPS, texts = BUDGET_PROGRESS_TEXTS),
    )

    private fun waitFor(tag: String, seconds: Int = 40): Boolean {
        repeat(seconds) {
            if (rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) return true
            Thread.sleep(300)
            rule.mainClock.advanceTimeBy(1_000)
        }
        return false
    }

    @Test
    fun firstScreenStaysWithinFocusBudget() {
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(4_000)
        repeat(3) {
            if (!waitFor("onboarding_skip_button", 6)) return@repeat
            rule.mainClock.advanceTimeBy(1_000)
            rule.onNodeWithTag("onboarding_skip_button").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            if (waitFor("nav_tab_home")) return@repeat
        }
        val report = StringBuilder()
        var ok = true
        for ((tab, budget) in budgets) {
            rule.onAllNodesWithTag("nav_tab_$tab")[0].performClick()
            rule.mainClock.advanceTimeBy(3_000)
            // Merged tree = items as a user (and TalkBack) perceives them; a card or header row counts once.
            val root = rule.onRoot(useUnmergedTree = false).fetchSemanticsNode()
            val viewportBottom = root.size.height
            val nodes = mutableListOf<SemanticsNode>()
            fun walk(n: SemanticsNode) { nodes += n; n.children.forEach(::walk) }
            walk(root)
            fun visible(n: SemanticsNode) = n.boundsInRoot.top < viewportBottom && n.boundsInRoot.bottom > 0 && n.boundsInRoot.width > 0f
            fun isNav(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("nav_tab_") == true
            val taps = nodes.count { it.config.getOrNull(SemanticsActions.OnClick) != null && visible(it) && !isNav(it) }
            val texts = nodes.count { it.config.getOrNull(SemanticsProperties.Text) != null && visible(it) && !it.isInNav() }
            // Rule 1: whole screen (not only the first viewport).
            val primaries = nodes.count { it.config.getOrNull(PrimaryActionKey) == true }
            // Rule 2: group visible tappables by row (same top & height, ±2px).
            val tapNodes = nodes.filter { it.config.getOrNull(SemanticsActions.OnClick) != null && visible(it) && !isNav(it) }
            val widestRow = tapNodes
                .groupBy { Triple((it.boundsInRoot.top / 4).toInt(), (it.boundsInRoot.height / 4).toInt(), (it.boundsInRoot.width / 4).toInt()) }
                .values.maxOfOrNull { it.size } ?: 0
            report.appendLine("$tab: primary $primaries/1, equal-in-row $widestRow/$MAX_EQUAL_IN_ROW, tappables $taps/${budget.tappables}, texts $texts/${budget.texts}")
            if (primaries > 1 || widestRow > MAX_EQUAL_IN_ROW || taps > budget.tappables || texts > budget.texts) ok = false
        }
        println(report)
        assertTrue("Focus budget exceeded:\n$report", ok)
    }

    private fun SemanticsNode.isInNav(): Boolean {
        var p: SemanticsNode? = this
        while (p != null) {
            if (p.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("nav_tab_") == true) return true
            p = p.parent
        }
        return false
    }

    private companion object {
        // Four shortcut tiles on Home is the widest intended row.
        const val MAX_EQUAL_IN_ROW = 4
        // Measured Nov 2026 (home 9/32, learn 6/12, speak 6/11, exam 6/19, progress 5/16) + headroom.
        const val BUDGET_HOME_TAPS = 11; const val BUDGET_HOME_TEXTS = 36
        const val BUDGET_LEARN_TAPS = 8; const val BUDGET_LEARN_TEXTS = 16
        const val BUDGET_SPEAK_TAPS = 8; const val BUDGET_SPEAK_TEXTS = 15
        const val BUDGET_EXAM_TAPS = 8; const val BUDGET_EXAM_TEXTS = 24
        const val BUDGET_PROGRESS_TAPS = 7; const val BUDGET_PROGRESS_TEXTS = 20
    }
}
