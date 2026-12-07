package com.mayank.staffbook

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.staffbook.domain.Entry
import com.mayank.staffbook.domain.EntryKind
import com.mayank.staffbook.domain.Mark
import com.mayank.staffbook.domain.PayType
import com.mayank.staffbook.domain.Staff
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/staffbook_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var ramesh = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            val start = t.minusMonths(1).withDayOfMonth(1)
            ramesh = r.saveStaff(Staff(0, "Ramesh Kumar", "9829012345", "Shop helper", PayType.MONTHLY, 12000_00, start))
            val sita = r.saveStaff(Staff(0, "Sita Devi", "9414023456", "Cook", PayType.MONTHLY, 9000_00, start))
            val mohan = r.saveStaff(Staff(0, "Mohan Lal", "9928034567", "Driver", PayType.MONTHLY, 15000_00, start))
            val raju = r.saveStaff(Staff(0, "Raju", "9460045678", "Loading (daily)", PayType.DAILY, 600_00, start))
            val all = listOf(ramesh, sita, mohan, raju)
            // November (full) and December so far.
            var d = t.minusMonths(1).withDayOfMonth(1)
            while (d.isBefore(t)) {
                all.forEachIndexed { i, id ->
                    val m = when {
                        d.dayOfWeek == java.time.DayOfWeek.SUNDAY -> if (i == 3) null else Mark.LEAVE
                        (d.dayOfMonth + i * 7) % 17 == 0 -> Mark.ABSENT
                        (d.dayOfMonth + i * 5) % 13 == 0 -> Mark.HALF
                        else -> Mark.PRESENT
                    }
                    r.mark(id, d, m)
                }
                d = d.plusDays(1)
            }
            r.mark(ramesh, t, Mark.PRESENT); r.mark(sita, t, Mark.PRESENT); r.mark(mohan, t, Mark.HALF)
            val nov = t.minusMonths(1)
            r.saveEntry(Entry(0, ramesh, EntryKind.ADVANCE, nov.withDayOfMonth(12), 2000_00, "Festival"))
            r.saveEntry(Entry(0, ramesh, EntryKind.OVERTIME, nov.withDayOfMonth(25), 500_00, "Sunday stock count"))
            r.saveEntry(Entry(0, ramesh, EntryKind.SALARY, t.minusDays(2), 9700_00, "November salary"))
            r.saveEntry(Entry(0, sita, EntryKind.SALARY, t.minusDays(2), 9000_00))
            r.saveEntry(Entry(0, mohan, EntryKind.ADVANCE, t.minusDays(1), 3000_00))
        }
        val s = Shooter(rule, "staffbook_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("attendance").use {
                s.shot("${lang}_1_attendance")
                s.tap("tab_staff"); s.waitTag("staff_list")
                s.shot("${lang}_2_staff")
                s.tap("staff_$ramesh"); s.waitTag("staff")
                s.tap("month_prev")
                s.shot("${lang}_3_salary")
                s.tap("nav_back"); s.waitTag("staff_list")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
