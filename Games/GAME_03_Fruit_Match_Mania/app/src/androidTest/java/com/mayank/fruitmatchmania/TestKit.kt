package com.mayank.fruitmatchmania

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) {
        if (!runCatching { wait(tag, 3_000); true }.getOrDefault(false) && has("levels")) {
            rule.onAllNodesWithTag("levels")[0].performScrollToNode(hasTestTag(tag)); wait(tag)
        }
        rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle()
    }
    /** Lets [ms] of game time pass (the test clock is virtual). */
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 250)) }
}

/**
 * A copy of the game's engine with the same seed, so the test knows every board. It picks moves like the
 * unit-test bot ([best] = most needed fruit) or the opposite ([worst]), and the test taps them on screen.
 */
class Shadow(val level: Level, round: Int = 0) {
    val eng = Engine(Levels.W, Levels.H, level.kinds, level.seed + round * 7_777L)
    var board = eng.deal()
    val need = level.goals.toMutableMap()
    var moves = level.moves

    private fun score(m: Pair<Int, Int>, n: Int): Int {
        val trial = Engine(Levels.W, Levels.H, level.kinds, n.toLong())
        val steps = trial.play(board, m.first, m.second)
        return steps.sumOf { s -> need.entries.sumOf { (k, v) -> minOf(v, s.collected[k]) } } * 10 + steps.size
    }
    fun best(): Pair<Int, Int> = board.moves().maxBy { score(it, moves) }
    fun worst(): Pair<Int, Int> = board.moves().minBy { score(it, moves) }

    /** Applies [m] like the game does; returns how long the screen needs to animate it. */
    fun apply(m: Pair<Int, Int>): Long {
        val steps = eng.play(board, m.first, m.second)
        for (s in steps) for (k in need.keys) need[k] = maxOf(0, need[k]!! - s.collected[k])
        board = steps.last().board; moves--
        if (need.values.any { it > 0 } && moves > 0 && board.moves().isEmpty()) board = eng.shuffle(board)
        return 190L + steps.size * 560L + 500L
    }
    val won get() = need.values.all { it == 0 }
}

fun Driver.play(s: Shadow, m: Pair<Int, Int>) { val ms = s.apply(m); tap("cell_${m.first}"); tap("cell_${m.second}"); pass(ms) }
