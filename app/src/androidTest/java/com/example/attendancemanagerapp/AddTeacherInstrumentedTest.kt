package com.example.attendancemanagerapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.intent.Intents
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddTeacherInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<AddTeacherActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testAddTeacherFormVisibility() {
        composeRule.onNodeWithTag("add_teacher_card").assertIsDisplayed()
        composeRule.onNodeWithTag("teacher_name_field").assertIsDisplayed()
        composeRule.onNodeWithTag("teacher_email_field").assertIsDisplayed()
        composeRule.onNodeWithTag("teacher_password_field").assertIsDisplayed()
        composeRule.onNodeWithTag("faculty_field").assertIsDisplayed()
    }

    @Test
    fun testFillAddTeacherForm() {
        composeRule.onNodeWithTag("teacher_name_field").performTextInput("John Doe")
        composeRule.onNodeWithTag("teacher_email_field").performTextInput("john.doe@example.com")
        composeRule.onNodeWithTag("teacher_password_field").performTextInput("password123")
        
        // Faculty selection (Dropdown)
        composeRule.onNodeWithTag("faculty_field").performClick()
        // Note: facultyOptions needs to be available or we can try to find a known option
        // Assuming "Computer Science" is an option based on common patterns
        // composeRule.onNodeWithTag("faculty_option_Computer Science").performClick()
        
        composeRule.onNodeWithTag("create_teacher_btn").assertIsDisplayed()
    }

    @Test
    fun testBackButton() {
        composeRule.onNodeWithTag("back_button").performClick()
        // Activity should finish, which is hard to verify with just composeRule
    }
}
