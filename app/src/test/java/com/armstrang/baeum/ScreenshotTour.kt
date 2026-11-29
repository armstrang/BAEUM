package com.armstrang.baeum

import androidx.compose.ui.test.performSemanticsAction
import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Dev-only visual tour: renders the real app on the JVM and writes PNGs to
 * build/screenshots/. Skipped unless -Dbaeum.screenshots=true (keeps CI fast).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTour {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val outDir = File(System.getProperty("baeum.screenshotDir") ?: "build/screenshots").apply { mkdirs() }

    private fun waitFor(tag: String, maxSeconds: Int = 20): Boolean {
        repeat(maxSeconds) {
            if (rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) return true
            Thread.sleep(300) // let real IO (first-run DB seeding) progress
            rule.mainClock.advanceTimeBy(1_000)
        }
        return false
    }

    private fun skipOnboarding() {
        repeat(3) {
            if (!waitFor("onboarding_skip_button", 6)) return@repeat
            rule.mainClock.advanceTimeBy(1_000)
            rule.onNodeWithTag("onboarding_skip_button").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            if (waitFor("nav_tab_home", 40)) return@repeat
        }
        rule.mainClock.advanceTimeBy(2_000)
    }

    private fun shot(name: String, settleMs: Long = 1_500) {
        rule.mainClock.advanceTimeBy(settleMs)
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(android.graphics.Canvas(bmp)) }
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun runTour(prefix: String, lang: String) {
        assumeTrue(System.getProperty("baeum.screenshots") == "true")
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(4_000)
        runCatching { rule.onNodeWithTag("onboarding_lang_$lang").performClick() }
        rule.mainClock.advanceTimeBy(1_000)
        shot("${prefix}_00_onboarding")
        skipOnboarding()
        shot("${prefix}_01_home")
        for (tab in listOf("speak", "learn", "exam", "progress", "home")) {
            runCatching { rule.onAllNodesWithTag("nav_tab_$tab")[0].performClick() }
            rule.mainClock.advanceTimeBy(3_000)
            shot("${prefix}_tab_$tab")
        }
    }

    @Test
    fun tourLightSettings() {
        assumeTrue(System.getProperty("baeum.screenshots") == "true")
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(4_000)
        skipOnboarding()
        rule.onAllNodesWithTag("settings_icon_button")[0].performClick()
        rule.mainClock.advanceTimeBy(2_000)
        shot("light_settings_before")
        // DARK -> LIGHT (or SYSTEM -> DARK -> LIGHT)
        repeat(2) {
            rule.onNodeWithTag("settings_theme_row").performClick()
            rule.mainClock.advanceTimeBy(1_500)
        }
        shot("light_settings")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.mainClock.advanceTimeBy(3_000)
        for (tab in listOf("home", "learn", "speak", "exam", "progress")) {
            runCatching { rule.onAllNodesWithTag("nav_tab_$tab")[0].performClick() }
            rule.mainClock.advanceTimeBy(3_000)
            shot("light_tab_$tab")
        }
    }

    /** Mid-flight frames of the Home → Flashcards container transform and the tab glide. */
    @Test
    fun tourTransitions() {
        assumeTrue(System.getProperty("baeum.screenshots") == "true")
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(4_000)
        skipOnboarding()
        rule.onNodeWithTag("shortcut_cards").performClick()
        for (ms in listOf(48L, 96L, 160L, 600L)) {
            rule.mainClock.advanceTimeBy(if (ms == 48L) 48L else ms - listOf(48L, 96L, 160L, 600L)[listOf(48L, 96L, 160L, 600L).indexOf(ms) - 1])
            shot("trans_card_${ms}ms", settleMs = 0)
        }
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.mainClock.advanceTimeBy(1_500)
        rule.onAllNodesWithTag("nav_tab_exam")[0].performClick()
        for (ms in listOf(64L, 128L)) {
            rule.mainClock.advanceTimeBy(64L)
            shot("trans_tab_${ms}ms", settleMs = 0)
        }
    }

    /** Accessibility check: Home at 200% font size — the next-step button must stay on screen. */
    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi", fontScale = 2.0f)
    fun tourLargeText() {
        assumeTrue(System.getProperty("baeum.screenshots") == "true")
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(4_000)
        skipOnboarding()
        shot("a11y_home_font200")
    }

    /** Whole Home and Exam pages on a very tall canvas (review layout below the fold). */
    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h2000dp-xxhdpi")
    fun tourFullPages() {
        assumeTrue(System.getProperty("baeum.screenshots") == "true")
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(4_000)
        runCatching { rule.onNodeWithTag("onboarding_lang_ID").performClick() }
        rule.mainClock.advanceTimeBy(1_000)
        skipOnboarding()
        shot("full_home")
        rule.onAllNodesWithTag("nav_tab_exam")[0].performClick()
        shot("full_exam", settleMs = 3_000)
        rule.onAllNodesWithTag("nav_tab_home")[0].performClick()
        rule.mainClock.advanceTimeBy(3_000)
        runCatching { rule.onNodeWithTag("home_beginner_syllabus_card").performClick() }
        shot("full_syllabus", settleMs = 3_000)
    }

    @Test
    fun tourEnglish() = runTour("en", "EN")

    @Test
    fun tourIndonesian() = runTour("id", "ID")
}
