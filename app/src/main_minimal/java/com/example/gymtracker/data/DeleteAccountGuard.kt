package com.example.gymtracker.data

/**
 * Pure guard helpers for account deletion.
 *
 * Firebase throws FirebaseAuthRecentLoginRequiredException from
 * FirebaseUser.delete() when the sign-in is too old. That exception must be
 * detected before Firestore or Room data is wiped; otherwise the app can leave
 * an authenticated Firebase account with local data already removed.
 */
object DeleteAccountGuard {
    const val FIREBASE_RECENT_LOGIN_EXCEPTION =
        "com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException"

    /** Testable by exception class name; the production catch uses the real type. */
    fun requiresReauth(errorClass: String?): Boolean =
        errorClass == FIREBASE_RECENT_LOGIN_EXCEPTION

    /** Walks the cause chain so a wrapped Auth failure still counts. */
    fun requiresReauth(error: Throwable?): Boolean =
        generateSequence(error) { it.cause }
            .any { it.javaClass.name == FIREBASE_RECENT_LOGIN_EXCEPTION }

    fun message(english: Boolean): String = if (english) {
        "Your session has expired. Sign in again and tap Delete account to retry."
    } else {
        "Tu sesión ha caducado. Inicia sesión otra vez y pulsa Eliminar cuenta para reintentar."
    }
}