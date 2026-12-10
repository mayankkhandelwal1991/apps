package com.mayank.quiltpop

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
    fun solve(n: Int, moves: Int = 999) {
        val q = Quilt(n); wait("quilt"); var m = 0
        while (!q.won && !q.stuck && m++ < moves) {
            var best = Triple(-1, 0, 0); var top = -1e9
            for (i in 0..2) { val p = q.tray[i] ?: continue
                for ((x, y) in q.spots(p)) {
                    val b = q.board.copyOf(); for ((a, c) in p.cells) b[(y + c) * 8 + x + a] = 1
                    var s = 0.0; val pop = mutableSetOf<Int>()
                    for (j in 0..7) for (l in listOf((0..7).map { j * 8 + it }, (0..7).map { it * 8 + j })) { val f = l.count { b[it] >= 0 }; if (f == 8) pop += l else s += f * f * .05 * (1 + l.count { it in q.buttons }) }
                    s += pop.size * 4 + pop.count { it in q.buttons } * 20
                    for (c in pop) b[c] = -1
                    for (c in 0..63) if (b[c] < 0) { val xx = c % 8; val yy = c / 8; val open = listOf(xx > 0 && b[c - 1] < 0, xx < 7 && b[c + 1] < 0, yy > 0 && b[c - 8] < 0, yy < 7 && b[c + 8] < 0).count { it }; s -= when (open) { 0 -> 6.0; 1 -> 2.0; else -> 0.0 } }
                    s -= b.count { it >= 0 } * .8
                    if (s > top) { top = s; best = Triple(i, x, y) }
                } }
            val (i, x, y) = best; val p = q.tray[i]!!
            rule.onNodeWithTag("quilt").performTouchInput {
                val c = minOf(width / 8f, height / 12f); val bx = (width - c * 8) / 2
                swipe(Offset(width / 3f * (i + .5f), c * 10f), Offset(bx + x * c + p.w * c / 2, y * c + p.h * c + c * 1.2f), 250)
            }
            q.place(i, x, y); wait("patches_${q.used}")
        }
        check(moves < 999 || q.won) { "bot lost level $n" }
    }
    fun midway(n: Int) = solve(n, 7)
}
