package com.mayank.happypetworld

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val sp = InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("game", 0)
    private fun pet() = Pet.decode(sp.getString("pet", "")!!)!!
    private fun put(p: Pet) = sp.edit().putString("pet", p.copy(updated = System.currentTimeMillis()).encode()).commit()

    @Before fun fresh() {
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).putBoolean("sound", false).commit()
    }

    @Test fun adoptAKittenNamedLunaAndItIsKeptAfterRestart() {
        launchGame().use {
            d.tap("menu_play"); d.tap("adopt_kind_1"); d.tap("adopt_name_Luna"); d.tap("adopt_go"); d.wait("room")
        }
        assertEquals(1, pet().kind); assertEquals("Luna", pet().name)
        launchGame().use { d.tap("menu_play"); d.wait("room"); assertTrue(d.has("act_feed")) }
    }

    @Test fun feedingFillsHungerAndGivesACoin() {
        put(Pet(hunger = 30, coins = 0))
        launchGame().use {
            d.tap("menu_play"); d.wait("room"); d.tap("act_feed"); d.tap("food_0"); d.pass(1_800)
            assertEquals(50, pet().hunger); assertEquals(1, pet().coins)
            d.tap("food_3"); d.pass(1_800); assertEquals(60, pet().hunger)
            d.tap("mode_done"); d.wait("act_bath")
        }
    }

    @Test fun scrubbingWashesThePet() {
        put(Pet(clean = 20, coins = 0))
        launchGame().use {
            d.tap("menu_play"); d.wait("room"); d.tap("act_bath")
            d.scrub()
            assertEquals(100, pet().clean); assertEquals(3, pet().coins)
        }
    }

    @Test fun playCatchAndSleepRestoresEnergy() {
        put(Pet(fun_ = 40, energy = 50))
        launchGame().use {
            d.tap("menu_play"); d.wait("room"); d.tap("act_play")
            repeat(3) { d.tap("play_throw"); d.pass(1_500) }
            assertEquals(76, pet().fun_); assertEquals(41, pet().energy)
            d.tap("mode_done"); d.tap("act_sleep"); d.pass(1_000)
            Thread.sleep(3_500); d.pass(1_000)
            assertTrue("energy came back while asleep: ${pet().energy}", pet().energy > 41)
            d.tap("sleep_wake"); d.wait("act_feed")
        }
    }

    @Test fun shopBuysAndWearsAHat() {
        put(Pet(coins = 40))
        launchGame().use {
            d.tap("menu_play"); d.wait("room"); d.pat(); d.tap("act_shop")
            d.tap("shop_hat_party"); d.pass(500)
            assertEquals("hat_party", pet().hat); assertEquals(25, pet().coins)
            d.tap("shop_hat_crown"); d.pass(300); assertEquals("locked crown not bought", "hat_party", pet().hat)
            d.tap("shop_close"); d.gone("shop_close")
        }
    }

    @Test fun dailyGiftOnceThenBackAndParentalGate() {
        put(Pet(coins = 5))
        launchGame().use {
            d.tap("menu_daily"); d.tap("gift_open"); d.pass(500)
            assertEquals(15, pet().coins)
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_daily"); d.wait("room"); d.pass(500)
            assertTrue("no second gift today", !d.has("gift_open")); assertEquals(15, pet().coins)
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
