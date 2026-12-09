package com.mayank.animalhomes

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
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

    /** Flies to [h] with the map, then drops the animal; mirrors it on [shadow]. */
    fun deliver(shadow: Trip, h: Home = shadow.animal!!.home, byBalloon: Boolean = false) {
        val a = shadow.animal!!
        rule.waitUntil(20_000) { has("ask_${a.name}") || has("wrong") }     // after a wrong home the hint line explains instead of asking
        tap("map_${h.name}"); wait("over_${h.name}")
        tap(if (byBalloon) "balloon" else "drop")
        val r = shadow.drop(h)
        if (r == Drop.WRONG) { wait("wrong"); return }
        wait("fact_${a.name}"); wait("home_${a.name}")
        if (!shadow.done) wait("ask_${shadow.animal!!.name}")
    }

    fun swipeWorld() { rule.onAllNodesWithTag("scene_" + Home.OCEAN.name)[0].performTouchInput { swipeLeft() }; rule.waitForIdle() }
}
