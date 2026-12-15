package com.example.gymtracker.ui

import android.Manifest
import android.accounts.AccountManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.gymtracker.data.AuthException
import com.example.gymtracker.data.AuthManager
import com.example.gymtracker.database.GymTrackerDatabase
import kotlinx.coroutines.launch

private data class GoogleAccount(val email: String, val displayName: String?)

private fun readGoogleAccounts(context: Context): List<GoogleAccount> {
    val manager = AccountManager.get(context)
    return manager.getAccountsByType("com.google").map { account ->
        GoogleAccount(account.name, null)
    }
}

@Composable
fun AuthScreen(
    database: GymTrackerDatabase,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onAuthenticated: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authManager = remember(database) { AuthManager(database) }

    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var googleAccounts by remember { mutableStateOf<List<GoogleAccount>>(emptyList()) }
    var showAccountPicker by remember { mutableStateOf(false) }

    val signInWithGoogle: suspend (GoogleAccount) -> Unit = { account ->
        loading = true
        error = null
        try {
            val user = authManager.loginOrRegisterGoogle(account.email, account.displayName)
            onAuthenticated(user.id)
        } catch (e: AuthException) {
            error = e.message
        } catch (e: Exception) {
            error = "No se pudo iniciar sesión con Google."
        } finally {
            loading = false
        }
    }

    fun readAccountsAndSignIn() {
        val accounts = readGoogleAccounts(context)
        if (accounts.isEmpty()) {
            error = "No hay cuentas de Google en este dispositivo."
        } else if (accounts.size == 1) {
            scope.launch { signInWithGoogle(accounts.first()) }
        } else {
            googleAccounts = accounts
            showAccountPicker = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            readAccountsAndSignIn()
        } else {
            error = "Permiso denegado: no se pueden leer las cuentas de Google."
        }
    }

    fun onGoogleClick() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.GET_ACCOUNTS
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            readAccountsAndSignIn()
        } else {
            permissionLauncher.launch(Manifest.permission.GET_ACCOUNTS)
        }
    }

    val onSubmit = {
        error = null
        if (!loading) {
            if (isRegister && password != confirmPassword) {
                error = "Las contraseñas no coinciden."
            } else {
                scope.launch {
                    loading = true
                    try {
                        val user = if (isRegister) {
                            authManager.registerEmail(name, email, password)
                        } else {
                            authManager.loginEmail(email, password)
                        }
                        onAuthenticated(user.id)
                    } catch (e: AuthException) {
                        error = e.message
                    } catch (e: Exception) {
                        error = "No se pudo completar la operación."
                    } finally {
                        loading = false
                    }
                }
            }
        }
    }

    GymAppTheme(darkTheme) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "GYMTRACKER",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isRegister) "Crear cuenta" else "Iniciar sesión",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isRegister) {
                        "Crea tu cuenta y guarda tus entrenamientos y rangos."
                    } else {
                        "Bienvenido de vuelta a tu entrenamiento."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !isRegister,
                                onClick = {
                                    isRegister = false
                                    error = null
                                },
                                label = { Text("Iniciar sesión") }
                            )
                            FilterChip(
                                selected = isRegister,
                                onClick = {
                                    isRegister = true
                                    error = null
                                },
                                label = { Text("Crear cuenta") }
                            )
                        }

                        if (isRegister) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Nombre") },
                                singleLine = true,
                                enabled = !loading,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Correo") },
                            singleLine = true,
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Contraseña") },
                            singleLine = true,
                            enabled = !loading,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (isRegister) {
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Repetir contraseña") },
                                singleLine = true,
                                enabled = !loading,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        error?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = onSubmit,
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            Text(
                                if (loading) "Procesando..."
                                else if (isRegister) "Crear cuenta"
                                else "Iniciar sesión"
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            Text(
                                text = "O",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }

                        OutlinedButton(
                            onClick = { onGoogleClick() },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (loading) "Conectando Google..." else "Continuar con Google")
                        }

                        Text(
                            text = "Google usa la cuenta que tengas en el dispositivo. Al entrar se crea o enlaza tu cuenta y se guardan tus entrenamientos y rangos en el teléfono.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = "Tu cuenta y tus datos quedan guardados en este teléfono.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Apariencia",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        selected = !darkTheme,
                        onClick = { onThemeChange(false) },
                        label = { Text("Claro") }
                    )
                    FilterChip(
                        selected = darkTheme,
                        onClick = { onThemeChange(true) },
                        label = { Text("Oscuro") }
                    )
                }
            }
        }
    }

    if (showAccountPicker) {
        AlertDialog(
            onDismissRequest = { showAccountPicker = false },
            title = { Text("Elegí tu cuenta de Google") },
            text = {
                Column {
                    googleAccounts.forEach { account ->
                        Text(
                            text = account.email,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    showAccountPicker = false
                                    scope.launch { signInWithGoogle(account) }
                                },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showAccountPicker = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
