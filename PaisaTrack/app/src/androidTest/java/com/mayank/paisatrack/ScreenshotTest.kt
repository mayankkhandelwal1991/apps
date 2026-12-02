package com.mayank.paisatrack

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.Category.*
import com.mayank.paisatrack.domain.PayMode
import com.mayank.paisatrack.domain.PayMode.*
import com.mayank.paisatrack.domain.Txn
import com.mayank.paisatrack.domain.TxnType
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

/**
 * Store screenshots with fictional demo data, EN + HI.
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/paisatrack_screens/
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val zone = ZoneId.systemDefault()
    private val now = LocalDateTime.of(2026, 11, 26, 19, 30)

    private fun shot(name: String) {
        rule.waitForIdle(); Thread.sleep(900)
        inst.uiAutomation.executeShellCommand("mkdir -p /sdcard/paisatrack_screens").close()
        inst.uiAutomation.executeShellCommand("screencap -p /sdcard/paisatrack_screens/$name.png").use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    }

    private fun seed() = runBlocking {
        val c = TestSupport.freshApp(onboarded = true, members = listOf("Priya", "Aarav"), clock = Clock.fixed(now.atZone(zone).toInstant(), zone))
        val r = c.repository
        fun t(m: YearMonth, day: Int, hour: Int, type: TxnType, rupees: Int, cat: Category, note: String, mode: PayMode, who: String = "") =
            Txn(0, type, rupees * 100L, cat, note, m.atDay(day).atTime(hour, 15).atZone(zone).toInstant().toEpochMilli(), mode, who)
        for (back in 5 downTo 0) {
            val m = YearMonth.from(now).minusMonths(back.toLong())
            val k = back % 3
            val last = if (back == 0) now.dayOfMonth else m.lengthOfMonth()
            listOf(
                t(m, 1, 9, TxnType.INCOME, 68000, SALARY, "Salary", BANK),
                t(m, 3, 10, TxnType.EXPENSE, 16000, RENT, "House rent", BANK),
                t(m, 5, 11, TxnType.EXPENSE, 7450, EMI, "Bike EMI", BANK),
                t(m, 7, 18, TxnType.EXPENSE, 2850 + 300 * k, GROCERY, "Monthly ration", UPI, "Priya"),
                t(m, 9, 20, TxnType.EXPENSE, 1199, BILLS, "Electricity bill", UPI),
                t(m, 10, 13, TxnType.EXPENSE, 420 + 60 * k, FOOD, "Office lunch", UPI),
                t(m, 12, 19, TxnType.EXPENSE, 1500 + 400 * k, TRANSPORT, "Petrol", CARD),
                t(m, 14, 17, TxnType.EXPENSE, 680, HEALTH, "Medicines", CASH, "Priya"),
                t(m, 16, 12, TxnType.EXPENSE, 2499 - 500 * k, SHOPPING, "School shoes", UPI, "Aarav"),
                t(m, 18, 16, TxnType.EXPENSE, 1250, EDUCATION, "Tuition fees", UPI, "Aarav"),
                t(m, 20, 21, TxnType.EXPENSE, 760 + 120 * k, FUN, "Movie night", UPI),
                t(m, 21, 10, TxnType.INCOME, 4500, BUSINESS, "Tuition classes", UPI, "Priya"),
                t(m, 22, 8, TxnType.EXPENSE, 1340, GROCERY, "Vegetables & milk", CASH, "Priya"),
                t(m, 24, 20, TxnType.EXPENSE, 899, FOOD, "Dinner order", UPI),
                t(m, 25, 18, TxnType.EXPENSE, 399, BILLS, "Mobile recharge", UPI),
                t(m, 26, 11, TxnType.EXPENSE, 1100, FAMILY, "Birthday gift", UPI),
            ).filter { it.dateMillis <= m.atDay(last).atTime(23, 59).atZone(zone).toInstant().toEpochMilli() }
                .forEach { r.save(it) }
        }
        r.setBudget(null, 4000000)
        r.setBudget(FOOD, 200000); r.setBudget(GROCERY, 500000); r.setBudget(TRANSPORT, 250000); r.setBudget(SHOPPING, 300000)
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        seed()
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            ActivityScenario.launch(MainActivity::class.java).use { sc ->
                val home = if (lang == "hi") "होम" else "Home"
                if (!runCatching { rule.waitUntilAtLeastOneExists(hasText(home), 8_000); true }.getOrDefault(false)) {
                    sc.recreate(); rule.waitUntilAtLeastOneExists(hasText(home), 30_000)
                }
                rule.waitUntilAtLeastOneExists(hasTestTag("home_budget"), 20_000)
                shot("${lang}_1_home")
                rule.onNodeWithTag("fab_add").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("entry_amount"), 20_000)
                rule.onNodeWithTag("entry_amount").performTextInput("350")
                rule.onNodeWithTag("cat_grocery").performClick()
                rule.onNodeWithTag("entry_note").performTextInput(if (lang == "hi") "दूध और ब्रेड" else "Milk and bread")
                androidx.test.espresso.Espresso.closeSoftKeyboard()
                rule.onNodeWithTag("seg_left").performScrollTo()
                shot("${lang}_2_add_expense")
                rule.onNodeWithTag("nav_back").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("tab_history"), 20_000)
                rule.onNodeWithTag("tab_history").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("history"), 20_000)
                shot("${lang}_3_history")
                rule.onNodeWithTag("tab_budget").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("budget_food"), 20_000)
                shot("${lang}_4_budget")
                rule.onNodeWithTag("tab_reports").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("reports_trend"), 20_000)
                shot("${lang}_5_reports")
                rule.onNodeWithTag("tab_settings").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("member_add"), 20_000)
                shot("${lang}_6_family_backup")
                rule.onNodeWithTag("tab_home").performClick()
            }
        }
        TestSupport.setLocale("en")
    }
}
