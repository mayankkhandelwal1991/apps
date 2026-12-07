package com.mayank.medremind

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.medremind.domain.DoseStatus
import com.mayank.medremind.domain.Food
import com.mayank.medremind.domain.Form
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.domain.Person
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/medremind_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var bp = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            val me = r.savePerson(Person(0, "Me", "🙂"))
            val papa = r.savePerson(Person(0, "Papa", "👴"))
            val maa = r.savePerson(Person(0, "Maa", "👵"))
            bp = r.saveMedicine(Medicine(0, papa, "Telma 40", Form.TABLET, 1000, listOf(8 * 60), food = Food.AFTER, start = t.minusDays(90), stock = 19000, refillAt = 5000))
            val sugar = r.saveMedicine(Medicine(0, papa, "Metformin 500", Form.TABLET, 1000, listOf(8 * 60 + 30, 20 * 60 + 30), food = Food.AFTER, start = t.minusDays(90), stock = 46000))
            val d3 = r.saveMedicine(Medicine(0, maa, "Calcium + D3", Form.TABLET, 1000, listOf(14 * 60), food = Food.AFTER, start = t.minusDays(30), stock = 22000))
            val thy = r.saveMedicine(Medicine(0, maa, "Thyronorm 50", Form.TABLET, 1000, listOf(6 * 60 + 30), food = Food.EMPTY, start = t.minusDays(200)))
            r.saveMedicine(Medicine(0, me, "Vitamin B12", Form.CAPSULE, 1000, listOf(21 * 60), food = Food.AFTER, start = t.minusDays(10), end = t.plusDays(20)))
            r.saveMedicine(Medicine(0, me, "Cough syrup", Form.SYRUP, 10000, listOf(9 * 60, 21 * 60), start = t.minusDays(2), end = t.plusDays(3)))
            val now = t.atTime(10, 0)
            for (i in 1L..14L) {
                val d = t.minusDays(i)
                r.mark(bp, d, 8 * 60, DoseStatus.TAKEN, d.atTime(8, 10))
                r.mark(sugar, d, 8 * 60 + 30, DoseStatus.TAKEN, d.atTime(8, 40))
                r.mark(sugar, d, 20 * 60 + 30, if (i == 4L) DoseStatus.SKIPPED else DoseStatus.TAKEN, d.atTime(20, 45))
                r.mark(thy, d, 6 * 60 + 30, DoseStatus.TAKEN, d.atTime(6, 35))
                r.mark(d3, d, 14 * 60, DoseStatus.TAKEN, d.atTime(14, 5))
            }
            r.mark(thy, t, 6 * 60 + 30, DoseStatus.TAKEN, now.minusHours(3))
            r.mark(bp, t, 8 * 60, DoseStatus.TAKEN, now.minusMinutes(110))
        }
        val s = Shooter(rule, "medremind_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("today").use {
                s.shot("${lang}_1_today")
                s.tap("tab_meds"); s.waitTag("medicines")
                s.shot("${lang}_2_medicines")
                s.tap("med_$bp"); s.waitTag("medicine")
                s.shot("${lang}_3_medicine")
                s.tap("nav_back"); s.waitTag("medicines")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
