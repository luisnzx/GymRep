package com.example.gymtracker

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.ui.AuthScreen
import com.example.gymtracker.ui.HomeScreen
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = GymTrackerDatabase.getDatabase(applicationContext)
        val prefs = getSharedPreferences("gym_tracker", MODE_PRIVATE)
        setContent {
            var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", true)) }
            var currentUserId by remember {
                mutableStateOf<Long?>(prefs.getLong("current_user_id", -1L).takeIf { it > 0 })
            }

            DisposableEffect(prefs) {
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                    if (key == "dark_theme") {
                        darkTheme = prefs.getBoolean(key, true)
                    }
                }
                prefs.registerOnSharedPreferenceChangeListener(listener)
                onDispose {
                    prefs.unregisterOnSharedPreferenceChangeListener(listener)
                }
            }

            LaunchedEffect(darkTheme) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
                window.statusBarColor = if (darkTheme) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                window.navigationBarColor = if (darkTheme) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            }

            val userId = currentUserId
            if (userId != null) {
                HomeScreen(
                    database = database,
                    userId = userId,
                    onLogout = {
                                            FirebaseAuth.getInstance().signOut()
                                            lifecycleScope.launch {
                                                runCatching {
                                                    CredentialManager.create(this@MainActivity)
                                                        .clearCredentialState(ClearCredentialStateRequest())
                                                }
                                            }
                                            prefs.edit().remove("current_user_id").apply()
                                            currentUserId = null
                                        }
                )
            } else {
                AuthScreen(
                    database = database,
                    darkTheme = darkTheme,
                    onThemeChange = { enabled ->
                        prefs.edit().putBoolean("dark_theme", enabled).apply()
                        darkTheme = enabled
                    },
                    onAuthenticated = { id ->
                        prefs.edit().putLong("current_user_id", id).apply()
                        currentUserId = id
                    }
                )
            }
        }
    }
}
