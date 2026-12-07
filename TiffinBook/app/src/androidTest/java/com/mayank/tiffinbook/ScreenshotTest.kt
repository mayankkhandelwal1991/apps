package com.mayank.tiffinbook

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.tiffinbook.domain.Customer
import com.mayank.tiffinbook.domain.Meal
import com.mayank.tiffinbook.domain.PayMode
import com.mayank.tiffinbook.domain.Payment
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/tiffinbook_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        val start = t.minusMonths(1).withDayOfMonth(1)
        val nov = t.minusMonths(1).withDayOfMonth(1)
        val l = 1 shl Meal.LUNCH.bit; val dn = 1 shl Meal.DINNER.bit; val b = 1 shl Meal.BREAKFAST.bit
        var ankit = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            ankit = r.addCustomer(Customer(0, "Ankit (PG room 4)", "9829012345", meals = l or dn, start = start), 70_00)
            val priya = r.addCustomer(Customer(0, "Priya Sharma", "9414023456", meals = l, start = start), 80_00)
            val office = r.addCustomer(Customer(0, "Sai Infotech office", "9928034567", meals = l, tiffins = 6, start = start), 65_00)
            val rohan = r.addCustomer(Customer(0, "Rohan Mehta", "9460045678", meals = b or l or dn, start = start), 50_00)
            val neha = r.addCustomer(Customer(0, "Neha Jain", "9351056789", meals = dn, start = start), 90_00)
            r.setMeal(ankit, nov.plusDays(9), Meal.DINNER, 0)
            r.setMeal(ankit, nov.plusDays(10), Meal.DINNER, 0)
            r.setMeal(ankit, nov.plusDays(16), Meal.LUNCH, 2)
            r.setMeal(priya, nov.plusDays(3), Meal.LUNCH, 0)
            r.setMeal(office, nov.plusDays(19), Meal.LUNCH, 9)
            r.setMeal(neha, t, Meal.DINNER, 0)
            r.savePayment(Payment(0, ankit, nov.plusDays(2), 4000_00, PayMode.UPI))
            r.savePayment(Payment(0, priya, nov.plusDays(1), 2400_00, PayMode.UPI))
            r.savePayment(Payment(0, office, nov.plusDays(5), 11700_00, PayMode.OTHER))
            r.savePayment(Payment(0, rohan, t.minusDays(2), 4500_00, PayMode.CASH))
        }
        val s = Shooter(rule, "tiffinbook_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("kitchen").use {
                s.shot("${lang}_1_kitchen")
                s.tap("tab_dues"); s.waitTag("dues")
                s.shot("${lang}_2_dues")
                s.tap("due_$ankit"); s.waitTag("customer")
                s.tap("month_prev")
                s.shot("${lang}_3_customer_bill")
                s.tap("nav_back"); s.waitTag("dues")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
