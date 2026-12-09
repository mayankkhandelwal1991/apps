package com.mayank.towerstack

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

/** The swing runs on a frame loop, so tests hold the clock and step it. */
@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun step(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle() }
    fun wait(tag: String, ms: Long = 20_000) {
        if (rule.mainClock.autoAdvance) { rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms); return }
        var k = 0L; while (!has(tag) && k < ms / 50) { step(50); k++ }
        check(has(tag)) { "'$tag' did not appear within ${ms}ms of game time" }
    }
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) { wait(tag); runCatching { rule.onAllNodesWithTag(tag)[0].performScrollTo() }; rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }
    fun enter(tag: String) { rule.mainClock.autoAdvance = false; tap(tag); wait("stack") }
    fun release() { rule.mainClock.autoAdvance = true }

    /** Waits (in game time, 16 ms steps) for the block to line up, then drops it. */
    fun dropAligned() {
        var k = 0; while (!has("aligned") && k++ < 600) step(16)
        check(has("aligned")) { "never lined up" }
        tap("stack"); step(400)
    }
    /** Drops right away, wherever the block is. */
    fun dropNow() { tap("stack"); step(400) }
}
