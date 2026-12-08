package com.mayank.magicdrawingkids

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.swipe
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String, scroll: String? = null) {
        if (scroll != null && !runCatching { wait(tag, 2_000); true }.getOrDefault(false)) {
            rule.onAllNodesWithTag(scroll)[0].performScrollToNode(hasTestTag(tag)); wait(tag)
        }
        wait(tag); rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle()
    }
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 250)) }

    /** Picks [fill] from the palette and taps part [part] of page [page] on the canvas. */
    fun colour(page: Int, part: Int, fill: Int) {
        tap("fill_$fill", scroll = "palette")
        val (x, y) = Pages.all[page].pointFor(part)!!
        rule.onAllNodesWithTag("canvas")[0].performTouchInput { click(Offset(x / 100f * width, y / 100f * height)) }
        pass(700)
    }

    fun scribble(dy: Float = 0f) {
        rule.onAllNodesWithTag("pad")[0].performTouchInput {
            swipe(Offset(width * .15f, height * (.3f + dy)), Offset(width * .85f, height * (.6f + dy)), 400)
        }
        pass(300)
    }
}
