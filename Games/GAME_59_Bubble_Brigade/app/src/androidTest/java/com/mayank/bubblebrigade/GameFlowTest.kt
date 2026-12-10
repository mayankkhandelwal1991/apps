package com.mayank.bubblebrigade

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
        launchGame().use { d.tap("menu_play"); d.enter("level_1"); d.begin(1); var t = 0
            d.until(400_000, "result", "result_fail") { if (t++ % 60 == 30 && !d.has("result")) d.keepBuilding(1); if (d.has("go")) d.hit("go") }
            check(d.has("result")); check(sp.getInt("stars_1", 0) > 0); d.hit("result_next"); d.until(5000, "yard") }
    }
    @Test fun losingLetsYouTryAgain() {
        launchGame().use { d.tap("menu_play"); d.enter("level_1"); d.until(5000, "go"); d.hit("go"); d.until(400_000, "result_fail") { if (d.has("go")) d.hit("go") }; d.hit("result_again"); d.until(5000, "yard"); check(sp.getInt("stars_1", 0) == 0) }
    }
    @Test fun upgradeSellAndBack() {
        launchGame().use { d.tap("menu_play"); d.enter("level_1"); d.begin(1); d.hit("fast"); d.hit("level_back"); d.until(5000, "levels"); d.free(); d.tap("levels_back"); d.wait("menu_play") }
    }
}
