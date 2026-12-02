package com.mayank.paisatrack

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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** End-to-end on a real device: onboarding, add expense + income, budget, search, delete, members. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Before fun english() = TestSupport.setLocale("en")

    private fun waitTag(tag: String) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), 10_000)
    private fun waitText(text: String, substring: Boolean = true) = rule.waitUntilAtLeastOneExists(hasText(text, substring = substring), 10_000)

    private fun save() {
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        rule.onNodeWithTag("entry_save").performScrollTo().performClick()
    }

    @Test fun fullFlow() {
        val c = TestSupport.freshApp(onboarded = false)
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("welcome_start"); rule.onNodeWithTag("welcome_start").performClick()
            waitTag("home"); waitText("Add your first expense")

            // Expense
            rule.onNodeWithTag("fab_add").performClick()
            waitTag("entry_amount")
            rule.onNodeWithTag("entry_amount").performTextInput("250")
            rule.onNodeWithTag("cat_food").performClick()
            rule.onNodeWithTag("entry_note").performTextInput("Lunch")
            save()
            waitTag("home"); waitText("Lunch")
            rule.onNodeWithTag("home_spent").assertExists()
            waitText("₹250")

            // Income: validation first (no category), then save
            rule.onNodeWithTag("add_income").performClick()
            waitTag("entry_amount")
            rule.onNodeWithTag("entry_amount").performTextInput("50000")
            save()
            waitText("Choose a category")
            rule.onNodeWithTag("cat_salary").performClick()
            save()
            waitTag("home"); waitText("₹49,750")

            // Budget
            rule.onNodeWithTag("tab_budget").performClick()
            waitTag("budget_total"); rule.onNodeWithTag("budget_total").performClick()
            waitTag("budget_input"); rule.onNodeWithTag("budget_input").performTextInput("10000")
            rule.onNodeWithTag("budget_save").performClick()
            waitText("₹250 of ₹10,000")

            // History search + delete
            rule.onNodeWithTag("tab_history").performClick()
            waitTag("history_search"); rule.onNodeWithTag("history_search").performTextInput("lunch")
            waitText("Lunch"); rule.onNodeWithText("Lunch").performClick()
            waitTag("entry_delete"); rule.onNodeWithTag("entry_delete").performClick()
            waitTag("confirm_delete"); rule.onNodeWithTag("confirm_delete").performClick()
            waitText("No entry matches your search.")
            assertEquals(1, runBlocking { c.repository.observeCount().first() })

            // Family member
            rule.onNodeWithTag("tab_settings").performClick()
            waitTag("member_add"); rule.onNodeWithTag("member_add").performClick()
            waitTag("member_name"); rule.onNodeWithTag("member_name").performTextInput("Priya")
            rule.onNodeWithTag("member_save").performClick()
            waitText("Priya", substring = false)
            assertEquals(listOf("Priya"), runBlocking { c.preferences.prefs.first().members })
        }
    }
}
