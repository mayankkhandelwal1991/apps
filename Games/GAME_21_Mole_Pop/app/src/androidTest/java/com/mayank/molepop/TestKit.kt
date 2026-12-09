package com.mayank.molepop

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

/** The round runs on a frame loop, so Compose is never idle while playing: tests hold the clock and step it. */
@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun step(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms / 4, 60)) }
    fun wait(tag: String, ms: Long = 20_000) {
        if (rule.mainClock.autoAdvance) { rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms); return }
        var k = 0L; while (!has(tag) && k < ms / 100) { step(100); k++ }
        check(has(tag)) { "'$tag' did not appear within ${ms}ms of game time" }
    }
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) { wait(tag); runCatching { rule.onAllNodesWithTag(tag)[0].performScrollTo() }; rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }

    /** Opens a level and holds the clock. */
    fun enter(tag: String) { rule.mainClock.autoAdvance = false; tap(tag); wait("hole_0") }
    fun release() { rule.mainClock.autoAdvance = true }

    /** Plays the round to the end; [boop] decides what to tap. Returns how many taps were made. */
    fun play(holes: Int, boop: (Kind) -> Boolean = { it != Kind.HEDGEHOG }): Int {
        var taps = 0; var k = 0
        while (!has("round_over") && k++ < 2_000) {
            for (i in 0 until holes) for (kind in Kind.entries) if (has("up_${i}_${kind.name}") && boop(kind)) { tap("hole_$i"); taps++ }
            step(80)
        }
        return taps
    }
}
