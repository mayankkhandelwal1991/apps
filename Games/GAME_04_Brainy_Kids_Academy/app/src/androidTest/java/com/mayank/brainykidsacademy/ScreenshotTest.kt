package com.mayank.brainykidsacademy

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Store screenshots of real gameplay. Run with -Pandroid.testInstrumentationRunnerArguments.screenshots=true. */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val inst = InstrumentationRegistry.getInstrumentation()
    private fun shell(c: String) = inst.uiAutomation.executeShellCommand(c).use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    private fun shot(name: String, settle: Long = 900) {
        rule.waitForIdle(); Thread.sleep(settle)
        shell("mkdir -p /sdcard/brainykidsacademy_screens"); shell("screencap -p /sdcard/brainykidsacademy_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        val sp = inst.targetContext.getSharedPreferences("game", 0)
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).putInt("test_seed", SEED)
            .putInt(starKey(Subject.COUNT, Level.EASY), 3).putInt(starKey(Subject.COUNT, Level.MEDIUM), 2)
            .putInt(starKey(Subject.ADD_SUB, Level.EASY), 3).putInt(starKey(Subject.MEMORY, Level.EASY), 3)
            .putInt(starKey(Subject.PATTERN, Level.EASY), 2).commit()
        val seed = SEED.toLong()
        ActivityScenario.launch(MainActivity::class.java).use { sc ->
            sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("subjects"); shot("2_lessons")

            // Plus & minus with pictures: answer one, then catch the "Great job!" moment on the next.
            d.tap("subject_ADD_SUB"); d.tap("lvl_EASY")
            val add = Questions.lesson(Subject.ADD_SUB, Level.EASY, seed)
            d.answer(add[0]); d.wait("opt_0"); shot("3_plus", 1100)
            rule.mainClock.autoAdvance = false                       // freeze on the "Great job!" moment
            d.tap("opt_${add[1].options.indexOf(add[1].answer)}"); rule.mainClock.advanceTimeBy(300); shot("4_correct", 300)
            rule.mainClock.autoAdvance = true
            d.pass(1_000); d.tap("btn_pause"); d.tap("pause_quit")

            // Memory, medium: some pairs found, two cards open.
            d.tap("subject_MEMORY"); d.tap("lvl_MEDIUM")
            val cards = Questions.memory(Level.MEDIUM, seed)
            val firsts = cards.indices.filter { i -> cards.indexOfFirst { it == cards[i] } == i }
            for (i in firsts.take(3)) { d.tap("card_$i"); d.tap("card_${cards.lastIndexOf(cards[i])}"); d.pass(1_000) }
            val a = firsts[3]; val b = cards.lastIndexOf(cards[firsts[4]])
            d.tap("card_$a"); d.tap("card_$b"); shot("5_memory", 420)
            d.pass(1_200); d.tap("btn_pause"); d.tap("pause_quit")

            // Patterns, medium, finished: the star screen.
            d.tap("subject_PATTERN"); d.tap("lvl_MEDIUM")
            Questions.lesson(Subject.PATTERN, Level.MEDIUM, seed).forEachIndexed { i, q ->
                if (i == 2) { d.wait("opt_0"); shot("6_pattern", 1100) }
                d.answer(q)
            }
            d.wait("win_next"); shot("7_win", 1600)
        }
    }
}
