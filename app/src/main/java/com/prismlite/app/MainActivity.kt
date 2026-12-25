package com.prismlite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.prismlite.app.ui.PrismApp
import com.prismlite.app.ui.theme.PrismLiteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val startScreen = intent?.getStringExtra("startScreen")
        setContent {
            PrismLiteTheme {
                PrismApp(initialScreen = startScreen)
            }
        }
    }
}
