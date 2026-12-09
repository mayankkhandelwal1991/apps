package com.mayank.numberfrog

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

    /** Plays the current round perfectly (fewest jumps, or the right pad). */
    fun play(p: Pond) {
        val r = p.current!!
        if (r.mode == Mode.GUESS) { wait("guess_${p.round}"); wait("ready"); tap("pad_${r.target}"); p.guess(r.target) }
        else while (p.current === r) {
            wait("ready"); wait("frog_${p.frog}")
            val left = Levels.fewest(p.frog, r.target, r.cards, p.level.max)
            val c = r.cards.first { c -> val y = p.frog + c; y in 0..p.level.max && Levels.fewest(y, r.target, r.cards, p.level.max) == left - 1 }
            tap("card_$c"); p.jump(c)
        }
        if (!p.done) { wait("round_${p.round}", 15_000); wait("ready", 15_000) }
    }
}
