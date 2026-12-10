package com.mayank.wiggleout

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
    fun solve(n: Int, keep: Int = 0) {
        val b = Levels.board(n); wait("board")
        while (b.left.size > keep) { val w = b.hint()!!; touchCell(b, w.cells[0]); b.tap(w); wait("left_${b.left.size}") }
    }
    private fun touchCell(b: Board, c: Int) { rule.onNodeWithTag("board").performTouchInput { click(Offset((c % b.w + .5f) * width / b.w, (c / b.w + .5f) * height / b.h)) } }
    fun wrong(n: Int) { val b = Levels.board(n); wait("board"); val w = b.worms.first { b.blocker(it) != null }; repeat(3) { touchCell(b, w.cells[0]); rule.waitForIdle() } }
    fun midway(n: Int) { solve(n, keep = Levels.board(n).worms.size * 2 / 3) }
}
