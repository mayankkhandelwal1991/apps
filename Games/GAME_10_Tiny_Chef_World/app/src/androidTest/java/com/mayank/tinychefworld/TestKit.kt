package com.mayank.tinychefworld

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) { wait(tag); rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 250)) }

    /** Cooks one order the way the recipe says (the level is the same every time, so the test knows it). */
    fun cook(o: Order) {
        for (ing in o.layers) { tap("ing_${ing.name}"); pass(if (ing.cook) 1_600 else 700) }
        pass(3_500)
    }
}
