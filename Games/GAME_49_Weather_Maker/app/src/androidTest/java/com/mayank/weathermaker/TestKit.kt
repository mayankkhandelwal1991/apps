package com.mayank.weathermaker

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) { wait(tag); rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }

    /** Turns the three dials to [d] and checks the scene shows the weather they make. */
    fun dials(s: Studio, d: Dials) {
        wait("ready")
        tap("sun_${d.heat}"); tap("clouds_${d.clouds}"); tap("wind_${d.wind}")
        s.set(d.heat, d.clouds, d.wind); wait("now_${s.weather.name}")
    }

    fun job(s: Studio) {
        wait("task_${s.index}"); wait("ready")
        when (val t = s.task!!) {
            is Task.Make -> { dials(s, Studio.recipe(t.target)); tap("check"); s.check() }
            is Task.Wear -> { tap("gear_${t.answer.name}"); s.wear(t.answer) }
        }
        if (!s.done) { wait("task_${s.index}", 15_000); wait("ready", 15_000) }
    }
}
