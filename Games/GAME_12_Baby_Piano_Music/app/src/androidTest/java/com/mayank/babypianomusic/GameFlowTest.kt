package com.mayank.babypianomusic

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

    @Before fun fresh() {
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (i in Songs.all.indices) sp.edit().putBoolean("heard_$i", true).commit()      // skip the automatic first listen
    }

    @Test fun freePlayEveryInstrumentEveryKey() {
        launchGame().use {
            d.tap("menu_play"); d.tap("home_instr_0"); d.wait("key_0")
            for (i in 0 until 3) { d.tap("instr_$i"); for (k in 0 until 8) d.key(k) }
            d.wait("played")
        }
    }

    @Test fun playASongPerfectlyForThreeStars() {
        val song = Songs.all[1]
        launchGame().use {
            d.tap("menu_play"); d.tap("home_songs"); d.tap("song_1", scroll = "songbook"); d.wait("key_0")
            for (n in song.notes) d.key(n)
            d.wait("result"); assertEquals(3, sp.getInt("stars_2", 0))
            d.tap("result_next"); d.wait("key_0")
        }
    }

    @Test fun wrongKeysCostStarsButTheSongGoesOn() {
        val song = Songs.all[0]
        launchGame().use {
            d.tap("menu_play"); d.tap("home_songs"); d.tap("song_0", scroll = "songbook"); d.wait("key_0")
            d.key(7); d.key(6); d.key(5)                         // song starts on key 0
            d.wait("progress_0")
            for (n in song.notes) d.key(n)
            d.wait("result"); assertTrue(sp.getInt("stars_1", 0) in 1..2)
        }
    }

    @Test fun listenPlaysTheDemoThenSongOfTheDayAndGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("listen"); d.tap("listen"); d.pass(25_000)
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
