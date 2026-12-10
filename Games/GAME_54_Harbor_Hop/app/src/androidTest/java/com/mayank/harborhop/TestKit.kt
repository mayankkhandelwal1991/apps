package com.mayank.harborhop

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
    private fun send(h: Harbor, l: Int) { tap("lane_$l"); h.send(l); h.settle(); if (!h.won && !h.lost) wait("sent_${h.sent}") }
    fun solve(n: Int, moves: Int = 999) { val h = Harbor(n); wait("lane_0"); for (l in h.solution.take(moves)) { if (h.won) break; send(h, l) } }
    fun midway(n: Int) = solve(n, 6)
    fun wrong(n: Int) { val h = Harbor(n); wait("lane_0"); while (!h.won && !h.lost) { val l = h.lanes.indices.filter { h.lanes[it].isNotEmpty() }.let { c -> c.firstOrNull { h.lanes[it].first().kind != h.line.first() } ?: c[0] }; send(h, l) }; check(h.lost) }
}
