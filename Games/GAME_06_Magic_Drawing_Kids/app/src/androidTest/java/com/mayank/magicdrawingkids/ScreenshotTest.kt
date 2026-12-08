package com.mayank.magicdrawingkids

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.swipe
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.cos
import kotlin.math.sin

/** Store screenshots of real use. Run with -Pandroid.testInstrumentationRunnerArguments.screenshots=true. */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val inst = InstrumentationRegistry.getInstrumentation()
    private fun shell(c: String) = inst.uiAutomation.executeShellCommand(c).use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    private fun shot(name: String, settle: Long = 900) {
        rule.waitForIdle(); Thread.sleep(settle)
        shell("mkdir -p /sdcard/magicdrawingkids_screens"); shell("screencap -p /sdcard/magicdrawingkids_screens/$name.png")
    }

    /** A nicely coloured page for the book: a colour for each part from [plan]. */
    private fun preset(page: Int, plan: List<Int>) {
        val pg = Pages.all[page]; val f = IntArray(pg.parts.size) { Fills.NONE }
        for ((k, i) in pg.fillable.withIndex()) f[i] = plan[k % plan.size]
        inst.targetContext.getSharedPreferences("game", 0).edit().putString("page_$page", Fills.encode(f)).commit()
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        inst.targetContext.getSharedPreferences("game", 0).edit().clear().putBoolean("help_seen", true).putBoolean("music", false).commit()
        preset(1, listOf(7, 4, 2, 0, 12, 8, 8, 17, 4, 5)); preset(3, listOf(7, 10, 11, 2, 2, 101, 102, 3, 13, 13))
        preset(5, listOf(7, 15, 0, 8, 8, 8, 16, 16, 15, 15, 2, 17)); preset(8, listOf(7, 12, 11, 100, 3, 0, 0))
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("studio_book"); shot("2_studio")
            d.tap("studio_book"); d.wait("book"); shot("3_book")
            // Colouring the owl: some parts done, the next fill caught while it spreads with sparkles.
            d.tap("page_12", scroll = "book"); d.wait("canvas")
            val pg = Pages.all[12]
            val plan = listOf(7, 4, 13, 12, 12, 3, 101, 101, 2, 2)
            for ((k, part) in pg.fillable.take(pg.fillable.size - 1).withIndex()) d.colour(12, part, plan[k % plan.size])
            d.tap("fill_${Fills.STARS}", scroll = "palette")
            val (x, y) = pg.pointFor(pg.fillable.last())!!
            rule.mainClock.autoAdvance = false
            rule.onAllNodesWithTag("canvas")[0].performTouchInput { click(Offset(x / 100f * width, y / 100f * height)) }
            rule.mainClock.advanceTimeBy(220); shot("4_colouring", 300)
            rule.mainClock.autoAdvance = true; d.pass(800)
            d.tap("btn_done"); d.wait("done_book"); shot("5_done", 1500)
            d.tap("done_book"); d.wait("book"); d.tap("book_back"); d.wait("studio_doodle")
            // Magic doodle: a rainbow loop, glow, sparkles and stars.
            d.tap("studio_doodle"); d.wait("pad")
            d.tap("brush_RAINBOW"); d.tap("brush_size")
            rule.onAllNodesWithTag("pad")[0].performTouchInput {
                val pts = (0..40).map { val a = it / 40f * 2 * Math.PI; Offset(width * (.5f + .3f * cos(a).toFloat()), height * (.32f + .18f * sin(2 * a).toFloat())) }
                down(pts.first()); for (p in pts) moveTo(p); up()
            }
            d.tap("brush_size"); d.tap("brush_SPARKLE"); d.scribble(.35f)
            d.tap("brush_STAMP"); d.tap("color_0", scroll = "colors"); d.scribble(.22f)
            d.tap("brush_CRAYON"); d.tap("color_5", scroll = "colors"); d.scribble(-.2f)
            shot("6_doodle", 700)
        }
    }
}
