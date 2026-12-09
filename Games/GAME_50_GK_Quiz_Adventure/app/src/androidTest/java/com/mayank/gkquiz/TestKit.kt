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

    /** Rolls once (mirrored by [t], which uses the same dice); answers rightly unless [wrong]. */
    fun turn(t: Trip, wrong: Boolean = false) {
        wait("ready"); tap("roll")
        val step = t.roll()
        wait("die_${t.lastRoll}"); wait("pos_${t.pos}", 20_000)
        if (step == Step.ASK) {
            val q = t.question!!; wait("q_${q.id}")
            val pick = if (wrong) q.options[1] else q.answer
            tap("opt_$pick"); t.answer(pick)
            wait(if (wrong) "wrong" else "right"); gone("q_${q.id}")
        }
        if (!t.done) wait("ready", 15_000)
    }
}
