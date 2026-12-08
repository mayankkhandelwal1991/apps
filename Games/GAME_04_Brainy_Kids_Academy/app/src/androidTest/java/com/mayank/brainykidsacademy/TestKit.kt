package com.mayank.brainykidsacademy

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode

const val SEED = 42

/** Starts the game with the screen kept on (the test phone locks after 30 s). */
fun launchGame(): androidx.test.core.app.ActivityScenario<MainActivity> =
    androidx.test.core.app.ActivityScenario.launch(MainActivity::class.java).also { sc ->
        sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

@OptIn(ExperimentalTestApi::class)
class Driver(private val rule: ComposeTestRule) {
    fun wait(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    fun has(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    fun gone(tag: String) = rule.waitUntil(10_000) { !has(tag) }
    fun tap(tag: String) {
        if (!runCatching { wait(tag, 3_000); true }.getOrDefault(false) && has("subjects")) {
            rule.onAllNodesWithTag("subjects")[0].performScrollToNode(hasTestTag(tag)); wait(tag)
        }
        rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle()
    }

    /** Lets [ms] of game time pass (the test clock is virtual, so a plain sleep is not enough). */
    fun pass(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); Thread.sleep(minOf(ms, 300)) }

    /** Answers question [q] correctly (or picks a wrong option first when [wrongFirst]). */
    fun answer(q: Question, wrongFirst: Boolean = false) {
        wait("opt_0")
        if (wrongFirst) { tap("opt_${q.options.indexOfFirst { it != q.answer }}"); pass(400) }
        tap("opt_${q.options.indexOf(q.answer)}"); pass(1_150)
    }

    /** Solves a memory board using the known layout. */
    fun solveMemory(cards: List<Token>, after: (Int) -> Unit = {}) {
        val done = HashSet<Int>()
        var pair = 0
        for (i in cards.indices) if (i !in done) {
            val j = (i + 1 until cards.size).first { cards[it] == cards[i] }
            tap("card_$i"); tap("card_$j"); done += i; done += j; pass(1_000); after(++pair)
        }
    }
}
