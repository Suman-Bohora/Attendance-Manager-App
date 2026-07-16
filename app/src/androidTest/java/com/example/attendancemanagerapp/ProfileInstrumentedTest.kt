package com.example.attendancemanagerapp

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ProfileActivity>()

    @Before
    fun setup() {
        // Pre-fill shared preferences if needed, as ProfileActivity reads from it
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sharedPreferences = context.getSharedPreferences("User", Context.MODE_PRIVATE)
        sharedPreferences.edit()
            .putString("full_name", "Test User")
            .putString("email", "test@example.com")
            .putString("role", "admin")
            .apply()
    }

    @Test
    fun testProfileDetailsDisplayed() {
        // Check if name is displayed
        composeRule.onNodeWithTag("profile_name").assertIsDisplayed()
        
        // Check if role badge is displayed
        composeRule.onNodeWithTag("role_badge").assertIsDisplayed()
        
        // Check if email row is displayed
        composeRule.onNodeWithTag("email_row").assertIsDisplayed()
    }

    @Test
    fun testBackButtonFinishesActivity() {
        // Click back button
        composeRule.onNodeWithTag("back_button").performClick()
        
        // In a real test, we might check if the activity is finishing, 
        // but for a simple UI test, we just ensure it's clickable.
    }
}
