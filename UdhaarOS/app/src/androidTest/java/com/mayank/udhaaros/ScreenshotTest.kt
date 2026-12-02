package com.mayank.udhaaros

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.domain.TxnType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates store screenshots with fictional demo data.
 * Run only on request: -Pandroid.testInstrumentationRunnerArguments.screenshots=true
 * Output: /sdcard/udhaaros_screens/
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val inst = InstrumentationRegistry.getInstrumentation()

    private fun shot(name: String) {
        rule.waitForIdle(); Thread.sleep(900)
        // Shell screencap writes to shared storage, which survives the post-test uninstall.
        inst.uiAutomation.executeShellCommand("mkdir -p /sdcard/udhaaros_screens").close()
        inst.uiAutomation.executeShellCommand("screencap -p /sdcard/udhaaros_screens/$name.png").use { it.fileDescriptor.let { fd -> java.io.FileInputStream(fd).readBytes() } }
    }

    private fun seed() = runBlocking {
        val c = EmulatorSupport.container
        EmulatorSupport.resetAll()
        c.auth.signOut(); c.auth.signInAnonymously().await()
        val uid = c.auth.currentUser!!.uid
        c.profileRepository.saveProfile(ShopProfile(uid, "Ramesh Kumar", "Shree Ganesh Kirana Store", "+919800000000"))
        val repo = c.ledgerRepository
        val now = System.currentTimeMillis(); val day = 86_400_000L
        val people = listOf(
            Triple("Sunita Sharma", "9800000001", listOf(TxnType.CREDIT to 245000L, TxnType.PAYMENT to 100000L, TxnType.CREDIT to 68050L)),
            Triple("Rajesh Verma", "9800000002", listOf(TxnType.CREDIT to 512000L, TxnType.PAYMENT to 200000L)),
            Triple("Mohammed Irfan", "9800000003", listOf(TxnType.CREDIT to 89000L)),
            Triple("Priya Patel", "9800000004", listOf(TxnType.CREDIT to 150000L, TxnType.PAYMENT to 150000L)),
            Triple("Anil Yadav", "9800000005", listOf(TxnType.CREDIT to 320000L, TxnType.PAYMENT to 120000L, TxnType.CREDIT to 45000L)),
            Triple("Kavita Singh", "9800000006", listOf(TxnType.CREDIT to 76000L)),
            Triple("Deepak Gupta", "9800000007", listOf(TxnType.PAYMENT to 50000L)),
        )
        val notes = listOf("Rice, dal, sugar", "Cash", "Monthly ration", "Oil and atta", "UPI", "Milk, bread", "Soap, detergent")
        var k = 0
        val ids = mutableListOf<String>()
        for ((name, phone, entries) in people) {
            val id = repo.addCustomer(name, phone, ""); ids += id
            entries.forEachIndexed { i, (type, amt) ->
                val cust = repo.observeCustomer(id).first { it != null }!!
                repo.addEntry(cust, type, amt, notes[(k++) % notes.size], now - (entries.size - i) * day - k * 2_400_000L)
            }
        }
        ids
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        assumeTrue(BuildConfig.USE_FIREBASE_EMULATOR)
        seed()
        for (lang in listOf("en", "hi")) {
            setLocale(lang)
            ActivityScenario.launch(MainActivity::class.java).use { sc ->
                // Android 13+ applies app locales asynchronously: make sure the UI is in [lang].
                val home = if (lang == "hi") "होम" else "Home"
                if (!runCatching { rule.waitUntilAtLeastOneExists(hasText(home), 8_000); true }.getOrDefault(false)) {
                    sc.recreate(); rule.waitUntilAtLeastOneExists(hasText(home), 30_000)
                }
                rule.waitUntilAtLeastOneExists(hasTestTag("dashboard"), 30_000)
                shot("${lang}_1_dashboard")
                rule.onNodeWithTag("tab_customers").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("customers_list"), 20_000)
                rule.onNodeWithTag("sort_BALANCE").performClick()
                shot("${lang}_2_customers")
                rule.onNodeWithText("Sunita Sharma").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("detail_balance"), 20_000)
                shot("${lang}_3_customer_ledger")
                rule.onNodeWithTag("detail_credit").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("entry_amount"), 20_000)
                rule.onNodeWithTag("entry_amount").performTextInput("350")
                rule.onNodeWithTag("entry_note").performTextInput(if (lang == "hi") "चीनी, चायपत्ती" else "Sugar, tea")
                androidx.test.espresso.Espresso.closeSoftKeyboard()
                shot("${lang}_4_add_credit")
                rule.onNodeWithTag("nav_back").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("detail_remind"), 20_000)
                rule.onNodeWithTag("detail_remind").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("reminder_text"), 20_000)
                shot("${lang}_5_reminder")
                rule.onNodeWithTag("nav_back").performClick()
                rule.onNodeWithTag("nav_back").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("tab_reports"), 20_000)
                rule.onNodeWithTag("tab_reports").performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("report_outstanding"), 20_000)
                rule.onNodeWithTag("range_LAST_7").performClick()
                shot("${lang}_6_reports")
            }
        }
        setLocale("en")
    }

    /**
     * On Android 13+ the per-app locale lives in the system LocaleManager; setting it from inside the
     * test process can be overwritten by AppCompat's first-launch sync, so set it through the shell
     * (same as Settings → App languages). Older versions use AppCompat's own storage.
     */
    private fun setLocale(lang: String) {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            val pkg = inst.targetContext.packageName
            inst.uiAutomation.executeShellCommand("cmd locale set-app-locales $pkg --locales $lang")
                .use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
        } else {
            inst.runOnMainSync { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang)) }
        }
        Thread.sleep(1500)
    }
}
