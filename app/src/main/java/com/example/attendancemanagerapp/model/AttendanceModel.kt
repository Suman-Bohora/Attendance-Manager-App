package com.example.attendancemanagerapp.model

data class AttendanceModel(
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val subject: String = "",
    val date: String = "",
    val status: String = "",
    val markedBy: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "studentId" to studentId,
            "studentName" to studentName,
            "subject" to subject,
            "date" to date,
            "status" to status,
            "markedBy" to markedBy
        )
    }
}