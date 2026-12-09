package com.mayank.foodchain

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

    /** Tap one card, then the other. */
    fun link(a: Being, b: Being) { tap("card_${a.name}"); tap("card_${b.name}") }

    /** Real finger drag from card [a] to card [b] across the scene. */
    fun drag(level: Level, a: Being, b: Being) {
        val ca = level.cards.first { it.being == a }; val cb = level.cards.first { it.being == b }
        wait("scene")
        rule.onAllNodesWithTag("scene")[0].performTouchInput {
            val from = Offset(ca.x * width, ca.y * height); val to = Offset(cb.x * width, cb.y * height)
            down(from); for (k in 1..12) moveTo(from + (to - from) * (k / 12f)); up()
        }
        rule.waitForIdle()
    }

    fun buildAll(c: Chain) { while (!c.done) { val a = c.end; val b = c.next!!; link(a, b); c.link(a, b); if (!c.done) wait("link_${c.linked - 1}") } }
}
