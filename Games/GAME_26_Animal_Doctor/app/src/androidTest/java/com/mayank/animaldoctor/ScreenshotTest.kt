package com.mayank.animaldoctor

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Store screenshots of real use. Run with -Pandroid.testInstrumentationRunnerArguments.screenshots=true. */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val sp = inst.targetContext.getSharedPreferences("game", 0)
    private fun shell(c: String) = inst.uiAutomation.executeShellCommand(c).use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    private fun shot(name: String, settle: Long = 900) {
        rule.waitForIdle(); Thread.sleep(settle)
        shell("mkdir -p /sdcard/animaldoctor_screens"); shell("screencap -p /sdcard/animaldoctor_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            for ((n, steps) in listOf(21 to 0, 17 to 1, 22 to 2)) {
                d.tap("level_$n"); d.wait("patient"); val v = Visit(Levels.level(n)); d.treat(v, steps)
                if (n == 22) { val s = v.step!!; d.tap("tool_${s.tool.name}"); d.wait("held_${s.tool.name}") }
                shot("3_patient_$n", 600); d.tap("doc_back"); d.wait("level_22")
            }
            d.tap("level_3"); val v = Visit(Levels.level(3)); d.treat(v)
            d.wait("all_better"); d.wait("result")   // an "all better" shot would only catch the result card; shot("5_result", 1200)
        }
    }
}
