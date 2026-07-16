package com.example.attendancemanagerapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendancemanagerapp.ViewModel.AttendanceViewModel
import com.example.attendancemanagerapp.repo.AttendanceRepoImpl
import com.example.attendancemanagerapp.ui.theme.AttendanceManagerAppTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val StudentPrimary = Color(0xFF4A90E2)
private val StudentBg = Color(0xFFEAF2FF)

class StudentDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AttendanceManagerAppTheme {
                StudentDashboardScreen()
            }
        }
    }
}

@Composable
fun StudentDashboardScreen() {
    val context = LocalContext.current
    val viewModel = remember { AttendanceViewModel(AttendanceRepoImpl()) }

    val sharedPreferences = context.getSharedPreferences("User", Context.MODE_PRIVATE)
    val studentName = sharedPreferences.getString("full_name", "Student") ?: "Student"
    val studentRecordId = sharedPreferences.getString("studentRecordId", "") ?: ""

    LaunchedEffect(Unit) {
        viewModel.getAllAttendance()
    }

    val allAttendance by viewModel.allAttendance.observeAsState(emptyList())


    val calendar = remember { Calendar.getInstance() }
    val currentMonth = calendar.get(Calendar.MONTH) + 1
    val currentYear = calendar.get(Calendar.YEAR)
    val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)

    val myRecords = allAttendance.filter { it?.studentId == studentRecordId }

    fun isSaturday(dateStr: String): Boolean {
        return try {
            val parts = dateStr.split("-")
            val cal = Calendar.getInstance()
            cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
            cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY
        } catch (e: Exception) {
            false
        }
    }

    val thisMonthRecords = myRecords.filter {
        it != null &&
                it.date.startsWith("%04d-%02d".format(currentYear, currentMonth)) &&
                !isSaturday(it.date)
    }

    val totalCount = thisMonthRecords.size
    val presentCount = thisMonthRecords.count { it?.status == "Present" }
    val percentage = if (totalCount > 0) (presentCount * 100 / totalCount) else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudentBg)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudentPrimary)
                .padding(horizontal = 20.dp, vertical = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Welcome, $studentName",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = {
                        context.startActivity(Intent(context, ProfileActivity::class.java))
                    },
                    modifier = Modifier.testTag("nav_profile")
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "View Profile",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Your attendance overview",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp
            )
        }

        Column(modifier = Modifier.padding(20.dp)) {

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        context.startActivity(Intent(context, ScanAttendanceActivity::class.java))
                    },
                    modifier = Modifier.weight(1f).testTag("scan_qr_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudentPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scan QR", fontSize = 14.sp)
                }

                Button(
                    onClick = {
                        context.startActivity(Intent(context, ChangePasswordActivity::class.java))
                    },
                    modifier = Modifier.weight(1f).testTag("change_password_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudentPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Password", fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Percentage Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth().testTag("percentage_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = monthLabel, color = Color.Gray, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .background(
                                color = when {
                                    totalCount == 0 -> Color(0xFFE0E0E0)
                                    percentage >= 75 -> Color(0xFFDFF5E1)
                                    percentage >= 50 -> Color(0xFFFFF3CD)
                                    else -> Color(0xFFFADBD8)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (totalCount > 0) "$percentage%" else "--",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                totalCount == 0 -> Color.Gray
                                percentage >= 75 -> Color(0xFF2E7D32)
                                percentage >= 50 -> Color(0xFFB8860B)
                                else -> Color(0xFFC0392B)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (totalCount > 0)
                            "$presentCount out of $totalCount classes attended"
                        else
                            "No attendance recorded yet this month",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Recent Attendance",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (thisMonthRecords.isEmpty()) {
                Text(
                    text = "Nothing to show yet.",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.testTag("empty_attendance_msg")
                )
            }

            LazyColumn(
                modifier = Modifier.testTag("attendance_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(thisMonthRecords.sortedByDescending { it?.date }) { record ->
                    record?.let {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth().testTag("attendance_record_${it.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = it.subject,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = it.date,
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (it.status == "Present")
                                                Color(0xFFDFF5E1) else Color(0xFFFADBD8),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = it.status,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (it.status == "Present")
                                            Color(0xFF2E7D32) else Color(0xFFC0392B)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}