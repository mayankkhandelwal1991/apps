package com.mayank.sinkorfloat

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

    /** Answers the current round ([correct] or not), waits for the reveal, then for the next question; mirrors on [shadow]. */
    fun answer(shadow: Lab, correct: Boolean = true) {
        val r = shadow.round; wait("q_$r")
        when (val cur = shadow.current!!) {
            is Round.Predict -> { val f = cur.thing.floats == correct; tap(if (f) "float" else "sink"); shadow.guess(f)
                wait("why_${cur.thing.name}_${if (cur.thing.floats) "FLOATS" else "SINKS"}") }
            is Round.Pick -> { val pick = if (correct) cur.answer else if (cur.answer == cur.a) cur.b else cur.a; tap("pick_${pick.name}"); shadow.pick(pick)
                wait("why_${cur.a.name}_${if (cur.a.floats) "FLOATS" else "SINKS"}") }
        }
        wait(if (correct) "right" else "wrong")
        if (!shadow.done) wait("q_${shadow.round}")
    }
}
