package com.mayank.cosycats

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
    private fun game(n: Int) = Cats.level(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext.resources.openRawResource(R.raw.puzzles).bufferedReader().readLines(), n, 0)
    private fun touch(g: Cats, c: Int) { rule.onNodeWithTag("rug").performTouchInput { click(Offset((c % g.n + .5f) * width / g.n, (c / g.n + .5f) * height / g.n)) }; rule.waitForIdle() }
    private fun put(g: Cats, c: Int) { if (g.cell[c] == 0) { touch(g, c); g.mark(c) }; touch(g, c); g.cat(c) }
    fun solve(n: Int, rows: Int = 99) { val g = game(n); wait("rug"); for (r in 0 until minOf(rows, g.n)) { put(g, r * g.n + g.answer[r]); wait("cats_${g.found}") } }
    fun midway(n: Int) = solve(n, 3)
    fun wrong(n: Int) { val g = game(n); wait("rug"); for (c in g.cell.indices.filter { !g.isAnswer(it) }.take(3)) put(g, c) }
}
