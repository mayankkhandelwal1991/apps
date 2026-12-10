package com.mayank.cometkeeper

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val sp = inst.targetContext.getSharedPreferences("game", 0)
    private fun seed(n: Int) { rule.mainClock.autoAdvance = true; sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).putBoolean("music", false).putInt("coins", 320).commit(); for (k in 1 until n) sp.edit().putInt("stars_$k", 3).commit() }
    @Before fun clean() { Ads.enabled = false; seed(1) }

    @Test fun winningSavesStars() {
        launchGame().use { d.tap("menu_play"); d.enter("level_1"); d.fly(120_000, "result", "result_fail"); check(d.has("result")); check(sp.getInt("stars_1", 0) > 0); d.hit("result_next"); d.until(5000, "space") }
    }
    @Test fun parkingOnAHardPatrolLosesAndRetries() {
        seed(100); launchGame().use { d.tap("menu_play"); d.enter("level_100"); d.until(200_000, "result_fail") { if (d.has("boost_0")) d.hit("boost_0") }; d.hit("result_again"); d.until(5000, "space") }
    }
    @Test fun backLeavesThePatrol() { launchGame().use { d.tap("menu_play"); d.enter("level_1"); d.step(2000); d.hit("level_back"); d.until(5000, "levels"); d.free(); d.tap("levels_back"); d.wait("menu_play") } }
}
