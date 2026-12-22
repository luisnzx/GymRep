package com.example.gymtracker.data

import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins the contract the sync UI depends on: a failure must keep the Firestore
 * error code and the original message, and a skipped sync must never be
 * reported (or timestamped) as a success.
 */
class SyncErrorTest {

    private fun failing(code: String, message: String): Throwable =
        Exception("FirestoreFirestoreException($code): $message")

    @Test
    fun permissionDeniedKeepsCodeAndMessage() {
        val text = describeSyncError("PERMISSION_DENIED", "Missing permissions")
        assertTrue(text.contains("PERMISSION_DENIED"))
        assertTrue(text.contains("Missing permissions"))
    }

    @Test
    fun unavailableKeepsCodeAndMessage() {
        val text = describeSyncError("UNAVAILABLE", "connection timed out")
        assertTrue(text.contains("UNAVAILABLE"))
        assertTrue(text.contains("connection timed out"))
    }

    @Test
    fun unauthenticatedFailedPreconditionAndInvalidArgumentKeepCode() {
        for (code in listOf("UNAUTHENTICATED", "FAILED_PRECONDITION", "INVALID_ARGUMENT")) {
            val text = describeSyncError(code, "detail-$code")
            assertTrue("missing code for $code: $text", text.contains(code))
            assertTrue("missing message for $code: $text", text.contains("detail-$code"))
        }
    }

    @Test
    fun missingMessageStillKeepsCode() {
        val text = describeSyncError("PERMISSION_DENIED", null)
        assertTrue(text.contains("PERMISSION_DENIED"))
        assertTrue(text.contains("sin detalle"))
    }

    @Test
    fun runSyncFailureIsExposedWithCodeAndMessageAndClearsSpinner() = runBlocking {
        val state = SyncState()
        val failing: suspend () -> Unit = {
            throw failing("PERMISSION_DENIED", "rules rejected write")
        }
        val result = runSync<Unit>(state, 5_000L, failing)
        assertFalse("failure must not be ok", result.ok)
        assertNotNull(state.error)
        assertTrue(state.error!!.contains("PERMISSION_DENIED"))
        assertTrue(state.error!!.contains("rules rejected write"))
        assertFalse("spinner must clear", state.isSyncing)
        assertEquals(0L, state.lastSyncMillis)
    }

    @Test
    fun runSyncSuccessStampsTimeAndClearsError() = runBlocking {
        val state = SyncState()
        val failingAgain: suspend () -> Unit = {
            throw failing("UNAVAILABLE", "stale failure")
        }
        runSync<Unit>(state, 5_000L, failingAgain)
        assertNotNull("precondition: previous failure stored", state.error)
        val result = runSync<Int>(state, 5_000L, block = { 42 })
        assertTrue(result.ok)
        assertEquals(42, result.value)
        assertNotNull(state.lastSyncMillis)
        assertFalse(state.isSyncing)
        assertEquals(null, state.error)
        assertEquals("Sincronización completada.", state.message)
    }

    @Test
    fun runSyncTimeoutIsReportedAndClearsSpinner() = runBlocking {
        val state = SyncState()
        val hanging: suspend () -> String = {
            kotlinx.coroutines.delay(1_000L)
            "never"
        }
        val result = runSync<String>(state, 100L, hanging)
        assertFalse(result.ok)
        assertTrue(result.timedOut)
        assertNotNull(state.error)
        assertTrue(state.error!!.contains("tardó demasiado"))
        assertFalse(state.isSyncing)
    }

    @Test
    fun skippedSyncIsNotASuccess() {
        assertFalse(SyncManager.Result(skipped = true).ok)
        assertTrue(SyncManager.Result().ok)
        assertFalse(SyncManager.Result(error = "boom").ok)
    }
}