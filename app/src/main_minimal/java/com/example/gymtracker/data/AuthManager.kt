package com.example.gymtracker.data

import android.util.Base64
import android.util.Patterns
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.UserEntity
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AuthException(message: String) : Exception(message)

class AuthManager(private val database: GymTrackerDatabase) {
    private val dao = database.userDao()
    private val iterations = 120_000

    suspend fun registerEmail(name: String, email: String, password: String): UserEntity {
        val cleanName = name.trim()
        val normalized = email.trim().lowercase()
        if (cleanName.length < 2) throw AuthException("Introduce tu nombre.")
        if (!Patterns.EMAIL_ADDRESS.matcher(normalized).matches()) throw AuthException("Introduce un correo válido.")
        if (password.length < 8) throw AuthException("La contraseña debe tener al menos 8 caracteres.")
        if (dao.getUserByEmail(normalized) != null) throw AuthException("Ese correo ya está registrado.")

        val user = UserEntity(
            email = normalized,
            name = cleanName,
            phone = null,
            avatarUrl = null,
            passwordHash = hashPassword(password),
            provider = "email",
            createdAt = System.currentTimeMillis()
        )
        val id = dao.insertUser(user)
        return user.copy(id = id)
    }

    suspend fun loginEmail(email: String, password: String): UserEntity {
        val normalized = email.trim().lowercase()
        val user = dao.getUserByEmail(normalized)
            ?: throw AuthException("Correo o contraseña incorrectos.")
        if (user.passwordHash.isEmpty()) throw AuthException("Esta cuenta usa Google. Entrá con Google.")
        if (!verifyPassword(password, user.passwordHash)) {
            throw AuthException("Correo o contraseña incorrectos.")
        }
        return user
    }

    suspend fun findUserByEmail(email: String): UserEntity? =
        dao.getUserByEmail(email.trim().lowercase())

    suspend fun loginOrRegisterGoogle(
        email: String,
        displayName: String?,
        googleId: String,
        avatarUrl: String?,
        firebaseUid: String? = null
    ): UserEntity {
        val normalized = email.trim().lowercase()
        val existing = dao.getUserByEmail(normalized) ?: dao.getUserByGoogleId(googleId)
        if (existing != null) {
            // Link an existing local/Google record to the Google ID instead of
            // creating a second account or leaving the provider/ID unlinked.
            // Google users get the profile picture from their account (or none
            // if the account has no picture); the field stays editable.
            val linkedFirebaseUid = firebaseUid ?: existing.firebaseUid
            if (existing.provider != "google" || existing.googleId != googleId ||
                existing.avatarUrl != avatarUrl || existing.firebaseUid != linkedFirebaseUid
            ) {
                val linked = existing.copy(
                    provider = "google",
                    googleId = googleId,
                    avatarUrl = avatarUrl,
                    firebaseUid = linkedFirebaseUid
                )
                dao.updateUser(linked)
                return linked
            }
            return existing
        }

        val fallbackName = normalized.substringBefore('@').ifBlank { "Usuario" }
        val cleanName = displayName?.trim()?.takeIf { it.length >= 2 } ?: fallbackName
        val user = UserEntity(
            email = normalized,
            name = cleanName,
            phone = null,
            avatarUrl = avatarUrl,
            passwordHash = "",
            provider = "google",
            googleId = googleId,
            firebaseUid = firebaseUid,
            createdAt = System.currentTimeMillis()
        )
        val id = dao.insertUser(user)
        return user.copy(id = id)
    }

    private fun hashPassword(password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = pbkdf2(password, salt, iterations)
        return "pbkdf2$" + iterations + "$" + b64(salt) + "$" + b64(hash)
    }

    private fun pbkdf2(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded
    }

    private fun verifyPassword(password: String, stored: String): Boolean {
        val parts = stored.split("$")
        if (parts.size != 4 || parts[0] != "pbkdf2") return false
        val parsedIterations = parts[1].toIntOrNull() ?: return false
        val salt = runCatching { Base64.decode(parts[2], Base64.NO_WRAP) }.getOrNull() ?: return false
        val expected = runCatching { Base64.decode(parts[3], Base64.NO_WRAP) }.getOrNull() ?: return false
        val actual = pbkdf2(password, salt, parsedIterations)
        return MessageDigest.isEqual(expected, actual)
    }

    private fun b64(value: ByteArray): String =
        Base64.encodeToString(value, Base64.NO_WRAP)
}
