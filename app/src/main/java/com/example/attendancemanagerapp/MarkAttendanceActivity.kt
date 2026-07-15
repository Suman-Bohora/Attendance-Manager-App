package com.example.attendancemanagerapp

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendancemanagerapp.ViewModel.AttendanceViewModel
import com.example.attendancemanagerapp.ViewModel.StudentViewModel
import com.example.attendancemanagerapp.model.AttendanceModel
import com.example.attendancemanagerapp.repo.AttendanceRepoImpl
import com.example.attendancemanagerapp.repo.StudentRepoImpl
import com.example.attendancemanagerapp.ui.theme.AttendanceManagerAppTheme
import com.example.attendancemanagerapp.util.generateQrBitmap
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class MarkAttendanceActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AttendanceManagerAppTheme {
                MarkAttendanceScreen()
            }
        }
    }
}

@Composable
fun MarkAttendanceScreen() {
    val context = LocalContext.current
    val studentViewModel = remember { StudentViewModel(StudentRepoImpl()) }
    val attendanceViewModel = remember { AttendanceViewModel(AttendanceRepoImpl()) }

    val sharedPreferences = context.getSharedPreferences("User", Context.MODE_PRIVATE)
    val myFaculty = sharedPreferences.getString("facultyName", "") ?: ""
    val teacherName = sharedPreferences.getString("full_name", "Teacher") ?: "Teacher"

    LaunchedEffect(Unit) {
        studentViewModel.getAllStudents()
        attendanceViewModel.getAllAttendance()
    }

    val allStudents by studentViewModel.allStudents.observeAsState(emptyList())
    val allAttendance by attendanceViewModel.allAttendance.observeAsState(emptyList())
    val filteredStudents = allStudents.filter { it?.className == myFaculty }

    var subject by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var showQrDialog by remember { mutableStateOf(false) }


    val attendanceMap = remember { mutableStateMapOf<String, String>() }

    var prefilledKey by remember { mutableStateOf("") }

    LaunchedEffect(subject, date, allAttendance) {
        val key = "$subject|$date"
        if (subject.isNotBlank() && date.isNotBlank() && key != prefilledKey) {
            attendanceMap.clear()
            allAttendance
                .filter { it?.subject == subject && it?.date == date }
                .forEach { rec -> rec?.let { attendanceMap[it.studentId] = it.status } }
            prefilledKey = key
        }
    }

    val calendar = remember { Calendar.getInstance() }
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                date = "%04d-%02d-%02d".format(year, month + 1, dayOfMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Mark Attendance", style = MaterialTheme.typography.headlineSmall)
        Text(text = myFaculty, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = date,
            onValueChange = {},
            readOnly = true,
            label = { Text("Date") },
            placeholder = { Text("Tap the calendar to pick a date") },
            trailingIcon = {
                IconButton(onClick = { datePickerDialog.show() }) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Pick date")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (subject.isBlank() || date.isBlank()) {
                    Toast.makeText(context, "Enter subject and pick date first", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                showQrDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
        ) {
            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate QR for Students")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Mark Manually (${filteredStudents.size} students):",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (filteredStudents.isEmpty()) {
            Text(
                text = "No students in your faculty yet.",
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filteredStudents) { student ->
                student?.let { s ->
                    val currentStatus = attendanceMap[s.id]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = s.name, style = MaterialTheme.typography.bodyLarge)
                                Text(text = "Roll: ${s.rollNumber}", fontSize = 12.sp, color = Color.Gray)
                                if (currentStatus != null) {
                                    Text(
                                        text = if (currentStatus == "Present") "Marked Present" else "Marked Absent",
                                        fontSize = 11.sp,
                                        color = if (currentStatus == "Present") Color(0xFF2E7D32) else Color(0xFFC0392B)
                                    )
                                }
                            }
                            Row {
                                FilterChip(
                                    selected = currentStatus == "Present",
                                    onClick = { attendanceMap[s.id] = "Present" },
                                    label = { Text("Present") }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                FilterChip(
                                    selected = currentStatus == "Absent",
                                    onClick = { attendanceMap[s.id] = "Absent" },
                                    label = { Text("Absent") }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (subject.isBlank() || date.isBlank()) {
                    Toast.makeText(context, "Enter subject and pick date first", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (attendanceMap.isEmpty()) {
                    Toast.makeText(context, "Mark at least one student", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val entries = attendanceMap.toMap()
                entries.forEach { (studentId, status) ->
                    val student = filteredStudents.find { it?.id == studentId }
                    val existingRecord = allAttendance.find {
                        it?.studentId == studentId && it?.subject == subject && it?.date == date
                    }

                    if (existingRecord != null) {
                        val updated = existingRecord.copy(status = status)
                        attendanceViewModel.updateAttendance(existingRecord.id, updated) { _, _ -> }
                    } else {
                        val newId = FirebaseDatabase.getInstance().getReference("attendance").push().key.toString()
                        val model = AttendanceModel(
                            id = newId,
                            studentId = studentId,
                            studentName = student?.name ?: "",
                            subject = subject,
                            date = date,
                            status = status,
                            markedBy = teacherName
                        )
                        attendanceViewModel.addAttendance(newId, model) { _, _ -> }
                    }
                }

                Toast.makeText(context, "Saved attendance for ${entries.size} student(s)", Toast.LENGTH_SHORT).show()
                context.startActivity(Intent(context, AttendanceListActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
        ) {
            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Attendance")
        }
    }

    if (showQrDialog) {
        val qrContent = "ATTEND|$myFaculty|$subject|$date"
        val qrBitmap = remember(qrContent) { generateQrBitmap(qrContent) }

        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("Scan to Mark Present") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$subject  •  $date", color = Color.Gray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    qrBitmap?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Attendance QR Code",
                            modifier = Modifier.size(220.dp)
                        )
                    } ?: Text("Could not generate QR code.")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Students in $myFaculty scan this to mark themselves Present.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}