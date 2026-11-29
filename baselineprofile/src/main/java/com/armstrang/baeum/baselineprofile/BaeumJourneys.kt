package com.armstrang.baeum.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

const val PACKAGE = "com.armstrang.baeum"
private const val WAIT_MS = 5_000L

/** Skips onboarding on a fresh install so journeys start from Home. */
fun MacrobenchmarkScope.skipOnboardingIfShown() {
    device.wait(Until.hasObject(By.res("onboarding_skip_button")), 3_000)
    device.findObject(By.res("onboarding_skip_button"))?.click()
    device.wait(Until.hasObject(By.res("nav_tab_home")), WAIT_MS)
}

fun MacrobenchmarkScope.openTab(tag: String) {
    device.findObject(By.res("nav_tab_$tag"))?.click()
    device.waitForIdle()
}

/** Scrolls the main scrollable container of the current screen down and back up. */
fun MacrobenchmarkScope.scrollCurrentScreen() {
    val scrollable = device.findObject(By.scrollable(true)) ?: return
    scrollable.setGestureMargin(device.displayWidth / 6)
    scrollable.fling(Direction.DOWN)
    device.waitForIdle()
    scrollable.fling(Direction.UP)
    device.waitForIdle()
}

/** Container transform: a Home study tool blooms into its screen and back. */
fun MacrobenchmarkScope.openToolAndBack(tag: String) {
    device.findObject(By.res(tag))?.click() ?: return
    device.waitForIdle()
    device.pressBack()
    device.waitForIdle()
}

/** The journeys every learner takes: Home → each tab → scroll. */
fun MacrobenchmarkScope.coreJourney() {
    skipOnboardingIfShown()
    scrollCurrentScreen()
    for (tab in listOf("learn", "speak", "exam", "progress", "home")) {
        openTab(tab)
        scrollCurrentScreen()
    }
    for (tool in listOf("shortcut_words", "shortcut_cards", "shortcut_quiz", "shortcut_grammar")) {
        openToolAndBack(tool)
    }
}
