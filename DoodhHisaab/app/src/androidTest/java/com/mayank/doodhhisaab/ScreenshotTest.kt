package com.mayank.doodhhisaab

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.doodhhisaab.domain.Kind
import com.mayank.doodhhisaab.domain.Payment
import com.mayank.doodhhisaab.domain.Service
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/doodhhisaab_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    private fun svc(name: String, k: Kind, usual: Int = k.usual, start: java.time.LocalDate) =
        Service(0, name, k, k.mode, k.unit, usual, start = start)

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        val start = t.minusMonths(2).withDayOfMonth(1)
        var milk = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            milk = r.addService(svc("Gopal Dairy", Kind.MILK, 1500, start), 64_00)
            val paper = r.addService(svc("Dainik Bhaskar", Kind.NEWSPAPER, start = start), 6_00)
            val water = r.addService(svc("RO water can", Kind.WATER, start = start), 30_00)
            val maid = r.addService(svc("Sunita (maid)", Kind.MAID, start = start), 3500_00)
            // Last month: two days missed, one day extra milk.
            val prev = t.minusMonths(1).withDayOfMonth(1)
            r.setDay(milk, prev.plusDays(6), 0)
            r.setDay(milk, prev.plusDays(7), 0)
            r.setDay(milk, prev.plusDays(14), 2500)
            r.setDay(water, prev.plusDays(20), 2000)
            r.setDay(milk, t.minusDays(1), 2000)
            r.savePayment(Payment(0, milk, prev.plusDays(4), 2880_00, "UPI"))
            r.savePayment(Payment(0, paper, prev.plusDays(2), 180_00))
            r.savePayment(Payment(0, maid, prev.plusDays(1), 3500_00))
        }
        val s = Shooter(rule, "doodhhisaab_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("today").use {
                s.shot("${lang}_1_today")
                s.tap("tab_bills"); s.waitTag("bills")
                s.tap("month_prev")
                s.shot("${lang}_2_bills")
                s.tap("bill_$milk"); s.waitTag("service")
                s.tap("month_prev")
                s.shot("${lang}_3_milk_hisaab")
                s.tap("nav_back"); s.waitTag("bills")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
