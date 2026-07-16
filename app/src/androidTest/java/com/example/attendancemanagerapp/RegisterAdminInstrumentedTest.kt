package com.example.attendancemanagerapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterAdminInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<RegisterAdminActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testAdminRegistrationForm() {
        // Wait until loading finishes and either the registration form or the "already exists" card is shown.
        // This handles the asynchronous Firebase call in UserViewModel.checkAdminExists.
        composeRule.waitUntil(timeoutMillis = 10000) {
            composeRule.onAllNodesWithTag("register_admin_card").fetchSemanticsNodes().isNotEmpty() ||
            composeRule.onAllNodesWithTag("admin_exists_card").fetchSemanticsNodes().isNotEmpty()
        }

        if (composeRule.onAllNodesWithTag("register_admin_card").fetchSemanticsNodes().isNotEmpty()) {
            // Case 1: Admin does not exist, fill the registration form
            composeRule.onNodeWithTag("admin_name").performTextInput("Admin User")
            composeRule.onNodeWithTag("admin_email").performTextInput("admin@example.com")
            composeRule.onNodeWithTag("admin_password").performTextInput("admin123")
            
            // Click register
            composeRule.onNodeWithTag("register_admin_btn").performClick()
        } else {
            // Case 2: Admin already exists, verify the "exists" card is shown
            composeRule.onNodeWithTag("admin_exists_card").assertIsDisplayed()
            composeRule.onNodeWithTag("go_to_login_btn").performClick()
            
            // Verify navigation to LoginActivity
            Intents.intended(hasComponent(LoginActivity::class.java.name))
        }
    }
}
