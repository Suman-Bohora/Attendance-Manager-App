package com.example.attendancemanagerapp.repo

import com.example.attendancemanagerapp.model.AttendanceModel

interface AttendanceRepo {
    fun addAttendance(id: String, model: AttendanceModel, callback: (Boolean, String) -> Unit)
    fun updateAttendance(id: String, model: AttendanceModel, callback: (Boolean, String) -> Unit)
    fun deleteAttendance(id: String, callback: (Boolean, String) -> Unit)
    fun getAttendanceById(id: String, callback: (Boolean, String, AttendanceModel?) -> Unit)
    fun getAllAttendance(callback: (Boolean, String, List<AttendanceModel?>) -> Unit)
}