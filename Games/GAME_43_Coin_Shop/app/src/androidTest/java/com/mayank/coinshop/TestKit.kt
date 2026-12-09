package com.mayank.coinshop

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

    fun coin(s: Shop, c: Int) { wait("ready"); tap("coin_$c"); s.add(c); wait("total_${s.total}") }

    /** Pays (or gives change) with the fewest coins, then waits for the next customer. */
    fun serve(s: Shop) {
        val o = s.current!!; wait("price_${o.price}"); wait("order_${s.order}")
        for (c in s.fewest(s.want)) coin(s, c)
        tap("give"); s.hand()
        if (!s.done) { wait("order_${s.order}", 15_000); wait("price_${s.current!!.price}", 15_000); wait("total_0") }
    }
}
