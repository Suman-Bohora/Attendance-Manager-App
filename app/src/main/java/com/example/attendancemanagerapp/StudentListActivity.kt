package com.example.attendancemanagerapp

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendancemanagerapp.repo.StudentRepoImpl
import com.example.attendancemanagerapp.ui.theme.AttendanceManagerAppTheme
import com.example.attendancemanagerapp.ViewModel.StudentViewModel
import com.example.attendancemanagerapp.model.StudentModel

private val ListPrimary = Color(0xFF4A90E2)
private val ListBg = Color(0xFFEAF2FF)

class StudentListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AttendanceManagerAppTheme {
                StudentListScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen() {
    val context = LocalContext.current
    val viewModel = remember { StudentViewModel(StudentRepoImpl()) }

    LaunchedEffect(Unit) {
        viewModel.getAllStudents()
    }

    val allStudents by viewModel.allStudents.observeAsState(emptyList())


    var filterFaculty by remember { mutableStateOf("All") }
    var filterExpanded by remember { mutableStateOf(false) }
    val filterOptions = listOf("All") + facultyOptions

    val students = if (filterFaculty == "All") allStudents
    else allStudents.filter { it?.className == filterFaculty }


    var studentPendingDelete by remember { mutableStateOf<StudentModel?>(null) }

    if (studentPendingDelete != null) {
        AlertDialog(
            onDismissRequest = { studentPendingDelete = null },
            title = { Text("Delete Student?") },
            text = { Text("This will permanently remove ${studentPendingDelete?.name}'s record and attendance history. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    studentPendingDelete?.let { viewModel.deleteStudent(it.id) { _, _ -> } }
                    studentPendingDelete = null
                }) {
                    Text("Delete", color = Color(0xFFE57373))
                }
            },
            dismissButton = {
                TextButton(onClick = { studentPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        containerColor = ListBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    context.startActivity(Intent(context, AddStudentActivity::class.java))
                },
                containerColor = ListPrimary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Student")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ListPrimary)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Students",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${students.size} student${if (students.size != 1) "s" else ""}",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }

            // Faculty filter dropdown
            Box(modifier = Modifier.padding(16.dp)) {
                ExposedDropdownMenuBox(
                    expanded = filterExpanded,
                    onExpandedChange = { filterExpanded = !filterExpanded }
                ) {
                    OutlinedTextField(
                        value = filterFaculty,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Filter by Faculty") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filterExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = filterExpanded,
                        onDismissRequest = { filterExpanded = false }
                    ) {
                        filterOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    filterFaculty = option
                                    filterExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (students.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        tint = Color(0xFFB0C4E8),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No students yet", color = Color.Gray, fontSize = 15.sp)
                    Text("Tap + to add a student", color = Color.LightGray, fontSize = 13.sp)
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(students) { student ->
                    student?.let {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(ListPrimary.copy(alpha = 0.15f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = it.name.take(1).uppercase(),
                                                color = ListPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = it.name,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.sp,
                                                    color = Color(0xFF1A1A1A)
                                                )
                                                if (it.banned) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .background(Color(0xFFFADBD8), RoundedCornerShape(6.dp))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            "BANNED",
                                                            color = Color(0xFFC0392B),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "Roll: ${it.rollNumber}  ·  ${it.className}",
                                                fontSize = 12.sp,
                                                color = Color(0xFF5C6B82)
                                            )
                                            if (it.contact.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Phone,
                                                        contentDescription = null,
                                                        tint = Color.Gray,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(it.contact, fontSize = 12.sp, color = Color.Gray)
                                                }
                                            }
                                        }
                                    }

                                    Row {
                                        IconButton(onClick = {
                                            val intent = Intent(context, AddStudentActivity::class.java)
                                            intent.putExtra("studentId", it.id)
                                            context.startActivity(intent)
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ListPrimary)
                                        }
                                        IconButton(onClick = {
                                            studentPendingDelete = it
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE57373))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        viewModel.setBanStatus(it.id, !it.banned) { _, _ -> }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (it.banned) Color(0xFFDFF5E1) else Color(0xFFFFF3CD)
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (it.banned) Icons.Default.LockOpen else Icons.Default.Block,
                                        contentDescription = null,
                                        tint = if (it.banned) Color(0xFF2E7D32) else Color(0xFFB8860B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (it.banned) "Unban Student" else "Ban Student",
                                        color = if (it.banned) Color(0xFF2E7D32) else Color(0xFFB8860B),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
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