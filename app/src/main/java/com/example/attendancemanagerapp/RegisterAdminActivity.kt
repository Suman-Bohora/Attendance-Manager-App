package com.example.attendancemanagerapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.attendancemanagerapp.ViewModel.UserViewModel
import com.example.attendancemanagerapp.model.UserModel
import com.example.attendancemanagerapp.repo.UserRepoImpl
import com.example.attendancemanagerapp.ui.theme.SoftSkyBlue

class RegisterAdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RegisterAdminBody()
        }
    }
}

@Composable
fun RegisterAdminBody() {
    val context = LocalContext.current
    val viewModel = remember { UserViewModel(UserRepoImpl()) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(false) }

    var adminExists by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(Unit) {
        viewModel.checkAdminExists { exists ->
            adminExists = exists
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSkyBlue)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        when (adminExists) {
            null -> {
                CircularProgressIndicator(modifier = Modifier.testTag("loading"))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Checking...")
            }

            true -> {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth().testTag("admin_exists_card")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Admin Already Exists",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFF1976D2)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "This app only allows one admin account, and it has already been created. Please log in instead.",
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                context.startActivity(Intent(context, LoginActivity::class.java))
                            },
                            modifier = Modifier.fillMaxWidth().testTag("go_to_login_btn")
                        ) {
                            Text("Go to Login")
                        }
                    }
                }
            }

            false -> {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth().testTag("register_admin_card")
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        Text(
                            text = "Admin Registration",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "One-time setup. Only one admin can ever be created.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            modifier = Modifier.fillMaxWidth().testTag("admin_name"),
                            placeholder = { Text("Full Name") },
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth().testTag("admin_email"),
                            placeholder = { Text("Email") },
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth().testTag("admin_password"),
                            placeholder = { Text("Password") },
                            visualTransformation =
                                if (visibility) VisualTransformation.None
                                else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { visibility = !visibility }) {
                                    Icon(
                                        painter = painterResource(
                                            id = if (visibility)
                                                R.drawable.baseline_visibility_24
                                            else
                                                R.drawable.baseline_visibility_off_24
                                        ),
                                        contentDescription = "visibility"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_LONG).show()
                                    return@Button
                                }

                                // Final safety check right before writing, in case
                                // someone else registered admin in the meantime
                                viewModel.checkAdminExists { exists ->
                                    if (exists) {
                                        adminExists = true
                                        Toast.makeText(context, "Admin already exists", Toast.LENGTH_LONG).show()
                                        return@checkAdminExists
                                    }

                                    viewModel.register(email.trim(), password.trim()) { success, message, uid ->
                                        if (success) {
                                            val model = UserModel(
                                                id = uid,
                                                name = fullName.trim(),
                                                email = email.trim(),
                                                address = "",
                                                contact = "",
                                                role = "admin",
                                                approved = true,
                                                teacherId = ""
                                            )
                                            viewModel.addUser(uid, model) { addSuccess, addMessage ->
                                                if (addSuccess) {
                                                    Toast.makeText(context, "Admin account created", Toast.LENGTH_LONG).show()
                                                    context.startActivity(Intent(context, LoginActivity::class.java))
                                                } else {
                                                    Toast.makeText(context, addMessage, Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        } else {
                                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("register_admin_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
                        ) {
                            Text(text = "Register as Admin", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterAdminPreview() {
    RegisterAdminBody()
}
