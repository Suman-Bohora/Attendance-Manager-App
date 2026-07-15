package com.example.attendancemanagerapp.repo

import com.example.attendancemanagerapp.model.StudentModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class StudentRepoImpl : StudentRepo {
    val database = FirebaseDatabase.getInstance()
    val ref = database.getReference("students")

    override fun addStudent(
        id: String,
        model: StudentModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Student added")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun updateStudent(
        id: String,
        model: StudentModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Student updated")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun deleteStudent(id: String, callback: (Boolean, String) -> Unit) {
        ref.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Student deleted")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun getStudentById(
        id: String,
        callback: (Boolean, String, StudentModel?) -> Unit
    ) {
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val data = snapshot.getValue(StudentModel::class.java)
                    callback(true, "Fetched", data)
                } else {
                    callback(false, "Not found", null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun getAllStudents(callback: (Boolean, String, List<StudentModel?>) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allStudents = mutableListOf<StudentModel>()
                    for (item in snapshot.children) {
                        val data = item.getValue(StudentModel::class.java)
                        if (data != null) {
                            allStudents.add(data)
                        }
                    }
                    callback(true, "Fetched", allStudents)
                } else {
                    callback(true, "No data", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }

    override fun setBanStatus(id: String, banned: Boolean, callback: (Boolean, String) -> Unit) {
        ref.child(id).child("banned").setValue(banned).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, if (banned) "Student banned" else "Student unbanned")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun linkLoginUid(id: String, uid: String, callback: (Boolean, String) -> Unit) {
        ref.child(id).child("loginUid").setValue(uid).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Linked")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }
}