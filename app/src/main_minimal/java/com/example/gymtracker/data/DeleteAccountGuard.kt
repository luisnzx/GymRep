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

    /** Recency window used before deleting Firestore while auth is still valid. */
    const val REAUTH_MAX_AGE_MILLIS = 5L * 60 * 1000L

    /** Testable by exception class name; the production catch uses the real type. */
    fun requiresReauth(errorClass: String?): Boolean =
        errorClass == FIREBASE_RECENT_LOGIN_EXCEPTION

    /** Walks the cause chain so a wrapped Auth failure still counts. */
    fun requiresReauth(error: Throwable?): Boolean =
        generateSequence(error) { it.cause }
            .any { it.javaClass.name == FIREBASE_RECENT_LOGIN_EXCEPTION }

    /**
     * True when there is no sign-in timestamp or the last sign-in is older than
     * the re-auth window. Checked before any Firestore/Auth/local deletion.
     */
    fun needsReauth(
        lastSignInTimestamp: Long?,
        now: Long = System.currentTimeMillis(),
        maxAgeMillis: Long = REAUTH_MAX_AGE_MILLIS
    ): Boolean = lastSignInTimestamp == null || now - lastSignInTimestamp > maxAgeMillis

    fun message(english: Boolean): String = if (english) {
        "Your session has expired. Sign in again and tap Delete account to retry."
    } else {
        "Tu sesión ha caducado. Inicia sesión otra vez y pulsa Eliminar cuenta para reintentar."
    }
}