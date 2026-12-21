package com.example.gymtracker.data

import kotlinx.coroutines.withTimeoutOrNull

/**
 * Observable-ish state for one sync operation. Plain fields so it can be
 * driven from tests; the UI reads it and clears the spinner through
 * [runSync]'s `finally`, so a timeout, a failure or an offline throw can
 * never leave isSyncing stuck on true.
 */
class SyncState {
    var isSyncing: Boolean = false
        private set
    var lastSyncMillis: Long = 0L
        private set
    var message: String? = null
        private set
    var error: String? = null
        private set

    internal fun begin() {
        isSyncing = true
        message = null
        error = null
    }

    internal fun success(millis: Long) {
        isSyncing = false
        lastSyncMillis = millis
        message = "Sincronización completada."
        error = null
    }

    internal fun fail(text: String) {
        isSyncing = false
        error = text
    }

    internal fun finish() {
        isSyncing = false
    }

    fun reset() {
        isSyncing = false
        message = null
        error = null
    }
}

data class SyncResult<T>(
    val value: T? = null,
    val error: String? = null,
    val timedOut: Boolean = false,
    val isSyncing: Boolean = false
) {
    val ok: Boolean get() = error == null && !timedOut && value != null
}

/**
 * Runs [block] with an explicit timeout and guarantees that [state] leaves
 * with isSyncing == false and either a message or a human readable error.
 * A null result from the block counts as a timeout, so callers must not
 * return null for a legitimate success.
 */
suspend fun <T> runSync(
    state: SyncState,
    timeoutMs: Long = 45_000L,
    block: suspend () -> T,
    onTimeout: () -> String = { "La sincronización tardó demasiado. Revisa tu conexión e inténtalo de nuevo." },
    onError: (Throwable) -> String = { it.message ?: "No se pudo sincronizar." }
): SyncResult<T> {
    state.begin()
    return try {
        val value = withTimeoutOrNull(timeoutMs) { block() }
        if (value == null) {
            state.fail(onTimeout())
            SyncResult(error = state.error, timedOut = true, isSyncing = false)
        } else {
            state.success(System.currentTimeMillis())
            SyncResult(value = value, isSyncing = false)
        }
    } catch (e: Exception) {
        state.fail(onError(e))
        SyncResult(error = state.error, isSyncing = false)
    } finally {
        state.finish()
    }
}