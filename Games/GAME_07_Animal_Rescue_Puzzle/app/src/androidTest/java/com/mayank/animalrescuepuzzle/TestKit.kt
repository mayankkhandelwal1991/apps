package com.mayank.animalrescuepuzzle

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) {
        if (!runCatching { wait(tag, 3_000); true }.getOrDefault(false) && has("levels")) {
            rule.onAllNodesWithTag("levels")[0].performScrollToNode(hasTestTag(tag)); wait(tag)
        }
        rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle()
    }
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 250)) }

    /** Turns every tile of the level's road into place with the fewest taps ([skipLast] leaves the final tap out). */
    fun solve(l: Level, skipLast: Boolean = false) {
        val taps = ArrayList<Int>()
        for (i in l.path) {
            val straight = l.solved[i] == (Dir.N or Dir.S) || l.solved[i] == (Dir.E or Dir.W)
            repeat(if (straight) (2 - l.turns[i] % 2) % 2 else (4 - l.turns[i]) % 4) { taps += i }
        }
        for (i in if (skipLast) taps.dropLast(1) else taps) { tap("tile_$i"); pass(120) }
    }
}
