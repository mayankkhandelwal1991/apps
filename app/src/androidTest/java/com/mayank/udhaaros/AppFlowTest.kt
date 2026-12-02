package com.mayank.udhaaros

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.core.os.LocaleListCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.udhaaros.data.firebase.FirestoreLedgerRepository.Companion.toCustomer
import com.mayank.udhaaros.data.firebase.FirestoreLedgerRepository.Companion.toTxn
import com.mayank.udhaaros.domain.LedgerMath
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end journey through the real UI, real Firebase SDKs and real security
 * rules (Local Emulator Suite): login by OTP → onboarding → customer → credit →
 * payment → reversal → reminder → reports → Hindi → logout.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    companion object {
        const val PHONE = "9876543210"

        @JvmStatic @BeforeClass fun reset() {
            assumeTrue(BuildConfig.USE_FIREBASE_EMULATOR)
            EmulatorSupport.resetAll()
            EmulatorSupport.container.auth.signOut()
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
            }
        }
    }

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val ctx get() = rule.activity
    private fun s(id: Int, vararg a: Any) = ctx.getString(id, *a)
    private fun waitTag(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)
    private fun waitText(t: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasText(t, substring = true), ms)

    @Test fun fullShopkeeperJourney() {
        // Welcome (first run) -> Login
        if (rule.onAllNodesWithText(s(R.string.welcome_cta)).fetchSemanticsNodes().isNotEmpty()) {
            rule.onNodeWithTag("welcome_start").performClick()
        }
        waitTag("login_phone")
        rule.onNodeWithTag("login_send").performClick()
        waitText(s(R.string.val_phone)) // empty number rejected
        rule.onNodeWithTag("login_phone").performTextInput(PHONE)
        rule.onNodeWithTag("login_send").performClick()
        waitTag("login_code")
        val code = (1..20).firstNotNullOfOrNull { Thread.sleep(500); EmulatorSupport.latestOtp("+91$PHONE") }!!
        rule.onNodeWithTag("login_code").performTextInput("000000")
        rule.onNodeWithTag("login_verify").performClick()
        waitText(s(R.string.auth_err_invalid_code))
        rule.onNodeWithTag("login_code").performTextClearanceCompat()
        rule.onNodeWithTag("login_code").performTextInput(code)
        rule.onNodeWithTag("login_verify").performClick()

        // Onboarding
        waitTag("profile_owner")
        rule.onNodeWithTag("profile_save").performClick()
        waitText(s(R.string.val_required))
        rule.onNodeWithTag("profile_owner").performTextInput("Ramesh Kumar")
        rule.onNodeWithTag("profile_shop").performTextInput("Ramesh Kirana Store")
        rule.onNodeWithTag("profile_save").performScrollTo().performClick()

        // Dashboard
        waitTag("dashboard")
        rule.onNodeWithText("Ramesh Kirana Store").assertExists()
        rule.onNodeWithTag("dash_outstanding").assertTextEqualsCompat("₹0")

        // Add customer
        rule.onNodeWithTag("qa_add_customer").performClick()
        waitTag("customer_name")
        rule.onNodeWithTag("customer_name").performTextInput("Sita Devi")
        rule.onNodeWithTag("customer_phone").performTextInput("98765 00001")
        rule.onNodeWithTag("customer_save").performClick()

        // Customer detail -> credit ₹1,250.50
        waitTag("detail_credit")
        rule.onNodeWithTag("detail_credit").performClick()
        waitTag("entry_amount")
        rule.onNodeWithTag("entry_save").performClick()
        waitText(s(R.string.val_amount))
        rule.onNodeWithTag("entry_amount").performTextInput("1250.50")
        rule.onNodeWithTag("entry_note").performTextInput("Rice and oil")
        waitText(s(R.string.entry_balance_after, "₹1,250.50"))
        rule.onNodeWithTag("entry_save").performScrollTo().performClick()
        waitTag("detail_balance")
        rule.waitUntil(20_000) { runCatching { rule.onNodeWithTag("detail_balance").assertTextEqualsCompat("₹1,250.50"); true }.getOrDefault(false) }

        // Payment ₹500
        rule.onNodeWithTag("detail_payment").performClick()
        waitTag("entry_amount")
        rule.onNodeWithTag("entry_amount").performTextInput("500")
        rule.onNodeWithTag("entry_save").performScrollTo().performClick()
        waitTag("detail_balance")
        rule.waitUntil(20_000) { runCatching { rule.onNodeWithTag("detail_balance").assertTextEqualsCompat("₹750.50"); true }.getOrDefault(false) }

        // Reverse the payment (tap the payment row)
        rule.onAllNodesWithText(s(R.string.txn_payment))[0].performClick()
        waitTag("reverse_confirm")
        rule.onNodeWithTag("reverse_confirm").performClick()
        rule.waitUntil(20_000) { runCatching { rule.onNodeWithTag("detail_balance").assertTextEqualsCompat("₹1,250.50"); true }.getOrDefault(false) }
        waitText(s(R.string.txn_reversal_of_payment))

        // Reminder (review only; nothing sent automatically)
        rule.onNodeWithTag("detail_remind").performClick()
        waitTag("reminder_text")
        waitText("₹1,250.50")
        rule.onNodeWithText(s(R.string.reminder_hindi)).performClick()
        waitText("नमस्ते Sita Devi जी")
        rule.onNodeWithTag("nav_back").performClick()

        // Server-side audit: stored totals equal the replayed history
        runBlocking {
            val c = EmulatorSupport.container
            val uid = c.auth.currentUser!!.uid
            val cust = c.firestore.collection("users").document(uid).collection("customers").get().await().documents.single().toCustomer()!!
            val hist = c.firestore.collection("users").document(uid).collection("transactions").get().await().documents.mapNotNull { it.toTxn() }
            assertEquals(125050L, cust.balancePaise)
            assertEquals(3, hist.size)
            assertTrue(LedgerMath.isConsistent(cust, hist))
        }

        // Reports
        rule.onNodeWithTag("nav_back").performClick()
        waitTag("tab_reports")
        rule.onNodeWithTag("tab_reports").performClick()
        waitTag("report_outstanding")
        waitText("₹1,250.50")

        // Customers tab search
        rule.onNodeWithTag("tab_customers").performClick()
        waitTag("customers_search")
        rule.onNodeWithTag("customers_search").performTextInput("sita")
        waitText("Sita Devi")

        // Settings: Hindi, then back to English, then logout
        rule.onNodeWithTag("tab_settings").performClick()
        waitTag("settings_logout")
        rule.onNodeWithText("हिंदी").performClick()
        rule.waitUntilAtLeastOneExists(hasText("सेटिंग्स"), 20_000)
        rule.onNodeWithText("English").performClick()
        rule.waitUntilAtLeastOneExists(hasText("Settings"), 20_000)
        rule.onNodeWithTag("settings_logout").performScrollTo().performClick()
        rule.onNodeWithTag("logout_confirm").performClick()
        waitTag("login_phone")
    }
}
