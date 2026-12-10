package com.mayank.honeyhive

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

    @Test fun tappingBuyingAndHiringWork() {
        launchGame().use { d.wait("menu_play"); rule.mainClock.autoAdvance = false; d.hit("menu_play"); d.until(5000, "places"); d.hit("buy_0"); check(d.has("lv_0_1"))
            repeat(40) { if (d.has("pot_0")) d.hit("pot_0"); d.step(1100) }
            d.hit("buy_0"); check(d.has("lv_0_2")); d.hit("goals"); d.step(800); d.hit("goals_ok"); d.step(600); d.hit("queen"); d.step(800); d.hit("queen_no"); d.step(4000)
            d.hit("level_back"); d.until(5000, "menu_play"); check(sp.getString("hive", "")!!.contains(";2,")) }
    }
    @Test fun helpersWorkWhileAway() {
        val h = Hive().apply { honey = 100.0; level[0] = 30; helper[0] = true }
        sp.edit().putString("hive", h.save()).putString("hive_at", (System.currentTimeMillis() - 3_600_000).toString()).commit()
        launchGame().use { d.wait("menu_play"); rule.mainClock.autoAdvance = false; d.hit("menu_play"); d.until(5000, "gift_ok"); d.hit("gift_ok"); d.step(800); check(Hive.load(sp.getString("hive", "")!!).honey > 3600 * h.rate() * .9) }
    }
    @Test fun aNewQueenStartsAFreshHive() {
        val h = Hive().apply { honey = 1e9; total = 9e8; level[0] = 200; level[1] = 100 }
        sp.edit().putString("hive", h.save()).putString("hive_at", System.currentTimeMillis().toString()).commit()
        launchGame().use { d.wait("menu_play"); rule.mainClock.autoAdvance = false; d.hit("menu_play"); d.until(5000, "queen"); d.hit("queen"); d.step(800); d.hit("queen_yes"); d.step(4500); val g = Hive.load(sp.getString("hive", "")!!); check(g.queens == 3 && g.level[0] == 0) }
    }
}
