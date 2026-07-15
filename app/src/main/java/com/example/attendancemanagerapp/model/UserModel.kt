package com.example.attendancemanagerapp.model

data class UserModel (
    val id : String = "",
    val name : String = "",
    val email : String = "",
    val address : String = "",
    val contact : String = "",
    val role : String = "student",
    val approved : Boolean = true,
    val teacherId : String = "",
    val facultyName : String = "",
    val studentRecordId : String = "",
    val banned : Boolean = false
){
    fun toMap() : Map<String, Any?>{
        return mapOf(
            "name" to name,
            "email" to email,
            "address" to address,
            "contact" to contact,
            "role" to role,
            "approved" to approved,
            "teacherId" to teacherId,
            "facultyName" to facultyName,
            "studentRecordId" to studentRecordId,
            "banned" to banned
        )
    }
}