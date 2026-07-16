package com.example.attendancemanagerapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendancemanagerapp.model.StudentModel
import com.example.attendancemanagerapp.ui.theme.AttendanceManagerAppTheme
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

private val ProfilePrimary = Color(0xFF4A90E2)
private val ProfileBg = Color(0xFFEAF2FF)

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AttendanceManagerAppTheme {
                ProfileScreen()
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences("User", Context.MODE_PRIVATE)

    val name = sharedPreferences.getString("full_name", "") ?: ""
    val email = sharedPreferences.getString("email", "") ?: ""
    val role = sharedPreferences.getString("role", "") ?: ""
    val facultyName = sharedPreferences.getString("facultyName", "") ?: ""
    val studentRecordId = sharedPreferences.getString("studentRecordId", "") ?: ""


    var studentDetails by remember { mutableStateOf<StudentModel?>(null) }

    LaunchedEffect(studentRecordId) {
        if (role == "student" && studentRecordId.isNotBlank()) {
            FirebaseDatabase.getInstance().getReference("students")
                .child(studentRecordId)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        studentDetails = snapshot.getValue(StudentModel::class.java)
                    }

                    override fun onCancelled(error: DatabaseError) {
                    }
                })
        }
    }

    val roleLabel = when (role) {
        "admin" -> "Administrator"
        "teacher" -> "Teacher"
        "student" -> "Student"
        else -> "User"
    }

    val roleIcon: ImageVector = when (role) {
        "admin" -> Icons.Default.Shield
        "teacher" -> Icons.Default.School
        else -> Icons.Default.Person
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBg)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ProfilePrimary)
                .padding(horizontal = 12.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { (context as? ComponentActivity)?.finish() },
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "My Profile",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(10.dp))


            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(ProfilePrimary.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (name.isNotBlank()) name.take(1).uppercase() else "?",
                    color = ProfilePrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = name.ifBlank { "Unnamed" },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.testTag("profile_name")
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(ProfilePrimary.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("role_badge")
            ) {
                Icon(roleIcon, contentDescription = null, tint = ProfilePrimary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(roleLabel, color = ProfilePrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth().testTag("profile_card")
            ) {
                Column(modifier = Modifier.padding(6.dp)) {

                    ProfileInfoRow(icon = Icons.Default.Email, label = "Email", value = email.ifBlank { "—" }, tag = "email_row")

                    if (facultyName.isNotBlank()) {
                        HorizontalDivider(color = Color(0xFFEFEFEF))
                        ProfileInfoRow(icon = Icons.Default.School, label = "Faculty", value = facultyName, tag = "faculty_row")
                    }

                    if (role == "student") {
                        studentDetails?.let { s ->
                            if (s.rollNumber.isNotBlank()) {
                                HorizontalDivider(color = Color(0xFFEFEFEF))
                                ProfileInfoRow(icon = Icons.Default.Badge, label = "Roll Number", value = s.rollNumber, tag = "roll_number_row")
                            }
                            if (s.className.isNotBlank()) {
                                HorizontalDivider(color = Color(0xFFEFEFEF))
                                ProfileInfoRow(icon = Icons.Default.School, label = "Class", value = s.className, tag = "class_row")
                            }
                            if (s.contact.isNotBlank()) {
                                HorizontalDivider(color = Color(0xFFEFEFEF))
                                ProfileInfoRow(icon = Icons.Default.Person, label = "Contact", value = s.contact, tag = "contact_row")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileInfoRow(icon: ImageVector, label: String, value: String, tag: String = "") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(ProfilePrimary.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ProfilePrimary, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1A1A1A))
        }
    }
}