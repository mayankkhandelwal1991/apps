package com.mayank.dottodotpictures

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
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 150)) }

    /** Board-local position of a dot (same maths as the game: picture box = 86 % of the board, centred). */
    private fun at(side: Float, d: D) = Offset(side * .07f + d.x * side * .86f, side * .07f + d.y * side * .86f)

    fun tapDot(p: Picture, i: Int) {
        rule.onAllNodesWithTag("board")[0].performTouchInput { val side = width.toFloat(); down(at(side, p.dots[i])); up() }
        rule.waitForIdle()
    }
    /** One finger slides through dots [from]..[to] in order. */
    fun slide(p: Picture, from: Int, to: Int) {
        rule.onAllNodesWithTag("board")[0].performTouchInput {
            val side = width.toFloat(); down(at(side, p.dots[from]))
            for (i in from + 1..to) { val a = at(side, p.dots[i - 1]); val b = at(side, p.dots[i]); for (k in 1..6) moveTo(a + (b - a) * (k / 6f)) }
            up()
        }
        rule.waitForIdle()
    }
}
