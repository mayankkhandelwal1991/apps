package com.mayank.clockmaster

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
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

    /** Sets the time with the step buttons (hours, then minutes), then taps Check. */
    fun setWithButtons(d: Day, t: Time) {
        wait("set_${t.h}_${t.m}"); wait("ready")
        val dh = ((t.h % 12) - (d.clock.time.h % 12) + 12) % 12
        repeat(dh) { tap("hour_plus"); d.clock.step(60) }
        val dm = (t.m - d.clock.time.m) / 5
        repeat(kotlin.math.abs(dm)) { tap(if (dm > 0) "min_plus" else "min_minus"); d.clock.step(if (dm > 0) 5 else -5) }
        check(d.clock.time == t) { "shadow clock ${d.clock.time} != $t" }
        tap("check"); d.check()
    }

    /** Drags the long hand round to [minute] with a real finger. */
    fun dragMinuteTo(d: Day, minute: Int) {
        wait("clock")
        rule.onAllNodesWithTag("clock")[0].performTouchInput {
            val c = Offset(width / 2f, height * .5f); val r = minOf(width * .38f, height * .3f) * .75f
            val from = d.clock.minuteAngle; var to = minute * 6f; if (to < from) to += 360f
            fun at(deg: Float) = c + Offset(sin(Math.toRadians(deg.toDouble()).toFloat()), -cos(Math.toRadians(deg.toDouble()).toFloat())) * r
            down(at(from)); var a = from; while (a < to) { a = minOf(to, a + 10f); moveTo(at(a)) }; up()
        }
        rule.waitForIdle()
        d.clock.minuteTo(minute * 6f)
    }

    fun answer(d: Day) {
        when (val t = d.task!!) {
            is Task.Set -> setWithButtons(d, t.time)
            is Task.Read -> { wait("read_${d.round}"); wait("ready"); tap("choice_${t.time.h}_${t.time.m}"); d.pick(t.time) }
        }
        if (!d.done) { wait("round_${d.round}", 15_000); d.showTask() }
    }
}
