package com.mayank.mazeexplorer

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
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 150)) }

    /** Walks a list of cells with the arrow buttons. */
    fun walk(from: Pair<Int, Int>, cells: List<Pair<Int, Int>>) {
        var at = from
        for (c in cells) {
            val d = (0..3).first { at.first + Dir.dc[it] == c.first && at.second + Dir.dr[it] == c.second }
            tap("go_$d"); at = c
        }
    }
    /** Drags one finger through the centres of [cells] on a cols × rows maze. */
    fun drag(cols: Int, rows: Int, cells: List<Pair<Int, Int>>) {
        rule.onAllNodesWithTag("maze")[0].performTouchInput {
            val cw = width.toFloat() / cols; val ch = height.toFloat() / rows
            fun mid(c: Pair<Int, Int>) = Offset((c.first + .5f) * cw, (c.second + .5f) * ch)
            down(mid(cells[0]))
            for (k in 1 until cells.size) { val a = mid(cells[k - 1]); val b = mid(cells[k]); for (s in 1..4) moveTo(a + (b - a) * (s / 4f)) }
            up()
        }
        rule.waitForIdle()
    }
}
