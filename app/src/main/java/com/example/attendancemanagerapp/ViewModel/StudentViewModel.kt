package com.example.attendancemanagerapp.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.attendancemanagerapp.model.StudentModel
import com.example.attendancemanagerapp.repo.StudentRepo

class StudentViewModel(private val repo: StudentRepo) : ViewModel() {

    private val _allStudents = MutableLiveData<List<StudentModel?>>()
    val allStudents: LiveData<List<StudentModel?>> = _allStudents

    private val _student = MutableLiveData<StudentModel?>()
    val student: LiveData<StudentModel?> = _student

    fun addStudent(id: String, model: StudentModel, callback: (Boolean, String) -> Unit) {
        repo.addStudent(id, model, callback)
    }

    fun updateStudent(id: String, model: StudentModel, callback: (Boolean, String) -> Unit) {
        repo.updateStudent(id, model, callback)
    }

    fun deleteStudent(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteStudent(id, callback)
    }

    fun getStudentById(id: String) {
        repo.getStudentById(id) { _, _, data ->
            _student.postValue(data)
        }
    }

    fun getAllStudents() {
        repo.getAllStudents { _, _, data ->
            _allStudents.postValue(data)
        }
    }

    fun setBanStatus(id: String, banned: Boolean, callback: (Boolean, String) -> Unit) {
        repo.setBanStatus(id, banned, callback)
    }

    fun linkLoginUid(id: String, uid: String, callback: (Boolean, String) -> Unit) {
        repo.linkLoginUid(id, uid, callback)
    }
}