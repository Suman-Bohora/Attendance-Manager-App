package com.example.attendancemanagerapp

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.attendancemanagerapp.ViewModel.AttendanceViewModel
import com.example.attendancemanagerapp.repo.AttendanceRepoImpl
import com.example.attendancemanagerapp.ui.theme.AttendanceManagerAppTheme

class AttendanceListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AttendanceManagerAppTheme {
                AttendanceListScreen()
            }
        }
    }
}

@Composable
fun AttendanceListScreen() {
    val context = LocalContext.current
    val viewModel = remember { AttendanceViewModel(AttendanceRepoImpl()) }

    LaunchedEffect(Unit) {
        viewModel.getAllAttendance()
    }

    val records by viewModel.allAttendance.observeAsState(emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Attendance Records", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                context.startActivity(Intent(context, MarkAttendanceActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Mark Attendance")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(records) { record ->
                record?.let {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = it.studentName, style = MaterialTheme.typography.titleMedium)
                                Text(text = "Subject: ${it.subject}  Date: ${it.date}")
                                Text(text = "Status: ${it.status}")
                                Text(
                                    text = "Marked by: ${it.markedBy}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            IconButton(onClick = {
                                viewModel.deleteAttendance(it.id) { _, _ -> }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}