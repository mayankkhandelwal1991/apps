package com.mayank.docsafe

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.docsafe.domain.Category
import com.mayank.docsafe.domain.Doc
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Store screenshots with fictional demo data, EN + HI (in-memory database, the real data is not touched).
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/docsafe_screens/
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        val t = TestSupport.today
        var passportId = 0L
        runBlocking {
            val r = TestSupport.freshApp(clock = TestSupport.fixedClock).repository
            fun d(title: String, c: Category, owner: String, number: String, expiryDays: Long?) =
                Doc(0, title, c, owner, number, expiryDays?.let { t.plusDays(it) }, c.remindDays, "", t.minusMonths(3))
            r.saveDoc(d("Aadhaar card", Category.ID, "Me", "XXXX XXXX 4821", null))
            r.saveDoc(d("PAN card", Category.ID, "Me", "ABCPK1234F", null))
            passportId = r.saveDoc(d("Passport", Category.PASSPORT, "Me", "Z1234567", 140))
            r.saveDoc(d("Driving licence", Category.LICENCE, "Papa", "RJ14 20110012345", 25))
            r.saveDoc(d("Car insurance", Category.INSURANCE, "Swift RJ14 CD 4521", "POL-88213", 9))
            r.saveDoc(d("PUC certificate", Category.VEHICLE, "Swift RJ14 CD 4521", "PUC-55102", -4))
            r.saveDoc(d("Health insurance", Category.INSURANCE, "Family", "HI-2210934", 210))
            r.saveDoc(d("Shop licence", Category.BUSINESS, "Sharma Stores", "GUMASTA-7781", 320))
            r.saveDoc(d("Fridge warranty", Category.WARRANTY, "Home", "SN 4410-22", 60))
            r.saveDoc(d("Class 10 marksheet", Category.EDUCATION, "Riya", "", null))
        }
        val s = Shooter(rule, "docsafe_screens")
        for (lang in listOf("en", "hi")) {
            TestSupport.setLocale(lang)
            s.launch("docs").use {
                s.shot("${lang}_1_documents")
                s.tap("doc_$passportId"); s.waitTag("doc")
                s.shot("${lang}_2_document")
                s.tap("nav_back"); s.waitTag("docs")
                s.tap("fab_add"); s.waitTag("doc_title")
                s.shot("${lang}_3_add_document")
                s.tap("nav_back"); s.waitTag("docs")
                s.tap("tab_settings"); s.waitTag("settings")
                s.shot("${lang}_4_lock_backup")
                s.tap("tab_home")
            }
        }
        TestSupport.setLocale("en")
    }
}
