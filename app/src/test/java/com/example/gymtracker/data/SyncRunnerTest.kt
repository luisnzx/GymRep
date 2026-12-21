package com.example.gymtracker.data

import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncRunnerTest {

    @Test
    fun `success clears isSyncing and stores timestamp`() = runBlocking {
        val state = SyncState()
        val result = runSync(state, 5_000L, block = { 42 })

        assertTrue(result.ok)
        assertEquals(42, result.value as Int)
        assertFalse(state.isSyncing)
        assertTrue(state.lastSyncMillis > 0L)
        assertNull(state.error)
        assertNotNull(state.message)
    }

    @Test
    fun `failure clears isSyncing and exposes message`() = runBlocking {
        val state = SyncState()
        val result = runSync(state, 5_000L, block = { throw IllegalStateException("boom") })

        assertFalse(result.ok)
        assertFalse(state.isSyncing)
        assertEquals("boom", result.error)
        assertEquals("boom", state.error)
    }

    @Test
    fun `timeout clears isSyncing and flags timedOut`() = runBlocking {
        val state = SyncState()
        val result = runSync(state, 100L, block = { delay(Long.MAX_VALUE / 4) })

        assertTrue(result.timedOut)
        assertFalse(result.ok)
        assertFalse(state.isSyncing)
        assertNotNull(result.error)
        assertNotNull(state.error)
    }

    @Test
    fun `offline style exception still resets isSyncing`() = runBlocking {
        val state = SyncState()
        val result = runSync(
            state,
            5_000L,
            block = { throw java.net.UnknownHostException("no route to host") },
            onError = { "Pendiente de red (guardado en local)" }
        )

        assertFalse(state.isSyncing)
        assertEquals("Pendiente de red (guardado en local)", result.error)
        assertFalse(result.ok)
    }

    @Test
    fun `late completion after timeout does not leave spinner on`() = runBlocking {
        val state = SyncState()
        val deferred = this.async {
            delay(2_000L)
            "late"
        }
        val result = runSync(state, 100L, block = { deferred.await() })

        assertFalse(state.isSyncing)
        assertTrue(result.timedOut)
        deferred.cancel()
    }

    private suspend fun delay_forever() {
        try {
            delay(Long.MAX_VALUE / 4)
        } catch (e: TimeoutCancellationException) {
            throw e
        }
    }
}