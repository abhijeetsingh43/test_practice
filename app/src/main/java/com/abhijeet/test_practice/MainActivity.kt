package com.abhijeet.test_practice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abhijeet.test_practice.ui.screen.CameraListScreen
import com.abhijeet.test_practice.ui.theme.Test_practiceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Test_practiceTheme {
                CameraListScreen()
            }
        }
    }
}