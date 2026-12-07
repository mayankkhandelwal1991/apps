package com.mayank.kiraayabook

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.kiraayabook.domain.Charge
import com.mayank.kiraayabook.domain.ChargeKind
import com.mayank.kiraayabook.domain.PayMode
import com.mayank.kiraayabook.domain.Payment
import com.mayank.kiraayabook.domain.Tenant
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/kiraayabook_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var first = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            val start = t.minusMonths(5).withDayOfMonth(1)
            fun tenant(name: String, unit: String, rent: Long, due: Int) =
                Tenant(0, name, "98290" + (10000 + name.length * 1111), unit, rent * 100, rent * 200, due, start)
            first = r.saveTenant(tenant("Rohit Verma", "Flat 101", 12000, 5))
            val b = r.saveTenant(tenant("Neha Gupta", "Flat 102", 11000, 5))
            val c = r.saveTenant(tenant("Amit Shah", "Shop 1", 18000, 10))
            val d = r.saveTenant(tenant("Sunita Devi", "Room 3", 6500, 1))
            r.accrueRent(t)
            for (m in 5 downTo 1) {
                val day = t.minusMonths(m.toLong()).withDayOfMonth(4)
                r.savePayment(Payment(0, first, day, 12000_00, PayMode.UPI))
                r.savePayment(Payment(0, b, day.plusDays(2), 11000_00, PayMode.BANK))
                r.savePayment(Payment(0, d, day.minusDays(2), 6500_00, PayMode.CASH))
                if (m > 1) r.savePayment(Payment(0, c, day.plusDays(6), 18000_00, PayMode.CHEQUE))
            }
            r.savePayment(Payment(0, first, t.minusDays(1), 12000_00, PayMode.UPI))
            r.saveCharge(Charge(0, first, ChargeKind.ELECTRICITY, t.minusDays(2), 1240_00, "Nov bill"))
            r.saveCharge(Charge(0, b, ChargeKind.WATER, t.minusDays(2), 300_00))
        }
        val s = Shooter(rule, "kiraayabook_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("home").use {
                s.shot("${lang}_1_tenants")
                s.tap("tenant_$first"); s.waitTag("tenant")
                s.shot("${lang}_2_tenant")
                s.tap("nav_back"); s.waitTag("home")
                s.tap("tab_collections"); s.waitTag("collections")
                s.shot("${lang}_3_collections")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
