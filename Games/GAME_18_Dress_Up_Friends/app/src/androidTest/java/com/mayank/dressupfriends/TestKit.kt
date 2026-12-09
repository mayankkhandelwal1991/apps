package com.mayank.dressupfriends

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

    /** Opens the item's tab, scrolls the wardrobe to it and taps it. */
    fun wear(it: Item) {
        tap("tab_${it.cat.name}")
        val tag = if (has("item_${it.id}_worn")) "item_${it.id}_worn" else "item_${it.id}"
        wait(tag); rule.onAllNodesWithTag(tag)[0].performScrollTo().performClick(); rule.waitForIdle()
    }
    fun right(c: Challenge, cat: Cat) = Wardrobe.of(cat).first { c.theme in it.fits }
    fun wrong(c: Challenge, cat: Cat) = Wardrobe.of(cat).firstOrNull { c.theme !in it.fits }
}
