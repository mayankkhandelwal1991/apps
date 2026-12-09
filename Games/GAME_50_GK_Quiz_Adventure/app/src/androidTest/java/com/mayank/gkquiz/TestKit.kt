package com.mayank.gkquiz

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

    /** Taps with the clock held and lets [ms] of game time pass, so short-lived feedback is still on screen. */
    fun tapHeld(tag: String, ms: Long = 300) { rule.mainClock.autoAdvance = false; tap(tag); rule.mainClock.advanceTimeBy(ms); rule.waitForIdle() }
    fun release() { rule.mainClock.autoAdvance = true }

    /** Rolls once (mirrored by [t], which uses the same dice); answers rightly unless [wrong]. */
    fun turn(t: Trip, wrong: Boolean = false) {
        wait("ready"); tap("roll")
        val step = t.roll()
        wait("die_${t.lastRoll}"); wait("pos_${t.pos}", 20_000)
        if (step == Step.ASK) {
            val q = t.question!!; wait("q_${q.id}")
            val pick = if (wrong) q.options[1] else q.answer
            // the tick / cross shows for under 2 s and sits inside the clickable option (merged away), so hold the clock and look unmerged
            rule.mainClock.autoAdvance = false
            tap("opt_$pick"); t.answer(pick)
            rule.mainClock.advanceTimeBy(300); rule.waitForIdle()
            val mark = if (wrong) "wrong" else "right"
            check(rule.onAllNodesWithTag(mark, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) { "no '$mark' mark after answering" }
            rule.mainClock.autoAdvance = true
            gone("q_${q.id}")
        }
        if (!t.done) wait("ready", 15_000)
    }
}
