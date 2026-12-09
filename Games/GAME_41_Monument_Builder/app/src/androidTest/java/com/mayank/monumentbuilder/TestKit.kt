package com.mayank.monumentbuilder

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

    fun put(b: Build, piece: Int, slot: Int) { tap(if (piece == Levels.DECOY) "piece_DECOY" else "piece_$piece"); tap("slot_$slot"); b.put(piece, slot) }

    /** Builds the whole monument bottom-up, then answers the country quiz when there is one. */
    fun buildAll(b: Build) {
        while (!b.built) { val i = b.nextBuildable()!!; put(b, i, i); wait("placed_${b.placed.size}") }
        wait("built")
        if (b.level.quiz) { wait("quiz", 15_000); tap("country_${b.m.country.replace(' ', '_')}"); b.answer(b.m.country) }
    }
}
