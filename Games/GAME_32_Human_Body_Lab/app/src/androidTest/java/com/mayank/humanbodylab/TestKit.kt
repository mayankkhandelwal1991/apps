package com.mayank.humanbodylab

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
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

    /** Where a finger must hold the handle so the lens centre sits on [part] (space-local px). */
    private fun grip(lens: Float, part: Part, spot: Int = 0): Offset {
        val n = rule.onAllNodesWithTag("space")[0].fetchSemanticsNode()
        val b = bodyBox(n.size.width.toFloat(), n.size.height.toFloat())
        val s = part.spots[spot]
        val c = Offset(b.left + s.x * b.width, b.top + s.y * b.height)
        val gap = GRIP_GAP_DP * rule.density.density
        return c - GRIP_DIR * (lens * b.width + gap)
    }

    /** Slides the lens from beside the child onto [part] with a real drag; it is found after a short rest. */
    fun look(shadow: Scan, part: Part = shadow.target, spot: Int = 0) {
        val g = grip(shadow.level.lens, part, spot)
        rule.onAllNodesWithTag("space")[0].performTouchInput {
            val start = Offset(width * .92f, height * .9f)
            down(start); for (k in 1..15) moveTo(start + (g - start) * (k / 15f)); up()
        }
        rule.waitForIdle()
    }

    fun find(shadow: Scan) {
        val r = shadow.round; val target = shadow.target
        wait("round_$r"); wait("clue_${target.name}")
        look(shadow); val (x, y) = target.centre; shadow.look(x, y)
        wait("found_${target.name}")
        if (!shadow.done) wait("round_${shadow.round}")
    }
}
