package com.mayank.shaadiplanner

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.shaadiplanner.domain.Event
import com.mayank.shaadiplanner.domain.Guest
import com.mayank.shaadiplanner.domain.Rsvp
import com.mayank.shaadiplanner.domain.Side
import com.mayank.shaadiplanner.domain.Task
import com.mayank.shaadiplanner.domain.Vendor
import com.mayank.shaadiplanner.domain.VendorCat
import com.mayank.shaadiplanner.domain.VendorPayment
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/shaadiplanner_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            r.saveEvent(Event("Riya weds Arjun", t.plusDays(68), "Shree Palace, Jaipur", 18_00_000_00))
            suspend fun vendor(n: String, c: VendorCat, agreed: Long, paid: List<Long>, due: Int? = null) {
                val id = r.saveVendor(Vendor(0, n, c, "98290" + (10000 + n.length * 731), agreed, due?.let { t.plusDays(it.toLong()) }))
                paid.forEachIndexed { i, p -> r.savePayment(VendorPayment(0, id, t.minusDays(60L - i * 20), p, "Advance")) }
            }
            vendor("Shree Palace", VendorCat.VENUE, 6_50_000_00, listOf(2_00_000_00, 1_00_000_00), 40)
            vendor("Annapurna Caterers", VendorCat.CATERING, 4_80_000_00, listOf(1_00_000_00), 55)
            vendor("Phoolwala Decor", VendorCat.DECOR, 1_75_000_00, listOf(50_000_00), 60)
            vendor("Click Studio", VendorCat.PHOTO, 1_20_000_00, listOf(40_000_00, 20_000_00))
            vendor("DJ Sonu", VendorCat.MUSIC, 45_000_00, listOf(10_000_00))
            vendor("Glam by Neha", VendorCat.MAKEUP, 60_000_00, listOf(15_000_00))
            vendor("Panditji (Sharma)", VendorCat.PANDIT, 21_000_00, listOf())
            val g = listOf(
                Triple("Sharma family (Chacha ji)", Side.BRIDE, 5), Triple("Gupta family", Side.GROOM, 4), Triple("Mehta uncle", Side.BRIDE, 2),
                Triple("Office friends", Side.GROOM, 12), Triple("Nani ji", Side.BRIDE, 1), Triple("Verma family", Side.GROOM, 6),
                Triple("College friends", Side.BRIDE, 10), Triple("Bua ji (Ajmer)", Side.GROOM, 3), Triple("Neighbours", Side.BOTH, 8))
            val rs = listOf(Rsvp.YES, Rsvp.YES, Rsvp.MAYBE, Rsvp.YES, Rsvp.YES, Rsvp.PENDING, Rsvp.YES, Rsvp.NO, Rsvp.PENDING)
            g.forEachIndexed { i, (n, side, p) -> r.saveGuest(Guest(0, n, side, if (side == Side.BRIDE) "Family" else "Friends", "", p, rs[i], i < 6)) }
            r.addTasks(listOf(
                Task(0, "Book venue", t.minusDays(50), true), Task(0, "Finalise caterer menu", t.minusDays(10), true),
                Task(0, "Print wedding cards", t.plusDays(5)), Task(0, "Send invites (WhatsApp + cards)", t.plusDays(12)),
                Task(0, "Bridal lehenga trial", t.plusDays(20)), Task(0, "Book cars for baraat", t.plusDays(30)),
                Task(0, "Mehendi artist", t.plusDays(35)), Task(0, "Return gifts", t.plusDays(50))))
        }
        val s = Shooter(rule, "shaadiplanner_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("home").use {
                s.shot("${lang}_1_home")
                s.tap("tab_guests"); s.waitTag("guests")
                s.shot("${lang}_2_guests")
                s.tap("tab_budget"); s.waitTag("budget")
                s.shot("${lang}_3_budget")
                s.tap("tab_tasks"); s.waitTag("tasks")
                s.shot("${lang}_4_tasks")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
