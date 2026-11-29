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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Focus budget: on a 411×891dp phone, the first screen of each tab may show at most
 * N tappables (bottom nav excluded) and M text blocks, so the next action stays obvious.
 * See docs/FOCUS.md. Raise a budget only with a design reason.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ClutterBudgetTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private data class Budget(val tappables: Int, val texts: Int)

    private val budgets = linkedMapOf(
        "home" to Budget(tappables = 7, texts = 18),
        "learn" to Budget(tappables = 6, texts = 20),
        "speak" to Budget(tappables = 6, texts = 20),
        // Exam: recommended exam (2 buttons) + "Other exams" + history toggle.
        "exam" to Budget(tappables = 5, texts = 14),
        // Progress: 4 collapsed detail sections, no buttons competing with the summary.
        "progress" to Budget(tappables = 5, texts = 16),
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
            report.appendLine("$tab: tappables $taps/${budget.tappables}, texts $texts/${budget.texts}")
            if (taps > budget.tappables || texts > budget.texts) ok = false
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
}
