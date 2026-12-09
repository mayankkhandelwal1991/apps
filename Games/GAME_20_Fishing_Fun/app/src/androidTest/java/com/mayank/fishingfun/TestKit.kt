package com.mayank.fishingfun

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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

    /** Catches fish [f] in the app and in [shadow] (a Pond making the same choices); waits for the hook to come back. */
    fun catch(shadow: Pond, f: Fish): Catch {
        tap("fish_${f.id}"); val r = shadow.catch(f.id)
        for (i in shadow.level.wants.indices) wait("want_${i}_${shadow.left(i)}", 5_000)
        rule.mainClock.advanceTimeBy(1_500); rule.waitForIdle()
        return r
    }
    fun catchAll(p: Pond) { var k = 0; while (!p.done && k++ < 60) catch(p, p.fish.first { p.wantIndex(it) != null }) }
}
