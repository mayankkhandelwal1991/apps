package com.mayank.abctracing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
    fun tap(tag: String, scroll: String? = null) {
        if (scroll != null && !has(tag)) rule.onAllNodesWithTag(scroll)[0].performScrollToNode(hasTestTag(tag))
        wait(tag); rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle()
    }
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 150)) }

    /** Board-local position of a letter-box point (same maths as the game: box = 74 % of the board, centred). */
    private fun at(side: Float, p: P) = Offset(side * .13f + p.x * side * .74f, side * .13f + p.y * side * .74f)

    /** Traces stroke [s] of [g] with one finger, optionally only the first [part] of it. */
    fun trace(g: Glyph, s: Int, part: Float = 1f) {
        val cps = Tracer(g).checkpoints[s]
        val upto = maxOf(1, ((cps.size - 1) * part).toInt())
        rule.onAllNodesWithTag("board")[0].performTouchInput {
            val side = width.toFloat()
            down(at(side, cps[0]))
            for (k in 1..upto) moveTo(at(side, cps[k]))
            up()
        }
        rule.waitForIdle()
    }
    fun traceAll(g: Glyph) { for (s in g.strokes.indices) trace(g, s) }
    fun scribble(from: P, to: P) {
        rule.onAllNodesWithTag("board")[0].performTouchInput { val side = width.toFloat(); down(at(side, from)); moveTo(at(side, to)); up() }
        rule.waitForIdle()
    }
}
