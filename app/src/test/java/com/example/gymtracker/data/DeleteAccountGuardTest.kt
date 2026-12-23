package com.example.gymtracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteAccountGuardTest {
    private val recentLogin =
        "com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException"

    @Test
    fun recentLoginExceptionRequiresReauth() {
        assertTrue(DeleteAccountGuard.requiresReauth(recentLogin))
    }

    @Test
    fun otherFailuresDoNotRequireReauth() {
        assertFalse(DeleteAccountGuard.requiresReauth("java.io.IOException"))
        assertFalse(DeleteAccountGuard.requiresReauth(errorClass = null))
        assertFalse(DeleteAccountGuard.requiresReauth("FirebaseAuthException"))
    }

    @Test
    fun messagesAreLocalized() {
        assertTrue(DeleteAccountGuard.message(english).contains("Sign in again"))
        assertFalse(DeleteAccountGuard.message(english).contains("sesión"))
        assertTrue(DeleteAccountGuard.message(english = false).contains("sesión"))
        assertFalse(DeleteAccountGuard.message(english = false).contains("Sign in again"))
    }

    @Test
    fun staleSessionRequiresReauth() {
        val now = 1_000_000L
        assertTrue(DeleteAccountGuard.needsReauth(now - 6 * 60 * 1000L, now))
    }

    @Test
    fun freshSessionDoesNotRequireReauth() {
        val now = 1_000_000L
        assertFalse(DeleteAccountGuard.needsReauth(now - 4 * 60 * 1000L, now))
    }

    @Test
    fun nullSessionRequiresReauth() {
        val now = 1_000_000L
        assertTrue(DeleteAccountGuard.needsReauth(null, now))
    }

    private companion object {
        const val english = true
    }
}