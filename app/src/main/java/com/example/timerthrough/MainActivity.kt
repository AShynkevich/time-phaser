package com.example.timerthrough

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.timerthrough.ui.TimerThroughRoot
import com.example.timerthrough.ui.theme.TimerThroughTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TimerThroughTheme {
                TimerThroughRoot()
            }
        }
    }
}
