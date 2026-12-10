package com.mayank.honeyhive

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun tap(tag: String) { if (tag.matches(Regex("level_\\d+"))) { wait("levels"); rule.onNodeWithTag("levels").performScrollToNode(hasTestTag(tag)) }; wait(tag); runCatching { rule.onAllNodesWithTag(tag)[0].performScrollTo() }; rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }
    /** Action levels run on a frame loop, so the clock is held and stepped. */
    fun enter(tag: String) { wait("levels"); rule.onNodeWithTag("levels").performScrollToNode(hasTestTag(tag)); rule.mainClock.autoAdvance = false; rule.onNodeWithTag(tag).performClick(); step(800) }
    fun step(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle() }
    fun hit(tag: String) { rule.onAllNodesWithTag(tag)[0].performClick(); step(50) }
    fun until(ms: Long, vararg tags: String, each: () -> Unit = {}) { var t = 0L; while (tags.none { has(it) } && t < ms) { each(); step(100); t += 100 }; check(tags.any { has(it) }) { "none of ${tags.toList()} in ${ms}ms" } }
    fun free() { rule.mainClock.autoAdvance = true }
    fun free0() {}
}
