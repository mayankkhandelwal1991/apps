package com.mayank.minigolf

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
    fun tap(tag: String) { wait(tag); runCatching { rule.onAllNodesWithTag(tag)[0].performScrollTo() }; rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }

    private val ballTag = SemanticsMatcher("resting ball") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("ball_") == true }

    /** Where the resting ball is, from its tag (hundredths of a unit). */
    fun ball(): Pair<Float, Float> {
        rule.waitUntil(20_000) { rule.onAllNodes(ballTag).fetchSemanticsNodes().isNotEmpty() }
        val t = rule.onAllNodes(ballTag).fetchSemanticsNodes()[0].config[SemanticsProperties.TestTag].split("_")
        return t[1].toFloat() / 100f + .005f to t[2].toFloat() / 100f + .005f
    }

    /** A real pull-back-and-let-go on the course for putt velocity (vx, vy). */
    fun putt(vx: Float, vy: Float) {
        val box = rule.onNodeWithTag("course").fetchSemanticsNode().boundsInRoot
        val u = box.width / W
        val pull = Offset(-vx / PULL * u, -vy / PULL * u)
        rule.onNodeWithTag("course").performTouchInput {
            val from = center - pull / 2f
            down(from); moveTo(from + pull * .3f); moveTo(from + pull * .7f); moveTo(from + pull); up()
        }
        rule.waitForIdle()
    }

    /** Plans each putt from where the ball really is, like a careful player. Returns putts taken. */
    fun playHole(course: Course, max: Int = 8): Int {
        var k = 0
        while (!has("sunk") && k < max) {
            val (x, y) = ball(); val g = Golf(course).also { it.x = x; it.y = y }
            val (vx, vy) = Caddie.shot(g); putt(vx, vy); k++
            rule.waitUntil(20_000) { has("sunk") || rule.onAllNodes(ballTag).fetchSemanticsNodes().isNotEmpty() }
        }
        return k
    }
}
