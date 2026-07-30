package com.example.moneyleakai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.moneyleakai.ui.screens.MoneyLeakApp
import com.example.moneyleakai.ui.theme.MoneyLeakTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind system bars; Scaffold + NavigationBar below apply their own insets padding.
        enableEdgeToEdge()
        setContent {
            MoneyLeakTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MoneyLeakApp()
                }
            }
        }
    }
}
