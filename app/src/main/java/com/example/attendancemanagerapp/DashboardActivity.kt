package com.example.attendancemanagerapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendancemanagerapp.ViewModel.UserViewModel
import com.example.attendancemanagerapp.repo.UserRepoImpl

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DashboardBody()
        }
    }
}

@Composable
fun DashboardBody() {

    val softSkyBlue = Color(0xFFEAF2FF)

    val context = LocalContext.current
    val viewModel = remember { UserViewModel(UserRepoImpl()) }

    val sharedPreferences =
        context.getSharedPreferences("User", Context.MODE_PRIVATE)

    val name = sharedPreferences.getString("full_name", "Teacher")
    val faculty = sharedPreferences.getString("facultyName", "")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(softSkyBlue)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier.fillMaxWidth().testTag("dashboard_card")
        ) {

            Column(
                modifier = Modifier.padding(25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Welcome",
                        style = TextStyle(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A90E2)
                        )
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Image(
                        painter = painterResource(id = R.drawable.welcome),
                        contentDescription = "welcome image",
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Smart Attendance Manager App",
                    style = TextStyle(
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(25.dp))

                Card(
                    shape = RoundedCornerShape(15.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FF)),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(15.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "Hello, ${name ?: "Teacher"}",
                            style = TextStyle(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            ),
                            modifier = Modifier.testTag("welcome_text")
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = if (!faculty.isNullOrBlank()) "Faculty: $faculty" else "Welcome back to your dashboard",
                            style = TextStyle(
                                fontSize = 14.sp,
                                color = Color.Gray
                            ),
                            modifier = Modifier.testTag("faculty_text")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                Button(
                    onClick = {
                        context.startActivity(
                            Intent(context, MarkAttendanceActivity::class.java)
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("mark_attendance_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
                ) {
                    Text("Mark Attendance")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        context.startActivity(
                            Intent(context, AttendanceListActivity::class.java)
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("view_attendance_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
                ) {
                    Text("View Attendance")
                }

                Spacer(modifier = Modifier.height(12.dp))


                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(context, ProfileActivity::class.java))
                    },
                    modifier = Modifier.fillMaxWidth().testTag("view_profile_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4A90E2))
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View Profile")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(context, ChangePasswordActivity::class.java))
                    },
                    modifier = Modifier.fillMaxWidth().testTag("change_password_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4A90E2))
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Change Password")
                }

                Spacer(modifier = Modifier.height(20.dp))


                OutlinedButton(
                    onClick = {
                        viewModel.logout { success, message ->
                            if (success) {
                                sharedPreferences.edit().clear().apply()
                                Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show()
                                context.startActivity(Intent(context, LoginActivity::class.java))
                                (context as? ComponentActivity)?.finish()
                            } else {
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("logout_btn"),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFE57373)
                    )
                ) {
                    Text("Logout")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview(){
    DashboardBody()
}
