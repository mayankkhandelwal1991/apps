package com.mayank.shapebuilder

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
    }

    @Test fun dragAndTapToBuildTheHouse() {
        val b = Build(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("board")
            d.placeByDrag(b, b.pieces[0]); d.wait("placed_1")
            d.solve(b)
            d.wait("built"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("placed_0")
        }
    }

    @Test fun wrongShapeIsAMistakeAndUnturnedShapeIsNudged() {
        val b = Build(Levels.level(12))
        launchGame().use {
            sp.edit().putInt("stars_11", 3).commit(); d.tap("menu_play"); d.tap("level_12"); d.wait("board")
            val p = b.pieces.first { b.fit(it).second > 0 }; val (slot, _) = b.fit(p)
            d.tap("piece_${p.id}"); d.tap("slot_$slot"); assertTrue(d.has("slot_$slot"))     // needs turning: stays out
            val other = b.slots.indices.first { b.slots[it].kind != p.kind }
            d.tap("slot_$other"); b.place(p, other); assertTrue(d.has("placed_0"))
            d.solve(b)
            d.wait("result"); assertEquals(2, sp.getInt("stars_12", 0))
        }
    }

    @Test fun silhouetteLevelWithTurning() {
        sp.edit().putInt("stars_29", 3).commit()
        val b = Build(Levels.level(30))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_30"); d.wait("board")
            val p = b.pieces.first { b.fit(it).second > 0 }
            d.tap("piece_${p.id}"); d.tap("piece_${p.id}"); b.turn(p); d.wait("rot_${p.id}_${p.rot}")   // tapping again turns it
            d.placeByTaps(b, p, selected = true)
            d.solve(b)
            d.wait("built"); d.wait("result"); assertEquals(3, sp.getInt("stars_30", 0))
        }
    }

    @Test fun dailyBuildBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("board")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
