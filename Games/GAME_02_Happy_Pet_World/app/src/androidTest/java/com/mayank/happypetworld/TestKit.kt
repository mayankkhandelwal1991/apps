package com.mayank.happypetworld

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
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
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 250)) }

    /** Tap the pet in the middle of the room. */
    fun pat() { rule.onAllNodesWithTag("room")[0].performTouchInput { click(Offset(width / 2f, height * .55f)) }; pass(500) }

    /** Rub back and forth over the pet until the soap bar fills and it rinses. */
    fun scrub() {
        rule.onAllNodesWithTag("room")[0].performTouchInput {
            val s = minOf(width, height) * .2f; val cx = width / 2f; val cy = height * .55f
            down(Offset(cx - s * 1.4f, cy - s * 1.2f))
            for (row in 0 until 12) for (k in 0..14) {
                val x = cx + (if (row % 2 == 0) -1.4f + k * .2f else 1.4f - k * .2f) * s
                moveTo(Offset(x, cy + (-1.2f + row * .22f) * s), 16)
            }
            up()
        }
        pass(2_000)
    }
}
