package com.mayank.solarsystemexplorer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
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
    private fun bounds(tag: String) = rule.onAllNodesWithTag(tag)[0].fetchSemanticsNode().boundsInRoot

    /** Taps the tray planet, then its path, like a child would; mirrors it on [shadow]. */
    fun place(shadow: Mission, p: Planet, orbit: Int = p.orbit) {
        tap("tray_${p.name}"); tap("orbit_$orbit"); shadow.place(p, orbit)
        if (orbit == p.orbit) wait("fact_${p.name}") else wait("oops")
    }

    /** Drags the tray planet with a real finger onto its path. */
    fun drag(shadow: Mission, p: Planet) {
        wait("tray_${p.name}"); val from = bounds("tray_${p.name}"); val to = bounds("orbit_${p.orbit}")
        rule.onAllNodesWithTag("tray_${p.name}")[0].performTouchInput {
            down(center); val delta = to.center - from.center
            for (k in 1..20) moveTo(center + Offset(delta.x * k / 20, delta.y * k / 20))
            up()
        }
        rule.waitForIdle(); shadow.place(p, p.orbit); wait("fact_${p.name}")
    }

    fun placeAll(shadow: Mission) { while (shadow.phase == Phase.PLACE) place(shadow, shadow.tray.first()) }

    fun answerAll(shadow: Mission) {
        while (shadow.phase == Phase.QUIZ) { val i = shadow.question; wait("question_$i"); tap("choice_${shadow.current!!.answer.name}"); shadow.answer(shadow.current!!.answer) }
    }
}
