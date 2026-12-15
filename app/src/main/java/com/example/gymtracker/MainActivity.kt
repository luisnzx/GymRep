package com.example.gymtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = GymTrackerDatabase.getDatabase(applicationContext)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = androidx.compose.ui.graphics.Color(0xFF526B57),
                    secondary = androidx.compose.ui.graphics.Color(0xFF8A6548),
                    background = androidx.compose.ui.graphics.Color(0xFFF4F5F0),
                    surface = androidx.compose.ui.graphics.Color(0xFFF4F5F0)
                )
            ) {
                Surface {
                    HomeScreen(database = database)
                }
            }
        }
    }
}
