package com.example.attendancemanagerapp.repo

import com.example.attendancemanagerapp.model.StudentModel

interface StudentRepo {
    fun addStudent(id: String, model: StudentModel, callback: (Boolean, String) -> Unit)

    fun updateStudent(id: String, model: StudentModel, callback: (Boolean, String) -> Unit)

    fun deleteStudent(id: String, callback: (Boolean, String) -> Unit)

    fun getStudentById(id: String, callback: (Boolean, String, StudentModel?) -> Unit)

    fun getAllStudents(callback: (Boolean, String, List<StudentModel?>) -> Unit)

    fun setBanStatus(id: String, banned: Boolean, callback: (Boolean, String) -> Unit)

    fun linkLoginUid(id: String, uid: String, callback: (Boolean, String) -> Unit)
}