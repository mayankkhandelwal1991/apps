package com.mayank.billbuddy

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** End-to-end: onboarding, add a bill, pay it, add an EMI, skip, delete, calendar, history, settings. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Before fun english() = TestSupport.setLocale("en")

    private fun waitTag(tag: String) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), 10_000)
    private fun waitText(text: String, substring: Boolean = true) = rule.waitUntilAtLeastOneExists(hasText(text, substring = substring), 10_000)
    private fun waitGone(text: String) = rule.waitUntil(10_000) { rule.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isEmpty() }

    private fun saveBill() {
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        rule.onNodeWithTag("edit_save").performScrollTo().performClick()
    }

    @Test fun fullFlow() {
        val c = TestSupport.freshApp(onboarded = false)
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("welcome_start"); rule.onNodeWithTag("welcome_start").performClick()
            waitTag("home"); waitText("Add your first bill")

            // Quick-add electricity: name left empty → "Electricity", due today
            rule.onNodeWithTag("quick_electricity").performClick()
            waitTag("edit_amount")
            rule.onNodeWithTag("edit_amount").performTextInput("1240")
            saveBill()
            waitTag("home"); waitText("Electricity"); waitText("Due today")
            waitText("₹1,240")

            // Pay it from the list → moves to next month, shows in "paid this month"
            val id = runBlocking { c.repository.bills().single().id }
            rule.onNodeWithTag("pay_$id").performClick()
            waitTag("pay_confirm"); rule.onNodeWithTag("pay_confirm").performClick()
            waitText("Paid this month: ₹1,240")
            waitText("Coming up")

            // EMI with 2 installments, validation on the way
            rule.onNodeWithTag("fab_add").performClick()
            waitTag("kind_loan_emi"); rule.onNodeWithTag("kind_loan_emi").performClick()
            rule.onNodeWithTag("edit_name").performTextInput("Car loan")
            rule.onNodeWithTag("edit_amount").performTextInput("12500")
            rule.onNodeWithTag("edit_installments").performScrollTo().performTextInput("0")
            saveBill()
            waitText("Enter a number from 1 to 600")
            rule.onNodeWithTag("edit_installments").performScrollTo().performTextInput("2") // "02"
            saveBill()
            waitTag("home"); waitText("Car loan")

            // Detail: skip one due date, then delete through the editor
            rule.onNodeWithText("Car loan").performClick()
            waitTag("detail_skip"); rule.onNodeWithTag("detail_skip").performClick()
            waitTag("confirm_skip"); rule.onNodeWithTag("confirm_skip").performClick()
            rule.waitUntil(10_000) { runBlocking { c.repository.bills().first { it.name == "Car loan" }.installmentsLeft } == 1 }
            rule.onNodeWithTag("detail_edit").performClick()
            waitTag("edit_delete"); rule.onNodeWithTag("edit_delete").performClick()
            waitTag("confirm_delete"); rule.onNodeWithTag("confirm_delete").performClick()
            waitTag("home"); waitGone("Car loan")
            assertEquals(1, runBlocking { c.repository.bills().size })

            // Calendar: next month has the electricity bill
            rule.onNodeWithTag("tab_calendar").performClick()
            waitTag("calendar"); rule.onNodeWithTag("month_next").performClick()
            waitText("Electricity")

            // Paid tab
            rule.onNodeWithTag("tab_history").performClick()
            waitTag("history_total"); waitText("₹1,240")

            // Settings: reminder time and switch
            rule.onNodeWithTag("tab_settings").performClick()
            waitTag("hour_21"); rule.onNodeWithTag("hour_21").performClick()
            rule.waitUntil(10_000) { runBlocking { c.preferences.prefs.first().reminderHour } == 21 }
            rule.onNodeWithTag("reminders_switch").performClick()
            rule.waitUntil(10_000) { !runBlocking { c.preferences.prefs.first().remindersOn } }
            assertFalse(runBlocking { c.preferences.prefs.first().remindersOn })
            rule.onNodeWithTag("reminders_switch").performClick()
        }
    }

    /** Switching language inside the app (Settings chip) relabels everything in Hindi. */
    @Test fun hindiLabels() {
        TestSupport.freshApp(onboarded = true)
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                waitTag("quick_mobile")
                rule.onNodeWithTag("tab_settings").performClick()
                waitText("हिंदी"); rule.onNodeWithText("हिंदी").performClick()
                waitText("रिमाइंडर", substring = false)
                rule.onNodeWithTag("tab_home").performClick()
                waitText("मोबाइल रिचार्ज")
                rule.onNodeWithTag("quick_mobile").performClick()
                waitTag("edit_name"); waitText("नया बिल")
            }
        } finally {
            TestSupport.setLocale("en")
        }
    }
}
