package com.mayank.bubblepopfriends

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import kotlin.math.cos
import kotlin.math.sin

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
    /** Shot with the test clock frozen: advance [ms] of game time, then [then] (e.g. a screenshot of the pop). */
    fun shootAtFrozen(angle: Float, ms: Long, then: () -> Unit) {
        rule.onAllNodesWithTag("board")[0].performTouchInput {
            val u = width / Geo.COLS.toFloat()
            down(Offset((Geo.LX + cos(angle) * 3f) * u, (Geo.LY + sin(angle) * 3f) * u)); up()
        }
        rule.mainClock.advanceTimeBy(ms); then()
    }
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 250)) }

    /** Touches the board 3 bubbles away from the frog in direction [angle] and lets go: one shot. */
    fun shootAt(angle: Float, hold: (() -> Unit)? = null) {
        wait("board")
        rule.onAllNodesWithTag("board")[0].performTouchInput {
            val u = width / Geo.COLS.toFloat()
            down(Offset((Geo.LX + cos(angle) * 3f) * u, (Geo.LY + sin(angle) * 3f) * u))
        }
        hold?.invoke()
        rule.onAllNodesWithTag("board")[0].performTouchInput { up() }
        pass(2_200)
    }
}

/** Mirror of the game; picks stable angles (the same cell lands for ±0.01 rad) so screen rounding cannot change a shot. */
class Mirror(level: Level, round: Int = 0) {
    val game = Game(level, round)
    private val angles = (0 until 120).map { Geo.clampAngle((-Math.PI + 0.17 + it * (Math.PI - 0.34) / 119).toFloat()) }
    private fun stable(a: Float) = listOf(-0.01f, 0.01f).all { game.grid.shoot(game.current, a + it).landed == game.grid.shoot(game.current, a).landed }
    private fun score(a: Float) = game.grid.shoot(game.current, a).let { it.freed * 1000 + it.dropped.size * 3 + it.popped.size }
    fun best(): Float = angles.filter { stable(it) }.maxBy { score(it) }
    fun worst(): Float = angles.filter { stable(it) }.minBy { score(it) }
}
