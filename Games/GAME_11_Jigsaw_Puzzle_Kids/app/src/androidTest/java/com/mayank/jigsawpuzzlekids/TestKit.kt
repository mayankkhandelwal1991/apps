package com.mayank.jigsawpuzzlekids

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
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
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 200)) }
    private fun bounds(tag: String) = rule.onAllNodesWithTag(tag)[0].fetchSemanticsNode().boundsInRoot

    /** Drags piece [i] from where it is to [dx], [dy] (in slot sizes) away from its own slot. */
    fun drag(i: Int, dx: Float = 0f, dy: Float = 0f) {
        val piece = bounds("piece_$i"); val slot = bounds("slot_$i")
        val target = slot.center + Offset(dx * slot.width, dy * slot.height)
        rule.onAllNodesWithTag("piece_$i")[0].performTouchInput {
            val start = center; val move = target - piece.center
            down(start); val steps = 12
            for (k in 1..steps) moveTo(start + move * (k / steps.toFloat()), 16)
            up()
        }
        pass(400)
    }
}
