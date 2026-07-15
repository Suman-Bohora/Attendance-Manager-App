package com.example.attendancemanagerapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay


val SoftSkyBlue = Color(0xFFEAF2FF)

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplashBody()
        }
    }
}

@Composable
fun SplashBody() {

    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(Unit) {

        delay(1500)

        val sharedPreferences =
            context.getSharedPreferences("User", Context.MODE_PRIVATE)

        val isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)

        if (activity != null) {

            if (isLoggedIn) {
                context.startActivity(Intent(context, DashboardActivity::class.java))
            } else {
                context.startActivity(Intent(context, LoginActivity::class.java))
            }

            activity.finish()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSkyBlue),   // ✅ ONLY CHANGE ADDED HERE
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        androidx.compose.material3.Text(text = "Smart Attendance Manager App")

        Spacer(modifier = Modifier.height(20.dp))

        Image(
            painter = painterResource(id = R.drawable.attendance),
            contentDescription = null,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview
@Composable
fun SplashPreview() {
    SplashBody()
}