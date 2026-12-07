package com.mayank.gymdesk

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gymdesk.domain.Member
import com.mayank.gymdesk.domain.Membership
import com.mayank.gymdesk.domain.PayMode
import com.mayank.gymdesk.domain.Payment
import com.mayank.gymdesk.domain.Plan
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/gymdesk_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var rahul = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            r.savePlan(Plan(0, "Monthly", 1, pricePaise = 1200_00))
            r.savePlan(Plan(0, "Quarterly", 3, pricePaise = 3200_00))
            r.savePlan(Plan(0, "Yearly", 12, pricePaise = 11000_00))
            suspend fun add(name: String, phone: String, batch: String, plan: String, months: Long, price: Long, start: LocalDate, paid: Long, mode: PayMode = PayMode.UPI): Long =
                r.addMember(Member(name = name, phone = phone, batch = batch, joined = start),
                    Membership(0, 0, plan, start, start.plusMonths(months).minusDays(1), price),
                    if (paid > 0) Payment(0, 0, start, paid, mode) else null)
            rahul = add("Rahul Sharma", "9829012345", "Morning 6 am", "Quarterly", 3, 3200_00, t.minusDays(40), 3200_00)
            add("Priya Mehta", "9414023456", "Evening 6 pm", "Monthly", 1, 1200_00, t.minusDays(27), 1200_00)
            add("Vikram Singh", "9928034567", "Morning 6 am", "Monthly", 1, 1200_00, t.minusDays(35), 1200_00, PayMode.CASH)
            val neha = add("Neha Joshi", "9460045678", "Zumba", "Yearly", 12, 11000_00, t.minusDays(100), 8000_00)
            r.savePayment(Payment(0, neha, t.minusDays(1), 1500_00, PayMode.UPI, "2nd instalment"))
            add("Sanjay Gupta", "9783078901", "Morning 6 am", "Monthly", 1, 1200_00, t.minusDays(1), 1200_00)
            add("Arjun Rathore", "9351056789", "Evening 6 pm", "Monthly", 1, 1200_00, t.minusDays(2), 600_00, PayMode.CASH)
            add("Kavita Jain", "9887067890", "Zumba", "Quarterly", 3, 3200_00, t.minusDays(12), 3200_00)
            for (i in 1..20) r.setCheckIn(rahul, t.minusDays(i.toLong() * 2), true)
            r.setCheckIn(rahul, t, true)
        }
        val s = Shooter(rule, "gymdesk_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("members").use {
                s.shot("${lang}_1_members")
                s.tap("member_$rahul"); s.waitTag("member")
                s.shot("${lang}_2_member")
                s.tap("nav_back"); s.waitTag("members")
                s.tap("tab_money"); s.waitTag("money")
                s.shot("${lang}_3_money")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
