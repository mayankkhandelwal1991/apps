package com.mayank.recyclehero

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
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
    fun tap(tag: String) { wait(tag); rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }

    private fun next(y: Yard) { if (!y.done) { wait("item_${y.index}", 15_000); wait("ready", 15_000) } }

    /** Taps the bin for the current item. */
    fun sort(y: Yard, bin: Bin = y.item!!.bin) { wait("item_${y.index}"); wait("ready"); tap("bin_${bin.name}"); y.toss(bin); next(y) }

    /** Flicks the item from the belt down to its bin with a real swipe. */
    fun flick(y: Yard) {
        wait("item_${y.index}"); wait("ready")
        val from = rule.onAllNodesWithTag("item_${y.index}")[0].fetchSemanticsNode().boundsInRoot.center
        val to = rule.onAllNodesWithTag("bin_${y.item!!.bin.name}")[0].fetchSemanticsNode().boundsInRoot.center
        rule.onRoot().performTouchInput { swipe(from, to, 250) }
        rule.waitForIdle(); y.toss(y.item!!.bin); next(y)
    }
}
