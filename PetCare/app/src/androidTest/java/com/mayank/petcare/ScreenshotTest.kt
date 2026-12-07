package com.mayank.petcare

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.petcare.domain.Kind
import com.mayank.petcare.domain.Pet
import com.mayank.petcare.domain.Record
import com.mayank.petcare.domain.Sex
import com.mayank.petcare.domain.Species
import com.mayank.petcare.domain.Weight
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/petcare_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var bruno = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            bruno = r.savePet(Pet(0, "Bruno", Species.DOG, "Labrador", Sex.MALE, t.minusYears(3).minusMonths(2), "Dr. Mehta Pet Clinic", "9829011122"))
            val mili = r.savePet(Pet(0, "Mili", Species.CAT, "Persian", Sex.FEMALE, t.minusYears(1).minusMonths(5)))
            val mithu = r.savePet(Pet(0, "Mithu", Species.BIRD, "Parrot"))
            r.saveRecord(Record(0, bruno, Kind.VACCINE, "Rabies", t.minusMonths(12).plusDays(6), 450_00, t.plusDays(6)))
            r.saveRecord(Record(0, bruno, Kind.VACCINE, "DHPPi + Lepto (9-in-1)", t.minusMonths(11), 850_00, t.plusMonths(1)))
            r.saveRecord(Record(0, bruno, Kind.DEWORM, "Drontal Plus", t.minusMonths(3).minusDays(4), 220_00, t.minusDays(4)))
            r.saveRecord(Record(0, bruno, Kind.TICK, "NexGard", t.minusDays(20), 1150_00, t.plusDays(10)))
            r.saveRecord(Record(0, bruno, Kind.VET, "Ear infection check-up", t.minusDays(45), 600_00, note = "Ear drops for 7 days"))
            r.saveRecord(Record(0, bruno, Kind.GROOMING, "Bath + nail trim", t.minusDays(12), 800_00, t.plusDays(18)))
            r.saveRecord(Record(0, mili, Kind.VACCINE, "Tricat", t.minusMonths(11).minusDays(20), 700_00, t.plusDays(10)))
            r.saveRecord(Record(0, mili, Kind.DEWORM, "Deworming tablet", t.minusMonths(2), 150_00, t.plusMonths(1)))
            r.saveRecord(Record(0, mithu, Kind.FOOD, "Seed mix 1 kg", t.minusDays(8), 280_00))
            for ((i, g) in listOf(27800, 28400, 28900, 29300, 29100, 29600).withIndex())
                r.saveWeight(Weight(0, bruno, t.minusMonths(5L - i), g))
            r.saveWeight(Weight(0, mili, t.minusMonths(1), 3900))
        }
        val s = Shooter(rule, "petcare_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("pets").use {
                s.shot("${lang}_1_pets")
                s.tap("pet_$bruno"); s.waitTag("add_record")
                s.shot("${lang}_2_pet")
                s.tap("nav_back"); s.waitTag("pets")
                s.tap("tab_upcoming"); s.waitTag("upcoming")
                s.shot("${lang}_3_upcoming")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
