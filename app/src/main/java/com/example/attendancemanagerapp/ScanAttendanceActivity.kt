package com.example.attendancemanagerapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.attendancemanagerapp.ViewModel.AttendanceViewModel
import com.example.attendancemanagerapp.model.AttendanceModel
import com.example.attendancemanagerapp.repo.AttendanceRepoImpl
import com.example.attendancemanagerapp.ui.theme.AttendanceManagerAppTheme
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class ScanAttendanceActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AttendanceManagerAppTheme {
                ScanAttendanceScreen()
            }
        }
    }
}

@Composable
fun ScanAttendanceScreen() {
    val context = LocalContext.current
    val attendanceViewModel = remember { AttendanceViewModel(AttendanceRepoImpl()) }

    val sharedPreferences = context.getSharedPreferences("User", Context.MODE_PRIVATE)
    val studentRecordId = sharedPreferences.getString("studentRecordId", "") ?: ""
    val studentName = sharedPreferences.getString("full_name", "Student") ?: "Student"
    val myFaculty = sharedPreferences.getString("facultyName", "") ?: ""

    var statusMessage by remember { mutableStateOf("Tap the button below to scan your teacher's QR code.") }
    var isSuccess by remember { mutableStateOf<Boolean?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val scanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        val content = result.contents
        if (content == null) {
            statusMessage = "Scan cancelled."
            isSuccess = null
            return@rememberLauncherForActivityResult
        }

        val parts = content.split("|")
        if (parts.size != 4 || parts[0] != "ATTEND") {
            statusMessage = "This isn't a valid attendance QR code."
            isSuccess = false
            return@rememberLauncherForActivityResult
        }

        val qrFaculty = parts[1]
        val qrSubject = parts[2]
        val qrDate = parts[3]

        if (studentRecordId.isBlank()) {
            statusMessage = "Your account isn't linked to a student record. Contact Admin."
            isSuccess = false
            return@rememberLauncherForActivityResult
        }

        if (qrFaculty != myFaculty) {
            statusMessage = "This QR code is for a different faculty."
            isSuccess = false
            return@rememberLauncherForActivityResult
        }

        isLoading = true
        statusMessage = "Marking you present…"

        val attendanceRef = FirebaseDatabase.getInstance().getReference("attendance")
        attendanceRef.orderByChild("studentId").equalTo(studentRecordId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var alreadyMarked = false
                    for (child in snapshot.children) {
                        val record = child.getValue(AttendanceModel::class.java)
                        if (record != null && record.subject == qrSubject && record.date == qrDate) {
                            alreadyMarked = true
                        }
                    }

                    if (alreadyMarked) {
                        isLoading = false
                        statusMessage = "You're already marked for $qrSubject on $qrDate."
                        isSuccess = false
                        return
                    }

                    val newId = attendanceRef.push().key.toString()
                    val model = AttendanceModel(
                        id = newId,
                        studentId = studentRecordId,
                        studentName = studentName,
                        subject = qrSubject,
                        date = qrDate,
                        status = "Present",
                        markedBy = "QR Scan"
                    )

                    attendanceViewModel.addAttendance(newId, model) { success, message ->
                        isLoading = false
                        isSuccess = success
                        statusMessage = if (success)
                            "Marked Present for $qrSubject on $qrDate."
                        else
                            message
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    isLoading = false
                    statusMessage = "Something went wrong: ${error.message}"
                    isSuccess = false
                }
            })
    }

    fun launchScanner() {
        val options = ScanOptions()
            .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            .setPrompt("Scan your teacher's attendance QR code")
            .setBeepEnabled(true)
            .setOrientationLocked(true)
        scanLauncher.launch(options)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchScanner()
        } else {
            statusMessage = "Camera permission is needed to scan the QR code."
            isSuccess = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF2FF))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.QrCodeScanner,
            contentDescription = null,
            tint = Color(0xFF4A90E2),
            modifier = Modifier.size(72.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Scan Attendance QR",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = statusMessage,
            fontSize = 14.sp,
            color = when (isSuccess) {
                true -> Color(0xFF2E7D32)
                false -> Color(0xFFC0392B)
                null -> Color.Gray
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    val hasPermission = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED

                    if (hasPermission) {
                        launchScanner()
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan QR Code")
            }
        }
    }
}