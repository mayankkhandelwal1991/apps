package com.mayank.healthyplate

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

    fun food(k: Kitchen, f: Food) { wait("ready"); tap("food_${f.name}"); k.add(f) }

    /** Plays the current round perfectly. */
    fun meal(k: Kitchen) {
        wait("ready")
        when (val r = k.current!!) {
            is Round.Snack -> { tap("snack_${r.answer.name}"); k.pick(r.answer) }
            is Round.Plate -> for ((g, c) in r.need) for (f in r.shelf.filter { it.group == g }.take(c)) { val last = k.round; food(k, f); if (k.round == last) wait("on_${f.name}") }
        }
        if (!k.done) { wait("round_${k.round}", 15_000); wait("ready", 15_000) }
    }
}
