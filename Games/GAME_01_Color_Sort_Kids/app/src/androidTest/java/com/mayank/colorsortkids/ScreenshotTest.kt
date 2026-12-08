package com.mayank.colorsortkids

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots of real gameplay (debug app, its own storage; ads off so no test banner shows).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true. Output: /sdcard/colorsortkids_screens/
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val inst = InstrumentationRegistry.getInstrumentation()

    private fun shell(c: String) = inst.uiAutomation.executeShellCommand(c).use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    private fun wait(tag: String) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), 20_000)
    private fun tap(tag: String) {
        if (!runCatching { rule.waitUntilAtLeastOneExists(hasTestTag(tag), 3_000); true }.getOrDefault(false)) {
            rule.onAllNodesWithTag("levels")[0].performScrollToNode(hasTestTag(tag)); wait(tag)
        }
        rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle()
    }
    private fun shot(name: String, settle: Long = 900) {
        rule.waitForIdle(); Thread.sleep(settle)
        shell("mkdir -p /sdcard/colorsortkids_screens"); shell("screencap -p /sdcard/colorsortkids_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        val sp = inst.targetContext.getSharedPreferences("game", 0)
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).apply()
        for (n in 1..22) sp.edit().putInt("stars_$n", if (n % 4 == 0) 2 else 3).apply()

        ActivityScenario.launch(MainActivity::class.java).use { sc ->
            sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            wait("menu_play"); shot("1_menu", 1500)
            tap("menu_play"); wait("levels"); shot("2_levels")

            val level = Levels.level(23)
            val sol = Solver.solve(level.board)!!
            tap("level_23"); wait("tube_0"); Thread.sleep(600)
            for (m in sol.take(4)) { tap("tube_${m.first}"); tap("tube_${m.second}"); Thread.sleep(420) }
            tap("tube_${sol[4].first}"); shot("3_play", 700)
            tap("tube_${sol[4].second}"); Thread.sleep(420)
            for (m in sol.drop(5)) { tap("tube_${m.first}"); tap("tube_${m.second}"); Thread.sleep(400) }
            wait("win_next"); shot("4_win", 1300)
            tap("win_levels"); wait("levels")
            tap("levels_back"); wait("menu_daily")
            tap("menu_daily"); wait("tube_0"); Thread.sleep(600)
            tap("btn_hint"); shot("5_daily_hint", 1200)
        }
    }
}
