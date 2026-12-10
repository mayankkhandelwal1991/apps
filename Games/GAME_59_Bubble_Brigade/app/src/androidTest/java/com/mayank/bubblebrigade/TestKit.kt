package com.mayank.bubblebrigade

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
    fun until(ms: Long, vararg tags: String, quiet: Boolean = false, each: () -> Unit = {}) { var t = 0L; while (tags.none { has(it) } && t < ms) { each(); step(100); t += 100 }; check(quiet || tags.any { has(it) }) { "none of ${tags.toList()} in ${ms}ms" } }
    fun free() { rule.mainClock.autoAdvance = true }
    /** Builds what the test player wishes for, then upgrades nothing: enough for the first levels. */
    private fun touch(a: Int, b: Int) { rule.onNodeWithTag("yard").performTouchInput { click(Offset((a + .5f) * width / Yard.W, (b + .5f) * height / Yard.H)) }; step(300) }
    fun begin(n: Int) { val y = Yard(n); until(5000, "yard"); repeat(3) { val (k, a, b) = Player(y).wish() ?: return@repeat; if (k >= 0) { hit("kind_$k"); touch(a, b); y.build(k, a, b) } }; hit("go") }
    private val extra = mutableListOf<Pair<Int, Int>>()
    fun keepBuilding(n: Int) { val y = Yard(n); if (extra.isEmpty()) { repeat(40) { (0 until 70).map { it % 7 to it / 7 }.filter { y.free(it.first, it.second) && it !in extra }.maxByOrNull { (a, b) -> y.path.count { (p, q) -> kotlin.math.hypot((p - a).toFloat(), (q - b).toFloat()) <= 1.8f } * 100 - b }?.let { extra += it } } }
        hit("kind_0"); for (p in extra.take(14)) { if (has("sell")) return; rule.onNodeWithTag("yard").performTouchInput { click(Offset((p.first + .5f) * width / Yard.W, (p.second + .5f) * height / Yard.H)) }; step(50); if (has("sell")) { rule.onNodeWithTag("yard").performTouchInput { click(Offset((p.first + .5f) * width / Yard.W, (p.second + .5f) * height / Yard.H)) }; step(50) } } }
    fun free0() {}
}
