package com.mayank.tuitionfees

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.tuitionfees.domain.Batch
import com.mayank.tuitionfees.domain.PayMode
import com.mayank.tuitionfees.domain.Payment
import com.mayank.tuitionfees.domain.Student
import java.time.LocalTime
import java.time.YearMonth
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/tuitionfees_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        val joined = t.minusMonths(4).withDayOfMonth(1)
        var aarav = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            val b10 = r.saveBatch(Batch(0, "Class 10 Maths", time = LocalTime.of(16, 0), feePaise = 1500_00))
            val b8 = r.saveBatch(Batch(0, "Class 8 Science", time = LocalTime.of(17, 30), feePaise = 1000_00))
            val kids = listOf(
                Triple("Aarav Sharma", "Sunita Sharma", b10), Triple("Ishita Gupta", "Rakesh Gupta", b10), Triple("Kabir Singh", "Pooja Singh", b10),
                Triple("Meera Jain", "Anil Jain", b10), Triple("Vivaan Agarwal", "Neeta Agarwal", b8), Triple("Diya Mathur", "Sanjay Mathur", b8),
                Triple("Arjun Saini", "Kavita Saini", b8))
            val ids = kids.mapIndexed { i, (n, p, b) ->
                r.addStudent(Student(0, n, p, "98290" + (21000 + i * 1111), b, joined = joined), if (b == b10) 1500_00 else 1000_00)
            }
            aarav = ids[0]
            val now = YearMonth.from(t)
            ids.forEachIndexed { i, id ->
                val fee = if (i < 4) 1500_00L else 1000_00L
                for (k in 4 downTo 1) {
                    val m = now.minusMonths(k.toLong())
                    if (i == 2 && k == 1) continue           // Kabir: November unpaid
                    val amt = if (i == 5 && k == 1) fee / 2 else fee  // Diya: half paid
                    r.savePayment(Payment(0, id, m, m.atDay(5), amt, if (i % 2 == 0) PayMode.UPI else PayMode.CASH))
                }
                if (i in listOf(0, 1, 4)) r.savePayment(Payment(0, id, now, t.minusDays(1), fee, PayMode.UPI))
            }
            r.markAll(ids.take(4), t.minusDays(1), true)
            r.markAll(ids.drop(4), t.minusDays(1), true)
            r.mark(ids[3], t.minusDays(1), false)
        }
        val s = Shooter(rule, "tuitionfees_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("classes").use {
                s.shot("${lang}_1_classes")
                s.tap("tab_fees"); s.waitTag("fees")
                s.shot("${lang}_2_fees")
                s.tap("tab_students"); s.waitTag("students")
                s.tap("student_$aarav"); s.waitTag("student")
                s.shot("${lang}_3_student")
                s.tap("nav_back"); s.waitTag("students")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
