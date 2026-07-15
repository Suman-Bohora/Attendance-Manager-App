package com.example.attendancemanagerapp.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.attendancemanagerapp.model.AttendanceModel
import com.example.attendancemanagerapp.repo.AttendanceRepo

class AttendanceViewModel(private val repo: AttendanceRepo) : ViewModel() {

    private val _allAttendance = MutableLiveData<List<AttendanceModel?>>()
    val allAttendance: LiveData<List<AttendanceModel?>> = _allAttendance

    private val _attendance = MutableLiveData<AttendanceModel?>()
    val attendance: LiveData<AttendanceModel?> = _attendance

    fun addAttendance(id: String, model: AttendanceModel, callback: (Boolean, String) -> Unit) {
        repo.addAttendance(id, model, callback)
    }

    fun updateAttendance(id: String, model: AttendanceModel, callback: (Boolean, String) -> Unit) {
        repo.updateAttendance(id, model, callback)
    }

    fun deleteAttendance(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteAttendance(id, callback)
    }

    fun getAttendanceById(id: String) {
        repo.getAttendanceById(id) { _, _, data ->
            _attendance.postValue(data)
        }
    }

    fun getAllAttendance() {
        repo.getAllAttendance { _, _, data ->
            _allAttendance.postValue(data)
        }
    }
}
