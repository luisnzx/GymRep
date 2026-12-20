package com.example.gymtracker.ui

import android.content.Context
import androidx.compose.foundation.background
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
import android.util.Base64
import android.widget.Toast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.gymtracker.ui.theme.GymAppTheme
import com.example.gymtracker.BuildConfig
import com.example.gymtracker.data.AuthException
import com.example.gymtracker.data.AuthManager
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.UserEntity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

@Suppress("CredentialManagerSignInWithGoogle") // the flow already uses GoogleIdTokenCredential for the ID token
private data class GoogleProfile(
    val id: String,
    val name: String?,
    val email: String,
    val pictureUrl: String?,
    val idToken: String
)

private fun decodeGoogleIdToken(idToken: String): GoogleProfile {
    val parts = idToken.split('.')
    if (parts.size != 3) throw AuthException("Token de Google inválido.")
    val payload = parts[1]
    val base64 = payload.replace('-', '+').replace('_', '/')
    val padded = base64.padEnd(base64.length + (4 - base64.length % 4) % 4, '=')
    val json = String(Base64.decode(padded, Base64.DEFAULT), Charsets.UTF_8)
    val token = JSONObject(json)
    val email = token.optString("email").trim()
    if (email.isEmpty()) throw AuthException("La cuenta de Google no tiene correo.")
    val id = token.optString("sub").trim()
    if (id.isEmpty()) throw AuthException("El token de Google no tiene identificador.")
    return GoogleProfile(
        id = id,
        name = token.optString("name").trim().takeIf { it.length >= 2 },
        email = email,
        pictureUrl = token.optString("picture").trim().takeIf { it.isNotBlank() },
        idToken = idToken
    )
}

private suspend fun signInWithGoogleId(
    context: Context,
    credentialManager: CredentialManager,
    webClientId: String
): GoogleProfile {
    if (webClientId.isBlank()) {
        throw AuthException("Falta configurar el web client ID de Google. Habilita Google en Firebase y descarga google-services.json actualizado.")
    }
    // false para que aparezca la cuenta aunque no se haya usado antes en la app.
    // Con true solo se ofrecen cuentas Google ya usadas; útil después del primer inicio.
    val googleIdOption = GetGoogleIdOption.Builder()
        .setServerClientId(webClientId)
        .setFilterByAuthorizedAccounts(false)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    val result = try {
        credentialManager.getCredential(context = context, request = request)
    } catch (e: NoCredentialException) {
        throw AuthException("No hay ninguna cuenta Google disponible para iniciar sesión.")
    }
    val credential = result.credential
    if (credential !is CustomCredential ||
        credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        throw AuthException("La credencial no es de Google.")
    }
    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
    // No se crea ningún usuario en Firebase Auth: la identidad y la foto se
    // leen del ID token y la cuenta se gestiona en la base de datos local.
    return decodeGoogleIdToken(googleIdTokenCredential.idToken)
}

@Composable
fun AuthScreen(
    database: GymTrackerDatabase,
    darkTheme: Boolean,
    designTheme: DesignTheme,
    onThemeChange: (Boolean) -> Unit,
        onAuthenticated: (UserEntity) -> Unit
    ) {
    val context = LocalContext.current
    val english = LocalAppLanguage.current == AppLanguage.ENGLISH
    val scope = rememberCoroutineScope()
    val authManager = remember(database) { AuthManager(database) }
        val credentialManager = remember(context) { CredentialManager.create(context) }
    val webClientId = BuildConfig.DEFAULT_WEB_CLIENT_ID

    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val onGoogleClick = {
        scope.launch {
            loading = true
            error = null
            try {
                val profile = signInWithGoogleId(
                    context = context,
                    credentialManager = credentialManager,
                    webClientId = webClientId
                )

                // Firebase Auth cannot sign in with a Google credential without
                // creating a user when no Firebase account exists. Only use it
                // when the local profile already stores a Firebase UID (account
                // created by an older build); new Google accounts stay local so
                // no new Firebase users are created.
                val existing = authManager.findUserByEmail(profile.email)
                val firebaseUid = existing?.firebaseUid
                    ?: existing?.takeIf {
                        it.provider == "google" &&
                            it.googleId != null &&
                            it.googleId != profile.id
                    }?.googleId

                var syncWarning: String? = null
                if (firebaseUid != null) {
                    try {
                        val credential = GoogleAuthProvider.getCredential(profile.idToken, null)
                        val firebaseUser = FirebaseAuth.getInstance()
                            .signInWithCredential(credential)
                            .await()
                            .user
                            ?: throw AuthException("Firebase no devolvió el usuario.")
                        if (firebaseUser.uid != firebaseUid) {
                            // If the stored UID no longer exists, Firebase would
                            // create a new account. Remove it so the app never
                            // leaves an unexpected Firebase user behind.
                            val createdRecently = firebaseUser.metadata?.creationTimestamp?.let {
                                it > System.currentTimeMillis() - 120_000L
                            } == true
                            if (createdRecently) runCatching { firebaseUser.delete().await() }
                            FirebaseAuth.getInstance().signOut()
                            throw AuthException("La cuenta Google no coincide con la cuenta de Firebase guardada.")
                        }
                    } catch (e: Exception) {
                        runCatching { FirebaseAuth.getInstance().signOut() }
                        syncWarning = "No se pudo abrir la sesión de Firebase para sincronizar. La cuenta queda local; prueba a sincronizar más tarde."
                    }
                }

                val user = authManager.loginOrRegisterGoogle(
                    profile.email,
                    profile.name,
                    profile.id,
                    profile.pictureUrl,
                    firebaseUid
                )
                onAuthenticated(user)
                if (syncWarning != null) {
                    Toast.makeText(context, translate(syncWarning, english), Toast.LENGTH_LONG).show()
                }
            } catch (e: GetCredentialException) {
                error = e.message ?: "No se pudo iniciar sesión con Google."
            } catch (e: AuthException) {
                error = translate(e.message ?: "No se pudo iniciar sesión con Google.", english)
            } catch (e: Exception) {
                error = translate("No se pudo iniciar sesión con Google.", english)
            } finally {
                loading = false
            }
        }
    }

    val onSubmit = {
        error = null
        if (!loading) {
            if (isRegister && password != confirmPassword) {
                error = translate("Las contraseñas no coinciden.", english)
            } else {
                scope.launch {
                    loading = true
                    try {
                        val user = if (isRegister) {
                                                    authManager.registerEmail(name, email, password)
                                                } else {
                                                    authManager.loginEmail(email, password)
                                                }
                                                onAuthenticated(user)
                    } catch (e: AuthException) {
                        error = translate(e.message ?: "No se pudo completar la operación.", english)
                    } catch (e: Exception) {
                        error = translate("No se pudo completar la operación.", english)
                    } finally {
                        loading = false
                    }
                }
            }
        }
    }

    GymAppTheme(darkTheme, designTheme) {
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
                    text = if (isRegister) localized("Crear cuenta") else localized("Iniciar sesión"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isRegister) {
                        localized("Crea tu cuenta y guarda tus entrenamientos y rangos.")
                    } else {
                        localized("Bienvenido de vuelta a tu entrenamiento.")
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
                                label = { Text(localized("Iniciar sesión")) }
                            )
                            FilterChip(
                                selected = isRegister,
                                onClick = {
                                    isRegister = true
                                    error = null
                                },
                                label = { Text(localized("Crear cuenta")) }
                            )
                        }

                        if (isRegister) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text(localized("Nombre")) },
                                singleLine = true,
                                enabled = !loading,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text(localized("Correo")) },
                            singleLine = true,
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(localized("Contraseña")) },
                            singleLine = true,
                            enabled = !loading,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (isRegister) {
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text(localized("Repetir contraseña")) },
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
                                if (loading) localized("Procesando...")
                                else if (isRegister) localized("Crear cuenta")
                                else localized("Iniciar sesión")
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
                            Text(if (loading) localized("Conectando Google...") else localized("Continuar con Google"))
                        }

                        Text(
                            text = localized("Google usa Credential Manager y Firebase Auth. Al entrar se crea o enlaza tu cuenta y se guardan tus entrenamientos y rangos en el teléfono."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = localized("Tu cuenta y tus datos quedan guardados en este teléfono."),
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
                        label = { Text(localized("Claro")) }
                    )
                    FilterChip(
                        selected = darkTheme,
                        onClick = { onThemeChange(true) },
                        label = { Text(localized("Oscuro")) }
                    )
                }
            }
        }
    }
}
