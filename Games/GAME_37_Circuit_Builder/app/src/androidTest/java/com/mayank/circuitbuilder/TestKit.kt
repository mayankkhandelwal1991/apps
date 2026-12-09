package com.mayank.circuitbuilder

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

    fun cell(shadow: Board, r: Int, c: Int) { val before = shadow.taps; tap("cell_${r}_$c"); shadow.tap(r, c); if (shadow.taps != before) wait("taps_${shadow.taps}") }

    /** Turns every loop wire into place; closes the switch last when [closeSwitch]. */
    fun wireUp(shadow: Board, closeSwitch: Boolean = true) {
        for (r in 0 until shadow.rows) for (c in 0 until shadow.cols) { val t = shadow.at(r, c); if (t.target >= 0) repeat(t.need()) { cell(shadow, r, c) } }
        if (closeSwitch) for (r in 0 until shadow.rows) for (c in 0 until shadow.cols) if (shadow.at(r, c).kind == Kind.SWITCH && !shadow.at(r, c).closed) cell(shadow, r, c)
    }
}
