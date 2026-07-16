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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendancemanagerapp.ViewModel.UserViewModel
import com.example.attendancemanagerapp.model.UserModel
import com.example.attendancemanagerapp.repo.UserRepoImpl
import com.example.attendancemanagerapp.ui.theme.AttendanceManagerAppTheme
import com.example.attendancemanagerapp.ui.theme.SoftSkyBlue

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AttendanceManagerAppTheme {
                LoginBody()
            }
        }
    }
}

fun saveUserSession(context: Context, user: UserModel) {
    val sharedPreferences = context.getSharedPreferences("User", Context.MODE_PRIVATE)
    sharedPreferences.edit()
        .putString("uid", user.id)
        .putString("full_name", user.name)
        .putString("email", user.email)
        .putString("role", user.role)
        .putString("facultyName", user.facultyName)
        .putString("studentRecordId", user.studentRecordId)
        .putBoolean("isLoggedIn", true)
        .apply()
}

@Composable
fun LoginBody() {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(false) }
    var pendingUid by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val viewModel = remember { UserViewModel(UserRepoImpl()) }

    val userData by viewModel.users.observeAsState()

    LaunchedEffect(userData) {
        val user = userData
        if (pendingUid != null && user != null && user.id == pendingUid) {
            if (user.banned) {
                Toast.makeText(context, "Your account has been banned by the Admin.", Toast.LENGTH_LONG).show()
                pendingUid = null
                return@LaunchedEffect
            }
            when (user.role) {
                "admin" -> {
                    saveUserSession(context, user)
                    context.startActivity(Intent(context, AdminDashboardActivity::class.java))
                }
                "teacher" -> {
                    if (user.approved) {
                        saveUserSession(context, user)
                        context.startActivity(Intent(context, DashboardActivity::class.java))
                    } else {
                        Toast.makeText(
                            context,
                            "Your teacher account is pending admin approval.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                "student" -> {
                    if (user.approved) {
                        saveUserSession(context, user)
                        context.startActivity(Intent(context, StudentDashboardActivity::class.java))
                    } else {
                        Toast.makeText(
                            context,
                            "Your student account is pending admin approval.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                else -> {
                    Toast.makeText(context, "Unknown role, contact admin", Toast.LENGTH_LONG).show()
                }
            }
            pendingUid = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSkyBlue)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(80.dp))

        Text(
            "Sign In",
            style = TextStyle(
                color = Color(0xFF1976D2),
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Login to Attendance Manager:\nSmart attendance made easy.",
            style = TextStyle(
                color = Color.Gray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth().testTag("email"),
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text("Enter Email") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth().testTag("password"),
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text("Enter Password") },
            visualTransformation =
                if (visibility) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = {
                    visibility = !visibility
                }) {
                    Image(
                        painter = painterResource(
                            id = if (visibility)
                                R.drawable.baseline_visibility_24
                            else
                                R.drawable.baseline_visibility_off_24
                        ),
                        contentDescription = "visibility",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        )

        Text(
            "Forgot Password?",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clickable {
                    context.startActivity(Intent(context, ForgetPaswwordActivity::class.java))
                },
            textAlign = TextAlign.End,
            color = Color(0xFF1976D2)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Enter email and password", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                viewModel.login(email.trim(), password.trim()) { success, message ->
                    if (success) {
                        // on success, message carries the uid (see UserRepoImpl.login)
                        pendingUid = message
                        viewModel.getUserById(message)
                    } else {
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("login")
        ) {
            Text("LOGIN")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row {
            Text("Don't have an account? ")

            Text(
                "Sign Up",
                modifier = Modifier.clickable {
                    context.startActivity(
                        Intent(context, RegistrationActivity::class.java)
                    )
                }.testTag("register"),
                color = Color(0xFF1976D2)
            )
        }
    }
}

@Composable
fun LoginCard(
    modifier: Modifier,
    image: Int,
    label: String
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = image),
                contentDescription = null,
                modifier = Modifier.size(25.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(label)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    AttendanceManagerAppTheme {
        LoginBody()
    }
}
