package com.example.attendancemanagerapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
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
import com.example.attendancemanagerapp.ViewModel.StudentViewModel
import com.example.attendancemanagerapp.ViewModel.UserViewModel
import com.example.attendancemanagerapp.model.StudentModel
import com.example.attendancemanagerapp.model.UserModel
import com.example.attendancemanagerapp.repo.StudentRepoImpl
import com.example.attendancemanagerapp.repo.UserRepoImpl
import com.example.attendancemanagerapp.ui.theme.AttendanceManagerAppTheme
import com.google.firebase.database.FirebaseDatabase

private val StudentPrimary = Color(0xFF4A90E2)
private val StudentBg = Color(0xFFEAF2FF)

val facultyOptions = listOf("Robotics", "Software Engineering", "Ethical Hacking")

class AddStudentActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val studentId = intent.getStringExtra("studentId")
        setContent {
            AttendanceManagerAppTheme {
                AddStudentScreen(studentId)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(studentId: String?) {
    val context = LocalContext.current
    val viewModel = remember { StudentViewModel(StudentRepoImpl()) }
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val isEditMode = studentId != null

    var name by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (isEditMode && studentId != null) {
            viewModel.getStudentById(studentId)
        }
    }

    val studentData by viewModel.student.observeAsState()

    LaunchedEffect(studentData) {
        studentData?.let {
            name = it.name
            rollNumber = it.rollNumber
            faculty = it.className
            contact = it.contact
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudentBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudentPrimary)
                .padding(horizontal = 12.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = if (isEditMode) "Edit Student" else "Add Student",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isEditMode) "Update student details" else "Create student record and account",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(StudentPrimary.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = StudentPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = rollNumber,
                        onValueChange = { rollNumber = it },
                        label = { Text("Roll Number") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = faculty,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Faculty") },
                            leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            facultyOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        faculty = option
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text("Contact") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!isEditMode) {
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Student's Email (for login)") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Temporary Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (name.isBlank() || rollNumber.isBlank()) {
                                Toast.makeText(context, "Name and Roll Number required", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (faculty.isBlank()) {
                                Toast.makeText(context, "Please select a faculty", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (isEditMode) {
                                val model = StudentModel(
                                    id = studentId!!,
                                    name = name,
                                    rollNumber = rollNumber,
                                    className = faculty,
                                    contact = contact,
                                    banned = studentData?.banned ?: false,
                                    loginUid = studentData?.loginUid ?: ""
                                )
                                viewModel.updateStudent(studentId, model) { success, message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    if (success) {
                                        context.startActivity(Intent(context, StudentListActivity::class.java))
                                    }
                                }
                            } else {
                                if (email.isBlank() || password.isBlank()) {
                                    Toast.makeText(context, "Email and password are required to create the student's login", Toast.LENGTH_LONG).show()
                                    return@Button
                                }
                                if (password.length < 6) {
                                    Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                isSaving = true
                                val newId = FirebaseDatabase.getInstance().getReference("students").push().key.toString()
                                val model = StudentModel(
                                    id = newId,
                                    name = name,
                                    rollNumber = rollNumber,
                                    className = faculty,
                                    contact = contact
                                )

                                viewModel.addStudent(newId, model) { studentSuccess, studentMessage ->
                                    if (!studentSuccess) {
                                        isSaving = false
                                        Toast.makeText(context, studentMessage, Toast.LENGTH_LONG).show()
                                        return@addStudent
                                    }

                                    userViewModel.createManagedAccount(context, email.trim(), password.trim()) { accSuccess, accMessage, uid ->
                                        isSaving = false
                                        if (accSuccess) {
                                            val userModel = UserModel(
                                                id = uid,
                                                name = name.trim(),
                                                email = email.trim(),
                                                address = "",
                                                contact = contact.trim(),
                                                role = "student",
                                                approved = true,
                                                teacherId = "",
                                                facultyName = faculty,
                                                studentRecordId = newId
                                            )
                                            userViewModel.addUser(uid, userModel) { addSuccess, addMessage ->
                                                if (addSuccess) {
                                                    viewModel.linkLoginUid(newId, uid) { _, _ -> }
                                                }
                                                Toast.makeText(
                                                    context,
                                                    if (addSuccess) "Student added and account created" else addMessage,
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                if (addSuccess) {
                                                    context.startActivity(Intent(context, StudentListActivity::class.java))
                                                }
                                            }
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Student record saved, but account creation failed: $accMessage",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudentPrimary),
                        enabled = !isSaving
                    ) {
                        Text(
                            text = if (isSaving) "Saving..." else if (isEditMode) "Update Student" else "Add Student & Create Account",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}