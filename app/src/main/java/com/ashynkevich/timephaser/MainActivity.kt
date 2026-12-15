package com.ashynkevich.timephaser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ashynkevich.timephaser.ui.TimePhaserRoot
import com.ashynkevich.timephaser.ui.theme.TimePhaserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TimePhaserTheme {
                TimePhaserRoot()
            }
        }
    }
}
