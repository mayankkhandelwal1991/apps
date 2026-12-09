package com.mayank.worldmapexplorer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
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

    /** Taps the map at a longitude / latitude with a real finger tap. */
    fun tapMap(lon: Float, lat: Float) {
        wait("map")
        rule.onAllNodesWithTag("map")[0].performTouchInput { click(Offset(mapX(lon, width.toFloat()), mapY(lat, height.toFloat()))) }
        rule.waitForIdle()
    }

    /** Answers the current question right (tapping its pin) and waits for the next one; mirrors it on [shadow]. */
    fun answer(shadow: Trip) {
        val r = shadow.round; wait("q_$r"); wait("landed")
        val a = shadow.question!!.answer
        tapMap(a.pin.first, a.pin.second); shadow.tap(a.pin.first, a.pin.second)
        wait("right_${a.name}"); wait("stamp_$r")
        if (!shadow.done) wait("q_${shadow.round}")
    }
}
