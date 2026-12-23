package com.example.gymtracker

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.example.gymtracker.data.SyncManager
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.UserEntity
import com.example.gymtracker.ui.AuthScreen
import com.example.gymtracker.ui.DesignTheme
import com.example.gymtracker.ui.HomeScreen
import com.example.gymtracker.ui.OnboardingScreen
import com.example.gymtracker.ui.localized
import com.example.gymtracker.ui.readAppLanguage
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val ACTION_SHOW_PERMISSIONS_RATIONALE = "androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE"
private const val ACTION_VIEW_PERMISSION_USAGE = "android.intent.action.VIEW_PERMISSION_USAGE"
private const val CATEGORY_HEALTH_PERMISSIONS = "android.intent.category.HEALTH_PERMISSIONS"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
                val database = GymTrackerDatabase.getDatabase(applicationContext)
                val prefs = getSharedPreferences("gym_tracker", MODE_PRIVATE)
                readAppLanguage(prefs)
                val showHealthConnectRationale = intent?.let { i ->
                    i.action == ACTION_SHOW_PERMISSIONS_RATIONALE ||
                        (i.action == ACTION_VIEW_PERMISSION_USAGE && i.hasCategory(CATEGORY_HEALTH_PERMISSIONS))
                } ?: false
                setContent {
                    if (showHealthConnectRationale) {
                        HealthConnectRationaleScreen(onClose = { finish() })
                        return@setContent
                    }
                    val designTheme = DesignTheme.fromPref(prefs.getString("design_theme", null))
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

            var authUser by remember { mutableStateOf<UserEntity?>(null) }
                        var userLoading by remember { mutableStateOf(currentUserId != null) }
                        val syncManager = remember(database, prefs) { SyncManager(database, prefs) }

                        var profileSyncing by remember { mutableStateOf(false) }

                        LaunchedEffect(currentUserId) {
                            val uid = currentUserId
                            if (uid == null) {
                                authUser = null
                                userLoading = false
                                return@LaunchedEffect
                            }
                            userLoading = true
                            authUser = database.userDao().getUserById(uid)
                            if (syncManager.isAvailable() && !syncManager.hasSyncedProfile()) {
                                // Fresh install/reinstall: pull the cloud profile once so
                                // onboardingCompleted and the plan are restored.
                                profileSyncing = true
                                lifecycleScope.launch {
                                    runCatching { withTimeoutOrNull(10_000) { syncManager.syncAll(uid, includeProfile = true) } }
                                    authUser = database.userDao().getUserById(uid)
                                    userLoading = false
                                    profileSyncing = false
                                }
                            } else {
                                userLoading = false
                            }
                        }

                        val user = authUser
                        when {
                            currentUserId == null -> AuthScreen(
                                                            database = database,
                                                            darkTheme = darkTheme,
                                                            designTheme = designTheme,
                                                            onThemeChange = { enabled ->
                                    prefs.edit().putBoolean("dark_theme", enabled).apply()
                                    darkTheme = enabled
                                },
                                onAuthenticated = { authenticated ->
                                    prefs.edit().putLong("current_user_id", authenticated.id).apply()
                                    currentUserId = authenticated.id
                                    authUser = authenticated
                                    userLoading = false
                                }
                            )
                            userLoading || profileSyncing -> LoadingScreen()
                            user == null -> LoadingScreen()
                            !user.onboardingCompleted -> OnboardingScreen(
                                                            database = database,
                                                            initial = user,
                                                            editing = false,
                                                            darkTheme = darkTheme,
                                                            designTheme = designTheme,
                                                            onThemeChange = { enabled ->
                                    prefs.edit().putBoolean("dark_theme", enabled).apply()
                                    darkTheme = enabled
                                },
                                onComplete = { updated ->
                                    authUser = updated
                                    currentUserId = updated.id
                                    userLoading = false
                                },
                                syncManager = syncManager
                            )
                            else -> HomeScreen(
                                                database = database,
                                                userId = user.id,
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
                                                    authUser = null
                                                    userLoading = false
                                                },
                                                onDeleteAccount = {
                                                    val current = authUser
                                                    if (current != null) {
                                                        lifecycleScope.launch {
                                                            val result = syncManager.deleteAccount(current)
                                                                                                                        if (result.ok) {
                                                                                                                                                                                        FirebaseAuth.getInstance().signOut()
                                                                                                                                                                                        prefs.edit().remove("current_user_id").apply()
                                                                                                                                                                                        currentUserId = null
                                                                                                                                                                                        authUser = null
                                                                                                                                                                                        userLoading = false
                                                                                                                                                                                        Toast.makeText(
                                                                                                                                                                                            this@MainActivity,
                                                                                                                                                                                            localized("Cuenta eliminada"),
                                                                                                                                                                                            Toast.LENGTH_SHORT
                                                                                                                                                                                        ).show()
                                                                                                                                                                                        val warning = result.warning
                                                                                                                            if (!warning.isNullOrBlank()) {
                                                                                                                                Toast.makeText(
                                                                                                                                    this@MainActivity,
                                                                                                                                    "Cuenta eliminada. $warning",
                                                                                                                                    Toast.LENGTH_LONG
                                                                                                                                ).show()
                                                                                                                            }
                                                                                                                        } else {
                                                                Toast.makeText(
                                                                    this@MainActivity,
                                                                    result.error ?: "No se pudo eliminar la cuenta",
                                                                    Toast.LENGTH_LONG
                                                                ).show()
                                                            }
                                                        }
                                                    }
                                                }
                                            )
                                                    }
                                    }
                                }
                            }

                            @Composable
                                                        private fun LoadingScreen() {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .background(Color(0xFF0B0C09)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                CircularProgressIndicator(color = Color(0xFFFF6B35))
                                                            }
                                                        }

                            @Composable
                            private fun HealthConnectRationaleScreen(onClose: () -> Unit) {
                                val context = LocalContext.current
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF0B0C09))
                                        .padding(24.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = localized("Health Connect"),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = localized("GymTracker lee tu recuento de pasos de Health Connect solo si concedes permiso. La lectura ocurre en el dispositivo y no se sube ni se sincroniza. Se usa solo para tu resumen de actividad y tu plan."),
                                        color = Color(0xFFE9EDF2),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Spacer(Modifier.height(24.dp))
                                    TextButton(onClick = {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(LegalUrls.PRIVACY_POLICY_URL)))
                                    }) {
                                        Text(text = localized("Política de privacidad"), color = Color(0xFFFF7A1A))
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Button(onClick = onClose) {
                                        Text(text = localized("Cerrar"))
                                    }
                                }
                            }
