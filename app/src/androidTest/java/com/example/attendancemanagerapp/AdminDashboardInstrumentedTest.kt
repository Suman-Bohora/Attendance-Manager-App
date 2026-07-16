package com.example.attendancemanagerapp

import androidx.compose.ui.test.assertIsDisplayed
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
class AdminDashboardInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<AdminDashboardActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testNavigationToProfile() {
        composeRule.onNodeWithTag("nav_profile").performClick()
        Intents.intended(hasComponent(ProfileActivity::class.java.name))
    }

    @Test
    fun testNavigationToAddTeacher() {
        composeRule.onNodeWithTag("add_teacher_btn").performClick()
        Intents.intended(hasComponent(AddTeacherActivity::class.java.name))
    }

    @Test
    fun testNavigationToManageStudents() {
        composeRule.onNodeWithTag("manage_students_btn").performClick()
        Intents.intended(hasComponent(StudentListActivity::class.java.name))
    }

    @Test
    fun testTeacherListVisibility() {
        // Since we can't easily mock the Firebase data in this test,
        // we check if either the list or the empty message is displayed.
        try {
            composeRule.onNodeWithTag("teacher_list").assertIsDisplayed()
        } catch (e: AssertionError) {
            composeRule.onNodeWithTag("empty_teachers_msg").assertIsDisplayed()
        }
    }
}
