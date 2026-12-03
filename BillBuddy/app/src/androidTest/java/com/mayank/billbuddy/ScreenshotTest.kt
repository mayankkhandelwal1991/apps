package com.mayank.billbuddy

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.domain.BillKind.*
import com.mayank.billbuddy.domain.Payment
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.domain.Repeat.*
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

/**
 * Store screenshots with fictional demo data, EN + HI.
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/billbuddy_screens/
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val zone = ZoneId.systemDefault()
    private val today = LocalDate.of(2026, 12, 3)

    private fun shot(name: String) {
        rule.waitForIdle(); Thread.sleep(900)
        inst.uiAutomation.executeShellCommand("mkdir -p /sdcard/billbuddy_screens").close()
        inst.uiAutomation.executeShellCommand("screencap -p /sdcard/billbuddy_screens/$name.png").use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    }

    /** Returns the id of the car loan, shown on the detail screenshot. */
    private fun seed(hi: Boolean): Long = runBlocking {
        val c = TestSupport.freshApp(onboarded = true, clock = Clock.fixed(today.atTime(10, 0).atZone(zone).toInstant(), zone))
        val r = c.repository
        fun n(en: String, h: String) = if (hi) h else en
        suspend fun add(name: String, kind: BillKind, rupees: Int?, due: LocalDate, repeat: Repeat, autopay: Boolean = false, emis: Int? = null, remind: Int = 3) =
            r.save(Bill(0, name, kind, rupees?.let { it * 100L }, due, repeat, remindDaysBefore = remind, autopay = autopay, installmentsLeft = emis))
        suspend fun paid(id: Long, name: String, kind: BillKind, rupees: Int, due: LocalDate, on: LocalDate, note: String = "") =
            r.settle(r.get(id)!!.copy(), Payment(0, id, name, kind, rupees * 100L, due, on, note))

        val power = n("Home electricity", "घर की बिजली")
        val idPower = add(power, ELECTRICITY, 1840, LocalDate.of(2026, 12, 1), MONTHLY)
        val mobile = n("Mobile postpaid", "मोबाइल पोस्टपेड")
        val idMobile = add(mobile, MOBILE, 399, LocalDate.of(2026, 12, 5), MONTHLY)
        val rent = n("House rent", "मकान किराया")
        val idRent = add(rent, RENT, 18000, LocalDate.of(2026, 12, 7), MONTHLY)
        add(n("Credit card", "क्रेडिट कार्ड"), CREDIT_CARD, null, LocalDate.of(2026, 12, 8), MONTHLY)
        val car = n("Car loan EMI", "कार लोन EMI")
        val idCar = add(car, LOAN_EMI, 12450, LocalDate.of(2026, 12, 10), MONTHLY, autopay = true, emis = 18)
        val sip = n("Mutual fund SIP", "म्यूचुअल फ़ंड SIP")
        val idSip = add(sip, INVESTMENT, 5000, LocalDate.of(2026, 12, 15), MONTHLY, autopay = true)
        val wifi = n("Home Wi-Fi", "घर का वाई-फ़ाई")
        val idWifi = add(wifi, BROADBAND, 589, LocalDate.of(2026, 12, 18), MONTHLY)
        add(n("OTT subscription", "OTT सब्सक्रिप्शन"), SUBSCRIPTION, 149, LocalDate.of(2026, 12, 22), MONTHLY)
        add(n("School fees", "स्कूल फ़ीस"), FEES, 18500, LocalDate.of(2027, 1, 10), QUARTERLY, remind = 7)
        add(n("Society maintenance", "सोसाइटी मेंटेनेंस"), MAINTENANCE, 2500, LocalDate.of(2027, 1, 1), QUARTERLY)
        add(n("Health insurance", "हेल्थ इंश्योरेंस"), INSURANCE, 24600, LocalDate.of(2027, 2, 14), YEARLY, remind = 7)
        val dth = n("DTH recharge", "DTH रिचार्ज")
        val idDth = add(dth, DTH, 350, LocalDate.of(2027, 1, 1), MONTHLY)
        val water = n("Water bill", "पानी का बिल")
        val idWater = add(water, WATER, 420, LocalDate.of(2027, 2, 2), BIMONTHLY)

        // Past payments (history and the car loan's detail screen).
        for (m in 7..11) paid(idCar, car, LOAN_EMI, 12450, LocalDate.of(2026, m, 10), LocalDate.of(2026, m, 10), n("Autopay", "ऑटोपे"))
        paid(idPower, power, ELECTRICITY, 2130, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 10, 30), "UPI")
        paid(idWifi, wifi, BROADBAND, 589, LocalDate.of(2026, 11, 18), LocalDate.of(2026, 11, 17))
        paid(idDth, dth, DTH, 350, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 1))
        paid(idMobile, mobile, MOBILE, 399, LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 4), "UPI")
        paid(idRent, rent, RENT, 18000, LocalDate.of(2026, 11, 7), LocalDate.of(2026, 11, 6), n("Bank transfer", "बैंक ट्रांसफ़र"))
        paid(idSip, sip, INVESTMENT, 5000, LocalDate.of(2026, 11, 15), LocalDate.of(2026, 11, 15), n("Autopay", "ऑटोपे"))
        paid(idDth, dth, DTH, 350, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1))
        paid(idWater, water, WATER, 420, LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 2))
        idCar
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        for (lang in listOf("en", "hi")) {
            val carId = seed(lang == "hi")
            TestSupport.setLocale(lang)
            ActivityScenario.launch(MainActivity::class.java).use { sc ->
                if (!runCatching { rule.waitUntilAtLeastOneExists(hasTestTag("home_due"), 8_000); true }.getOrDefault(false)) {
                    sc.recreate(); rule.waitUntilAtLeastOneExists(hasTestTag("home_due"), 30_000)
                }
                shot("${lang}_1_bills")
                rule.onNodeWithTag("fab_add").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("kind_electricity"), 20_000)
                rule.onNodeWithTag("kind_broadband").performClick()
                rule.onNodeWithTag("edit_name").performTextInput(if (lang == "hi") "ऑफ़िस इंटरनेट" else "Office internet")
                rule.onNodeWithTag("edit_amount").performTextInput("999")
                androidx.test.espresso.Espresso.closeSoftKeyboard()
                rule.onNodeWithTag("edit_amount").performScrollTo()
                shot("${lang}_2_add_bill")
                rule.onNodeWithTag("nav_back").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("tab_calendar"), 20_000)
                rule.onNodeWithTag("tab_calendar").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("day_10"), 20_000)
                shot("${lang}_3_calendar")
                rule.onNodeWithTag("tab_home").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("bill_$carId"), 20_000)
                rule.onNodeWithTag("bill_$carId").performScrollTo().performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("detail_pay"), 20_000)
                shot("${lang}_4_bill_detail")
                rule.onNodeWithTag("nav_back").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("tab_history"), 20_000)
                rule.onNodeWithTag("tab_history").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("month_prev"), 20_000)
                rule.onNodeWithTag("month_prev").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("history_total"), 20_000)
                shot("${lang}_5_paid")
                rule.onNodeWithTag("tab_settings").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("hour_8"), 20_000)
                shot("${lang}_6_reminders")
                rule.onNodeWithTag("tab_home").performClick()
            }
        }
        TestSupport.setLocale("en")
    }
}
