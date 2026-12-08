package com.mayank.sweetcandysort

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

private val isCandy = SemanticsMatcher("candy") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("candy_") == true }

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) { wait(tag); rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 200)) }

    /** Tags of the candies on the belt right now, front (oldest) first. */
    fun candies(): List<String> = rule.onAllNodes(isCandy).fetchSemanticsNodes()
        .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.sortedBy { it.substringAfterLast("_").toInt() }

    /** Sorts every candy into the right jar (tap candy, tap jar) until the level is done. [jars] = colours on screen. */
    fun sortAll(jars: List<Int>, wrongFirst: Boolean = false, maxS: Int = 200) {
        var s = 0; var wrongDone = !wrongFirst
        while (!has("result") && s < maxS * 4) {
            val tag = candies().firstOrNull()
            if (tag == null) { pass(250); s++; continue }
            val color = tag.removePrefix("candy_").substringBefore("_")
            val jar = when {
                color == "rainbow" -> jars.first { !jarFull(it) }
                !wrongDone -> jars.first { it != color.toInt() }.also { wrongDone = true }
                else -> color.toInt()
            }
            if (color != "rainbow" && jarFull(color.toInt())) { pass(250); s++; continue }
            rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle()
            tap("jar_$jar"); pass(600)
        }
        wait("result")
    }

    fun jarFull(color: Int): Boolean {
        val n = rule.onAllNodesWithTag("count_$color").fetchSemanticsNodes().firstOrNull() ?: return true
        val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString("") ?: return false
        return t.substringBefore("/") == t.substringAfter("/")
    }
}
