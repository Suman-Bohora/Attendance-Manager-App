package com.example.attendancemanagerapp.repo

import com.example.attendancemanagerapp.model.AttendanceModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class AttendanceRepoImpl : AttendanceRepo {
    val database = FirebaseDatabase.getInstance()
    val ref = database.getReference("attendance")

    override fun addAttendance(
        id: String,
        model: AttendanceModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Attendance marked")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun updateAttendance(
        id: String,
        model: AttendanceModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Attendance updated")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun deleteAttendance(id: String, callback: (Boolean, String) -> Unit) {
        ref.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Attendance deleted")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun getAttendanceById(
        id: String,
        callback: (Boolean, String, AttendanceModel?) -> Unit
    ) {
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val data = snapshot.getValue(AttendanceModel::class.java)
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

    override fun getAllAttendance(callback: (Boolean, String, List<AttendanceModel?>) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allAttendance = mutableListOf<AttendanceModel>()
                    for (item in snapshot.children) {
                        val data = item.getValue(AttendanceModel::class.java)
                        if (data != null) {
                            allAttendance.add(data)
                        }
                    }
                    callback(true, "Fetched", allAttendance)
                } else {
                    callback(true, "No data", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }
}