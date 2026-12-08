package com.mayank.sweetcandysort

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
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
        shell("mkdir -p /sdcard/sweetcandysort_screens"); shell("screencap -p /sdcard/sweetcandysort_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).commit()
        for (n in 1..19) sp.edit().putInt("stars_$n", if (n % 4 == 0) 2 else 3).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_1"); shot("2_levels")
            d.enter("level_1"); d.wait("factory"); d.pass(4_500); shot("3_tutorial", 300)
            d.tap("factory_back"); d.wait("level_20")
            d.enter("level_20"); d.wait("factory")
            val jars = Levels.level(20).jars
            // fill a few jars, then catch one candy lifted while the belt is busy
            repeat(9) {
                d.pass(1_200)
                d.candies().firstOrNull()?.let { tag ->
                    val c = tag.removePrefix("candy_").substringBefore("_")
                    rule.onAllNodesWithTag(tag)[0].performClick(); d.tap("jar_${if (c == "rainbow") jars[0] else c}")
                }
            }
            d.pass(2_500)
            d.candies().firstOrNull()?.let { rule.onAllNodesWithTag(it)[0].performClick() }
            shot("4_factory", 300)
            d.sortAll(jars); shot("5_result", 1500)
        }
    }
}
