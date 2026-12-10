package com.mayank.macaronstacks

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun tap(tag: String) { if (tag.matches(Regex("level_\\d+"))) { wait("levels"); rule.onNodeWithTag("levels").performScrollToNode(hasTestTag(tag)) }; wait(tag); runCatching { rule.onAllNodesWithTag(tag)[0].performScrollTo() }; rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }
    private fun put(t: Table, i: Int, c: Int) {
        tap("tray_$i")
        rule.onNodeWithTag("table").performTouchInput { click(Grid(t, width.toFloat(), height.toFloat()).at(c)) }
        t.play(i, c); if (!t.won) wait("placed_${t.placed}")
    }
    fun solve(n: Int, moves: Int = 999) { val t = Table(n); wait("table"); while (!t.won && t.placed < moves) { check(!t.lost) { "lost $n" }; val (i, c) = t.bestMove(); put(t, i, c) } }
    fun midway(n: Int) = solve(n, 9)
    fun wrong(n: Int) {
        val t = Table(n); wait("table")
        while (!t.lost) { val i = (0..2).first { t.tray[it] != null }; put(t, i, t.plates.indices.filter { it !in t.shut && t.plates[it].isEmpty() }.minByOrNull { c -> t.near(c).count { p -> t.plates[p].isNotEmpty() && t.plates[p].last() == t.tray[i]!!.last() } }!!) ; check(!t.won) }
        tap("give_up")
    }
}
