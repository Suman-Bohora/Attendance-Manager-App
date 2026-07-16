package com.example.attendancemanagerapp.ViewModel

import com.example.attendancemanagerapp.model.StudentModel
import com.example.attendancemanagerapp.repo.StudentRepo
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.any

class StudentViewModelTest {

    private lateinit var repo: StudentRepo
    private lateinit var viewModel: StudentViewModel

    @Before
    fun setUp() {
        // Initialize the mock repository
        repo = mock()
        // Initialize the ViewModel with the mocked repository
        viewModel = StudentViewModel(repo)
    }

    @Test
    fun `addStudent should call repository addStudent`() {
        val studentId = "S123"
        val studentModel = StudentModel(name = "John Doe", rollNumber = "RN123")
        val callback: (Boolean, String) -> Unit = { _, _ -> }

        // Act
        viewModel.addStudent(studentId, studentModel, callback)

        // Assert
        verify(repo).addStudent(studentId, studentModel, callback)
    }

    @Test
    fun `getAllStudents should call repository getAllStudents`() {
        // Act
        viewModel.getAllStudents()

        // Assert
        verify(repo).getAllStudents(any())
    }

    @Test
    fun `deleteStudent should call repository deleteStudent`() {
        val studentId = "S123"
        val callback: (Boolean, String) -> Unit = { _, _ -> }

        // Act
        viewModel.deleteStudent(studentId, callback)

        // Assert
        verify(repo).deleteStudent(studentId, callback)
    }
}
