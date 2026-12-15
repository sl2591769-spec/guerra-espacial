package com.nayher.galaga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.nayher.galaga.ui.GalagaGameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Color(0xFF050816), surface = Color(0xFF10162B),
                primary = Color(0xFF35E7FF), secondary = Color(0xFFFF4D9D)
            )) { GalagaGameScreen() }
        }
    }
}
