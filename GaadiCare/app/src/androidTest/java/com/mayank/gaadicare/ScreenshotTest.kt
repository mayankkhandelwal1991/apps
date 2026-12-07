package com.mayank.gaadicare

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gaadicare.domain.LogEntry
import com.mayank.gaadicare.domain.LogKind
import com.mayank.gaadicare.domain.Renewal
import com.mayank.gaadicare.domain.RenewalKind
import com.mayank.gaadicare.domain.Vehicle
import com.mayank.gaadicare.domain.VehicleType
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/gaadicare_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var car = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            car = r.saveVehicle(Vehicle(0, "Swift", VehicleType.CAR, "RJ14 CD 4521", 48210))
            val bike = r.saveVehicle(Vehicle(0, "Activa", VehicleType.SCOOTER, "RJ14 BX 1187", 21540))
            r.saveRenewal(Renewal(0, car, RenewalKind.INSURANCE, t.plusDays(9)))
            r.saveRenewal(Renewal(0, car, RenewalKind.PUC, t.minusDays(4)))
            r.saveRenewal(Renewal(0, car, RenewalKind.SERVICE, t.plusDays(52), 50000))
            r.saveRenewal(Renewal(0, bike, RenewalKind.INSURANCE, t.plusDays(140)))
            r.saveRenewal(Renewal(0, bike, RenewalKind.PUC, t.plusDays(21)))
            var km = 45200L
            for (i in 0 until 8) {
                km += 380
                r.saveLog(LogEntry(0, car, LogKind.FUEL, t.minusDays(80L - i * 10), (2400 + i * 60) * 100L, km, 23.5 + i % 3))
            }
            r.saveLog(LogEntry(0, car, LogKind.SERVICE, t.minusDays(62), 5850_00, 46100, null, "Oil + filter"))
            r.saveLog(LogEntry(0, car, LogKind.WASH, t.minusDays(1), 350_00))
            r.saveLog(LogEntry(0, car, LogKind.PARKING, t, 60_00))
            r.saveLog(LogEntry(0, car, LogKind.FUEL, t.minusDays(2), 2800_00, 48620, 26.0))
            r.saveLog(LogEntry(0, bike, LogKind.FUEL, t.minusDays(2), 500_00, 21540, 4.6))
            r.saveLog(LogEntry(0, bike, LogKind.REPAIR, t.minusDays(30), 1250_00, null, null, "Brake shoe"))
        }
        val s = Shooter(rule, "gaadicare_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("garage").use {
                s.shot("${lang}_1_garage")
                s.tap("vehicle_$car"); s.waitTag("vehicle")
                s.shot("${lang}_2_vehicle")
                s.tap("nav_back"); s.waitTag("garage")
                s.tap("tab_expenses"); s.waitTag("expenses")
                s.shot("${lang}_3_expenses")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_reminders_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
