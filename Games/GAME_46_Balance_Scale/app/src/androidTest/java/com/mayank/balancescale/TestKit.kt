package com.mayank.balancescale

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

    fun block(s: Scale, b: Int) { wait("ready"); tap("block_$b"); s.add(b) }

    /** Balances by following the tilt like a child: big blocks while the left is much heavier, then small ones. */
    fun balanceByTilt(s: Scale) {
        val r = s.current as Round.Balance
        while (s.current === r) {
            wait("ready"); wait("tilt_LEFT")
            val d = s.diff
            block(s, s.level.blocks.filter { it <= d }.max())
        }
    }

    fun play(s: Scale) {
        val r = s.current!!
        when (r) {
            is Round.Balance -> { wait("balance_${s.round}"); balanceByTilt(s) }
            is Round.Heavier -> { wait("heavy_${s.round}"); wait("ready"); tap("pick_${r.answer.name}"); s.pick(r.answer) }
        }
        if (!s.done) { wait("round_${s.round}", 15_000); wait("ready", 15_000) }
    }
}
