package com.mayank.padhaiplan

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.padhaiplan.domain.Session
import com.mayank.padhaiplan.domain.Subject
import com.mayank.padhaiplan.domain.Topic
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/padhaiplan_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var maths = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            maths = r.saveSubject(Subject(0, "Maths", 0, 0, t.plusDays(41), 420))
            val phy = r.saveSubject(Subject(0, "Physics", 1, 1, t.plusDays(45), 300))
            val chem = r.saveSubject(Subject(0, "Chemistry", 2, 2, t.plusDays(48), 300))
            val eng = r.saveSubject(Subject(0, "English", 3, 3, t.plusDays(52), 120))
            val topics = mapOf(
                maths to listOf("Quadratic equations", "Trigonometry", "Coordinate geometry", "Probability", "Statistics", "Circles"),
                phy to listOf("Light: reflection", "Electricity", "Magnetic effects", "Human eye"),
                chem to listOf("Chemical reactions", "Acids, bases, salts", "Metals and non-metals", "Carbon compounds"),
                eng to listOf("Letter writing", "Grammar: tenses", "First Flight ch. 1-4"),
            )
            topics.forEach { (sid, list) ->
                list.forEachIndexed { i, title ->
                    val done = i < list.size / 2
                    r.saveTopic(Topic(0, sid, title, t.plusDays(3L + i * 4), if (done) t.minusDays(10L - i) else null, if (done) 1 else 0))
                }
            }
            val subjects = listOf(maths, phy, chem, eng)
            for (d in 0..20) {
                if (d % 7 == 6) continue
                r.saveSession(Session(0, subjects[d % 4], t.minusDays(d.toLong()), 45 + (d * 17) % 60))
                if (d % 2 == 0) r.saveSession(Session(0, maths, t.minusDays(d.toLong()), 30 + (d * 11) % 40))
            }
        }
        val s = Shooter(rule, "padhaiplan_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("today").use {
                s.shot("${lang}_1_today")
                s.tap("tab_subjects"); s.waitTag("subjects")
                s.shot("${lang}_2_subjects")
                s.tap("subject_$maths"); s.waitTag("subject")
                s.shot("${lang}_3_subject")
                s.tap("nav_back"); s.waitTag("subjects")
                s.tap("tab_progress"); s.waitTag("progress")
                s.shot("${lang}_4_progress")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_5_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
