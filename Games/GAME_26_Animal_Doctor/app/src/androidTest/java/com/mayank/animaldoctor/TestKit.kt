package com.mayank.animaldoctor

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) { wait(tag); runCatching { rule.onAllNodesWithTag(tag)[0].performScrollTo() }; rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }

    /** Does the next [steps] steps right, keeping a copy of the visit ([shadow]) in step. */
    fun treat(shadow: Visit, steps: Int = Int.MAX_VALUE) {
        var k = 0
        while (!shadow.done && k < steps) {
            val s = shadow.step!!
            tap("tool_${s.tool.name}"); shadow.pick(s.tool); wait("held_${s.tool.name}")
            repeat(s.taps) { tap("spot_${s.spot.name}"); shadow.use(s.spot) }
            wait("step_${shadow.at}"); k++
        }
    }
}
