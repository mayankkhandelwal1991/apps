package com.mayank.wordblossom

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
    private fun game(n: Int) = Garden.level(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext.resources.openRawResource(R.raw.levels).bufferedReader().readLines(), n, 0)
    fun solve(n: Int, words: Int = 99) {
        val g = game(n); wait("wheel")
        for (o in g.words.take(words)) {
            val left = g.letters.indices.toMutableList(); val order = o.text.map { c -> left.first { g.letters[it] == c }.also { left -= it } }
            rule.onNodeWithTag("wheel").performTouchInput { val p = order.map { wheelSpot(it, g.letters.size, width.toFloat(), height.toFloat()) }; down(p[0]); p.drop(1).forEach { moveTo(it); advanceEventTime(40) }; up() }
            g.tryWord(o.text); wait("found_${g.found.size}")
        }
    }
    fun midway(n: Int) = solve(n, 4)
}
