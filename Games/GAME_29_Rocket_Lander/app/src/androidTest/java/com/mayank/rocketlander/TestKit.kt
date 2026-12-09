package com.mayank.rocketlander

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

/** The flight runs on a frame loop, so tests hold the clock and step it. */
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
    fun enter(tag: String) { rule.mainClock.autoAdvance = false; tap(tag); wait("sky") }
    fun release() { rule.mainClock.autoAdvance = true }

    private var down = false
    private fun zoneAt(d: Int): Offset { val b = rule.onNodeWithTag("sky").fetchSemanticsNode().size; return Offset(b.width * (.5f + d / 3f), b.height * .5f) }
    /** Finger down (or moved) in zone [d], or lifted. */
    fun hold(on: Boolean, d: Int = 0) {
        rule.onNodeWithTag("sky").performTouchInput {
            when {
                on && !down -> down(zoneAt(d))
                on && down -> moveTo(zoneAt(d))
                !on && down -> up()
            }
        }
        down = on
    }

    /** Flies like the calm pilot the game describes in its "ap_thrust_dir" tag, for up to [maxMs] of game time. */
    fun pilot(maxMs: Long = 120_000, until: () -> Boolean = { has("all_delivered") }) {
        var t = 0L; var last = ""
        // the flight only starts on the first touch; a calm pilot that wants no thrust yet would wait forever
        if (has("ready")) { hold(true); step(16); hold(false); step(16) }
        while (!until() && t < maxMs) {
            val tag = listOf("ap_1_-1", "ap_1_0", "ap_1_1").firstOrNull { has(it) } ?: "ap_0_0"
            if (tag != last) { if (tag == "ap_0_0") hold(false) else hold(true, tag.substringAfterLast("_").toInt()); last = tag }
            step(16); t += 16
        }
        hold(false)
    }
}
