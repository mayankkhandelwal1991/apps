package com.mayank.picnictiles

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
    fun solve(n: Int, moves: Int = 999) {
        val p = Picnic(n); wait("table")
        for (id in p.solution.take(moves)) { rule.onNodeWithTag("tile_$id").performClick(); p.pick(id); wait("tiles_${p.onTable.size}") }
    }
    fun midway(n: Int) = solve(n, 17)
    fun wrong(n: Int) {
        val p = Picnic(n); wait("table")
        while (!p.lost) { val id = p.onTable.filter { p.free(it) }.minByOrNull { i -> p.tray.count { p.tiles[it].type == p.tiles[i].type } }!!; rule.onNodeWithTag("tile_$id").performClick(); p.pick(id); rule.waitForIdle() }
    }
}
