package com.mayank.watercycle

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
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

    /** Does what the cycle wants; [swipe] blows the wind with a real swipe across the sky instead of the button. */
    fun step(c: Cycle, swipe: Boolean = false) {
        val a = c.wants()!!
        wait("stage_${c.stage.name}")
        when (a) {
            Action.SUN -> tap("sun")
            Action.CLOUD -> tap("cloud")
            Action.WIND -> if (swipe) { rule.onAllNodesWithTag("sky")[0].performTouchInput { swipeRight(width * .1f, width * .8f, 300) }; rule.waitForIdle() } else tap("wind")
        }
        c.act(a)
    }

    /** One full cycle including the flow and the quiz. */
    fun cycle(c: Cycle, swipe: Boolean = false) {
        while (c.stage != Stage.COLLECTION) step(c, swipe)
        c.collected()
        val q = c.question
        if (q != null) { wait("quiz", 15_000); tap("choice_${q.stage.name}"); c.answer(q.stage) }
        if (!c.done) wait("stage_EVAPORATION", 15_000)
    }
}
