package com.example.attendancemanagerapp.model

data class StudentModel(
    val id: String = "",
    val name: String = "",
    val rollNumber: String = "",
    val className: String = "",
    val contact: String = "",
    val banned: Boolean = false,
    val loginUid: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "name" to name,
            "rollNumber" to rollNumber,
            "className" to className,
            "contact" to contact,
            "banned" to banned,
            "loginUid" to loginUid
        )
    }
}