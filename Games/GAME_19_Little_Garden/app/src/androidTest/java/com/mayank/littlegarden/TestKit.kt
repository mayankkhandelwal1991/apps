package com.mayank.littlegarden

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

    private fun tagOf(t: Tool) = when (t) { is Tool.Seed -> "seed_${t.crop.name}"; Tool.Water -> "tool_water"; Tool.Sun -> "tool_sun"; Tool.Hand -> "tool_hand" }
    private fun state(p: Plot) = when { p.crop == null -> "empty"; p.ripe -> "ripe"; else -> "need_${p.need!!.name}" }

    /** Uses [t] on plot [i] in the app and on [shadow], a Garden that makes the same choices, and checks they agree. */
    fun use(shadow: Garden, t: Tool, i: Int): Result {
        val tag = tagOf(t); if (has(tag)) tap(tag) else wait("${tag}_on")
        tap("plot_$i"); val r = shadow.use(t, i)
        wait("plot_${i}_${state(shadow.plots[i])}", 5_000)
        return r
    }

    /** Plays the garden right through: plant what is wanted, give what is needed, pick. */
    fun solve(g: Garden, maxMoves: Int = 400) {
        var moves = 0
        while (!g.done && moves < maxMoves) for ((i, p) in g.plots.withIndex()) {
            if (g.done) break
            moves++
            when {
                p.crop == null -> g.level.order.keys.firstOrNull { c -> g.wanted(c) - g.plots.count { it.crop == c } > 0 }?.let { use(g, Tool.Seed(it), i) }
                p.ripe -> use(g, Tool.Hand, i)
                else -> use(g, g.toolFor(p.need!!), i)
            }
        }
    }
}
