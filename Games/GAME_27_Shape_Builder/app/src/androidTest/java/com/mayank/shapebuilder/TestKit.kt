package com.mayank.shapebuilder

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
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

    /** Places one tray piece by tapping: select, turn as needed, tap its slot. Mirrors it on [shadow]. */
    fun placeByTaps(shadow: Build, p: Piece, selected: Boolean = false) {
        val (slot, k) = shadow.fit(p)
        if (!selected) tap("piece_${p.id}")     // tapping a piece that is already selected would turn it
        repeat(k) { tap("turn"); shadow.turn(p) }
        wait("rot_${p.id}_${p.rot}")
        tap("slot_$slot"); shadow.place(p, slot)
        wait("filled_$slot")
    }

    /** Drags a tray piece (already turned right) onto the middle of its slot with a real swipe. */
    fun placeByDrag(shadow: Build, p: Piece) {
        val (slot, _) = shadow.fit(p)
        val from = rule.onNodeWithTag("piece_${p.id}").fetchSemanticsNode().boundsInRoot.center
        val board = rule.onNodeWithTag("board").fetchSemanticsNode().boundsInRoot
        val u = board.width / Pictures.W
        val to = Offset(board.left + shadow.slots[slot].x * u, board.top + shadow.slots[slot].y * u)
        rule.onNodeWithTag("piece_${p.id}").performTouchInput { down(center); moveBy(Offset(0f, -40f)); moveBy(to - from + Offset(0f, 40f) - Offset(0f, 80f)); moveBy(Offset(0f, 40f)); up() }
        rule.waitForIdle(); shadow.place(p, slot); wait("filled_$slot")
    }

    fun solve(shadow: Build) { for (p in shadow.pieces.filter { it.slot < 0 }) placeByTaps(shadow, p) }
}
