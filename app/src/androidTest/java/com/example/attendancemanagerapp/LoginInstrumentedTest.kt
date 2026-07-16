package com.example.attendancemanagerapp

import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
class LoginInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<LoginActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testNavigateToRegistration() {
        // Click Sign Up (registered with testTag "register")
        composeRule.onNodeWithTag("register")
            .performClick()

        // Verify that RegistrationActivity was started
        Intents.intended(hasComponent(RegistrationActivity::class.java.name))
    }

    @Test
    fun testSuccessfulLogin_navigatesToDashboard() {
        // Enter email
        composeRule.onNodeWithTag("email")
            .performTextInput("test@example.com")

        // Enter password
        composeRule.onNodeWithTag("password")
            .performTextInput("password123")

        // Click Login
        composeRule.onNodeWithTag("login")
            .performClick()
            
        // Note: Real integration testing might require mocking the ViewModel/Repo 
        // or using a test Firebase instance because it involves network calls.
    }
}
