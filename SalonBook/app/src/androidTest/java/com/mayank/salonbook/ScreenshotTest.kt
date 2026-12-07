package com.mayank.salonbook

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.salonbook.domain.Customer
import com.mayank.salonbook.domain.Item
import com.mayank.salonbook.domain.PayMode
import com.mayank.salonbook.domain.Service
import com.mayank.salonbook.domain.Visit
import com.mayank.salonbook.domain.VisitStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/salonbook_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var pooja = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            val menu = listOf(Item("Haircut", 250_00), Item("Hair spa", 900_00), Item("Facial", 1200_00), Item("Threading", 50_00),
                Item("Waxing (full arms)", 400_00), Item("Hair colour", 1800_00), Item("Beard trim", 100_00), Item("Manicure", 500_00))
            menu.forEach { r.saveService(Service(0, it.name, it.pricePaise, 30)) }
            fun m(n: String) = menu.first { it.name == n }
            pooja = r.saveCustomer(Customer(0, "Pooja Agarwal", "9829045671", "Prefers Anita", t.minusMonths(8)))
            val ritu = r.saveCustomer(Customer(0, "Ritu Saxena", "9414056782", since = t.minusMonths(4)))
            val aman = r.saveCustomer(Customer(0, "Aman Khan", "9928067893", since = t.minusMonths(2)))
            val sneha = r.saveCustomer(Customer(0, "Sneha Kapoor", "9460078904", since = t.minusMonths(6)))
            val kiran = r.saveCustomer(Customer(0, "Kiran Bhatt", "9351089015", since = t.minusDays(20)))
            suspend fun v(c: Long, n: String, d: java.time.LocalDate, h: Int, mins: Int, items: List<Item>, staff: String,
                          st: VisitStatus = VisitStatus.BOOKED, paid: Long = 0, mode: PayMode = PayMode.UPI) =
                r.saveVisit(Visit(0, c, n, d, h, mins, items, staff, st, 0, paid, mode))
            // Today: done in the morning, booked for later.
            v(pooja, "Pooja Agarwal", t, 10 * 60, 60, listOf(m("Facial"), m("Threading")), "Anita", VisitStatus.DONE, 1250_00)
            v(aman, "Aman Khan", t, 11 * 60, 30, listOf(m("Haircut"), m("Beard trim")), "Raju")
            v(ritu, "Ritu Saxena", t, 12 * 60 + 30, 90, listOf(m("Hair colour"), m("Hair spa")), "Anita")
            v(sneha, "Sneha Kapoor", t, 15 * 60, 45, listOf(m("Waxing (full arms)"), m("Manicure")), "Meena")
            v(kiran, "Kiran Bhatt", t, 17 * 60 + 30, 30, listOf(m("Haircut")), "Raju")
            // History this month and last.
            for (i in 1L..24L) {
                val c = listOf(pooja, ritu, aman, sneha, kiran)[(i % 5).toInt()]
                val name = listOf("Pooja Agarwal", "Ritu Saxena", "Aman Khan", "Sneha Kapoor", "Kiran Bhatt")[(i % 5).toInt()]
                val items = listOf(listOf(m("Haircut")), listOf(m("Facial")), listOf(m("Hair spa"), m("Threading")), listOf(m("Manicure")))[(i % 4).toInt()]
                val total = items.sumOf { it.pricePaise }
                v(c, name, t.minusDays(i * 2), (10 + (i % 7).toInt()) * 60, 45, items, listOf("Anita", "Raju", "Meena")[(i % 3).toInt()],
                    VisitStatus.DONE, if (i == 5L) total - 200_00 else total, if (i % 3 == 0L) PayMode.CASH else PayMode.UPI)
            }
        }
        val s = Shooter(rule, "salonbook_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("schedule").use {
                s.shot("${lang}_1_schedule")
                s.tap("tab_customers"); s.waitTag("customers")
                s.tap("customer_$pooja"); s.waitTag("customer")
                s.shot("${lang}_2_customer")
                s.tap("nav_back"); s.waitTag("customers")
                s.tap("tab_earnings"); s.waitTag("earnings")
                s.tap("month_prev")
                s.shot("${lang}_3_earnings")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
