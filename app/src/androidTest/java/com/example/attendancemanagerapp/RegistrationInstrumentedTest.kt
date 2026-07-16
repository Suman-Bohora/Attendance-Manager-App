package com.example.attendancemanagerapp

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegistrationInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<RegistrationActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testNavigateBackToLogin() {
        // Click Back to Login button
        composeRule.onNodeWithTag("back_to_login")
            .performClick()

        // Verify that LoginActivity was started
        Intents.intended(hasComponent(LoginActivity::class.java.name))
    }

    @Test
    fun testNavigateToRegisterAdmin() {
        // Click Register Admin button
        composeRule.onNodeWithTag("register_admin_nav")
            .performClick()

        // Verify that RegisterAdminActivity was started
        Intents.intended(hasComponent(RegisterAdminActivity::class.java.name))
    }
}
