package com.example.capacenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.capacenotes.ui.navigation.CapaceNavHost
import com.example.capacenotes.ui.theme.CapaceNotesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CapaceNotesTheme {
                CapaceNavHost()
            }
        }
    }
}
