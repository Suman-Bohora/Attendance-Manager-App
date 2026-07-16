package com.example.attendancemanagerapp.ViewModel

import com.example.attendancemanagerapp.model.AttendanceModel
import com.example.attendancemanagerapp.repo.AttendanceRepo
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.any

class AttendanceViewModelTest {

    private lateinit var repo: AttendanceRepo
    private lateinit var viewModel: AttendanceViewModel

    @Before
    fun setUp() {
        // Initialize the mock repository
        repo = mock()
        // Initialize the ViewModel with the mocked repository
        viewModel = AttendanceViewModel(repo)
    }

    @Test
    fun `addAttendance should call repository addAttendance`() {
        val id = "A1"
        val attendanceModel = AttendanceModel(studentId = "S123", date = "2023-10-27", status = "Present")
        val callback: (Boolean, String) -> Unit = { _, _ -> }

        // Act
        viewModel.addAttendance(id, attendanceModel, callback)

        // Assert
        verify(repo).addAttendance(id, attendanceModel, callback)
    }

    @Test
    fun `getAllAttendance should call repository getAllAttendance`() {
        // Act
        viewModel.getAllAttendance()

        // Assert
        verify(repo).getAllAttendance(any())
    }

    @Test
    fun `deleteAttendance should call repository deleteAttendance`() {
        val id = "A1"
        val callback: (Boolean, String) -> Unit = { _, _ -> }

        // Act
        viewModel.deleteAttendance(id, callback)

        // Assert
        verify(repo).deleteAttendance(id, callback)
    }
}
