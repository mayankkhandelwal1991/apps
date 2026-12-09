package com.mayank.fractionpizza

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import kotlin.math.cos
import kotlin.math.sin

fun launchGame(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).also { sc ->
    sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
}

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) { wait(tag); runCatching { rule.onAllNodesWithTag(tag)[0].performScrollTo() }; rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }

    /** Taps the middle of slice [i] on the pizza with a real finger. */
    fun slice(k: Kitchen, i: Int) {
        wait("pizza")
        rule.onAllNodesWithTag("pizza")[0].performTouchInput {
            val c = Offset(width / 2f, height / 2f); val r = minOf(width, height) / 2f * .95f
            val a = Math.toRadians(-90.0 + (i + .5) * 360.0 / k.slices).toFloat()
            click(c + Offset(cos(a), sin(a)) * r * .55f)
        }
        rule.waitForIdle(); k.toggle(i); wait("topped_${k.topped.size}_of_${k.slices}")
    }

    /** Serves the current order perfectly. */
    fun serve(k: Kitchen) {
        wait("ask_${k.index}"); wait("ready")
        when (val o = k.order!!) {
            is Order.Compare -> { tap("pick_${o.bigger.n}_${o.bigger.d}"); k.pick(o.bigger) }
            is Order.CutAndTop -> { tap("cut_${o.frac.d}"); k.cut(o.frac.d); wait("topped_0_of_${o.frac.d}"); repeat(k.need) { slice(k, it) }; tap("serve"); k.serve() }
            is Order.Top -> { repeat(k.need) { slice(k, it) }; tap("serve"); k.serve() }
        }
        if (!k.done) wait("order_${k.index}", 15_000)
    }
}
