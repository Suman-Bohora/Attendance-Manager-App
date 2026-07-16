package com.example.attendancemanagerapp.ViewModel

import com.example.attendancemanagerapp.repo.UserRepo
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.any

class UserViewModelTest {

    private lateinit var repo: UserRepo
    private lateinit var viewModel: UserViewModel

    @Before
    fun setUp() {
        // Initialize the mock repository
        repo = mock()
        // Initialize the ViewModel with the mocked repository
        viewModel = UserViewModel(repo)
    }

    @Test
    fun `login should call repository login with provided credentials`() {
        val email = "test@example.com"
        val password = "password123"
        val callback: (Boolean, String) -> Unit = { _, _ -> }

        // Act
        viewModel.login(email, password, callback)

        // Assert
        verify(repo).login(email, password, callback)
    }

    @Test
    fun `logout should call repository logout`() {
        val callback: (Boolean, String) -> Unit = { _, _ -> }

        // Act
        viewModel.logout(callback)

        // Assert
        verify(repo).logout(callback)
    }
}
