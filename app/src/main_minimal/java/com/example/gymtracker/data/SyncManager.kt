package com.example.gymtracker.data

import android.content.SharedPreferences
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.UserEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FieldValue
import android.util.Log
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.util.UUID

/**
 * Syncs the local Room database to Firestore for Google signed-in users.
 *
 * Design:
 * - Workout sets are append-only. Every set gets a stable syncId used as the
 *   Firestore document id, so the same set is written exactly once and a
 *   retried write is idempotent.
 * - Each document stores the machine name/category, not just the local machine
 *   id, so a second device can create the machine before inserting the set.
 * - Pulls are incremental with a 24h overlap (duplicates are filtered by
 *   syncId) and full when there is no watermark or the last sync is old.
 * - Profile fields are last-write-wins based on a server-side updatedAt
 *   timestamp. Edits made locally are not overwritten while the profile is dirty.
 */
/**
 * Human readable error that always carries the Firestore error code and the
 * original message, so a failure can be diagnosed from the UI or logcat.
 */
/**
 * Human readable error that always carries the Firestore error code and the
 * original message, so a failure can be diagnosed from the UI or logcat.
 *
 * Pure function (no Android/Firebase state) so it can be unit tested.
 */
internal fun describeSyncError(code: String, message: String?): String {
    val detail = message?.takeIf { it.isNotBlank() }?.take(160) ?: "sin detalle"
    return when (code) {
        "PERMISSION_DENIED" ->
            "Error de permisos en Firestore (PERMISSION_DENIED): las reglas de seguridad rechazaron la escritura. Revisa que firestore.rules esté desplegado y que el perfil coincida con la autenticación. ($detail)"
        "UNAVAILABLE" ->
            "Sin conexión con Firestore (UNAVAILABLE). Revisa tu internet e inténtalo otra vez. ($detail)"
        "UNAUTHENTICATED" ->
            "La sesión de Firebase expiró o no es válida (UNAUTHENTICATED). Cierra sesión y vuelve a iniciarla. ($detail)"
        "FAILED_PRECONDITION" ->
            "Firestore rechazó la operación por un estado previo (FAILED_PRECONDITION). ($detail)"
        "INVALID_ARGUMENT" ->
            "Firestore rechazó los datos del documento (INVALID_ARGUMENT). ($detail)"
        else ->
            "Error de Firestore ($code): $detail"
    }
}

class SyncManager(
    private val database: GymTrackerDatabase,
    private val prefs: SharedPreferences
) {
    private val db = FirebaseFirestore.getInstance()
    private val setDao = database.workoutSetDao()
    private val machineDao = database.machineDao()
    private val userDao = database.userDao()

    companion object {
        private val TAG = "SyncManager"
        private const val KEY_LAST_PULL = "sync_last_pull"
        private const val KEY_LAST_PUSH = "sync_last_push"
        private const val KEY_LAST_OK = "sync_last_ok"
        private const val KEY_ERROR = "sync_error"
        private const val KEY_PROFILE_AT = "sync_profile_at"
        private const val KEY_PROFILE_DIRTY = "sync_profile_dirty"
        private const val FULL_SYNC_MS = 30L * 24 * 60 * 60 * 1000
        private const val OVERLAP_MS = 24L * 60 * 60 * 1000
        private const val BATCH_SIZE = 400
        private const val OPERATION_TIMEOUT_MS = 20_000L
    }

    data class Result(
        val skipped: Boolean = false,
        val pulledSets: Int = 0,
        val pushedSets: Int = 0,
        val profileUpdated: Boolean = false,
        val error: String? = null,
                val warning: String? = null,
                val requiresReauth: Boolean = false
            ) {
        // A skipped sync is NOT a success: there was no Firebase session, so
        // nothing was written and no timestamp may be stamped.
        val ok: Boolean get() = !skipped && error == null
    }

    fun isAvailable(): Boolean = FirebaseAuth.getInstance().currentUser != null

    /** True once this device has pulled the cloud profile at least once. */
    fun hasSyncedProfile(): Boolean = prefs.getLong(KEY_PROFILE_AT, 0L) > 0L

    fun lastSyncMillis(): Long = prefs.getLong(KEY_LAST_OK, 0L)

    fun lastError(): String? = prefs.getString(KEY_ERROR, null)

    /**
     * Full bidirectional sync. includeProfile=false is used on app start so
     * editing a profile locally can never be reverted by a stale pull.
     */
    suspend fun syncAll(userId: Long, includeProfile: Boolean): Result {
    val uid = currentUid() ?: return Result(skipped = true)
    return try {
        val pulled = withTimeout(OPERATION_TIMEOUT_MS) { pullSets(uid, userId) }
        var profileUpdated = false
        if (includeProfile) {
            profileUpdated = withTimeout(OPERATION_TIMEOUT_MS) { pullProfile(uid, userId) }
            withTimeout(OPERATION_TIMEOUT_MS) { pushProfile(uid, userId) }
        }
        val pushed = withTimeout(OPERATION_TIMEOUT_MS) { pushSets(uid, userId) }
        prefs.edit()
            .putLong(KEY_LAST_OK, System.currentTimeMillis())
            .remove(KEY_ERROR)
            .apply()
        Result(pulledSets = pulled, pushedSets = pushed, profileUpdated = profileUpdated)
    } catch (e: TimeoutCancellationException) {
        val message = "La sincronización tardó demasiado. Revisa tu conexión e inténtalo de nuevo."
        prefs.edit().putString(KEY_ERROR, message).apply()
        Result(error = message)
    } catch (e: Exception) {
        val message = errorText(e)
        prefs.edit().putString(KEY_ERROR, message).apply()
        Result(error = message)
    }
}

    /** Push only, used after logging a set so the rest of the UI stays instant. */
    suspend fun pushPendingSets(userId: Long): Result {
    val uid = currentUid() ?: return Result(skipped = true)
    return try {
        val pushed = withTimeout(OPERATION_TIMEOUT_MS) { pushSets(uid, userId) }
        prefs.edit()
            .putLong(KEY_LAST_OK, System.currentTimeMillis())
            .remove(KEY_ERROR)
            .apply()
        Result(pushedSets = pushed)
    } catch (e: TimeoutCancellationException) {
        val message = "La sincronización tardó demasiado. Revisa tu conexión e inténtalo de nuevo."
        prefs.edit().putString(KEY_ERROR, message).apply()
        Result(error = message)
    } catch (e: Exception) {
        val message = errorText(e)
        prefs.edit().putString(KEY_ERROR, message).apply()
        Result(error = message)
    }
}

    suspend fun pushProfile(userId: Long): Result {
        val uid = currentUid() ?: return Result(skipped = true)
        return try {
            withTimeout(OPERATION_TIMEOUT_MS) { pushProfile(uid, userId) }
            prefs.edit()
                .putLong(KEY_LAST_OK, System.currentTimeMillis())
                .remove(KEY_ERROR)
                .apply()
            Result()
        } catch (e: TimeoutCancellationException) {
            val message = "La sincronización tardó demasiado. Revisa tu conexión e inténtalo de nuevo."
            prefs.edit().putString(KEY_ERROR, message).apply()
            Result(error = message)
        } catch (e: Exception) {
            val message = errorText(e)
            prefs.edit().putString(KEY_ERROR, message).apply()
            Result(error = message)
        }
    }

        /** Push custom routines so a new/edited routine reaches other devices. */
    suspend fun syncRoutines(userId: Long, routines: List<Pair<String, List<String>>>): Result {
        val uid = currentUid() ?: return Result(skipped = true)
        return try {
            if (routines.isNotEmpty()) {
                val collection = db.collection("users").document(uid).collection("routines")
                val batch = db.batch()
                routines.forEach { (name, exercises) ->
                    val id = UUID.nameUUIDFromBytes(name.toByteArray()).toString()
                    val data = HashMap<String, Any>()
                    data["name"] = name
                    data["exercises"] = exercises
                    data["updatedAt"] = System.currentTimeMillis()
                    batch.set(collection.document(id), data)
                }
                withTimeout(OPERATION_TIMEOUT_MS) { batch.commit().await() }
            }
            prefs.edit()
                .putLong(KEY_LAST_OK, System.currentTimeMillis())
                .remove(KEY_ERROR)
                .apply()
            Result()
        } catch (e: TimeoutCancellationException) {
            val message = "La sincronización de rutinas tardó demasiado."
            prefs.edit().putString(KEY_ERROR, message).apply()
            Result(error = message)
        } catch (e: Exception) {
            val message = errorText(e)
            prefs.edit().putString(KEY_ERROR, message).apply()
            Result(error = message)
        }
    }

    private suspend fun pullSets(uid: String, userId: Long): Int {
        val lastPull = prefs.getLong(KEY_LAST_PULL, 0L)
        val full = lastPull == 0L || System.currentTimeMillis() - lastPull > FULL_SYNC_MS
        val start = if (full) 0L else lastPull - OVERLAP_MS

        val snapshot = db.collection("users").document(uid).collection("sets")
            .whereGreaterThanOrEqualTo("date", start)
            .get()
            .await()

        var inserted = 0
        for (doc in snapshot.documents) {
            val syncId = doc.getString("syncId") ?: doc.id
            if (syncId.isBlank()) continue
            if (setDao.getSetBySyncId(userId, syncId) != null) continue

            val machineName = doc.getString("machineName") ?: continue
            val weight = doc.getLong("weightKg")?.toInt() ?: continue
            val existingMachine = machineDao.getMachineByName(machineName)
            val machineId = if (existingMachine != null) {
                existingMachine.id
            } else {
                machineDao.insertMachine(
                    MachineEntity(
                        name = machineName,
                        category = doc.getString("machineCategory") ?: "Otro",
                        iconName = doc.getString("machineIcon") ?: "",
                        sortOrder = 999
                    )
                )
            }

            setDao.insertWorkoutSet(
                WorkoutSetEntity(
                    userId = userId,
                    machineId = machineId,
                    weightKg = weight,
                    reps = doc.getLong("reps")?.toInt(),
                    setsCompleted = (doc.getLong("setsCompleted") ?: 1L).toInt(),
                    repsPerSetCsv = doc.getString("repsPerSetCsv") ?: "",
                    date = doc.getLong("date") ?: 0L,
                    isPersonalRecord = doc.getBoolean("isPersonalRecord") ?: false,
                    roundNumber = (doc.getLong("roundNumber") ?: 1L).toInt(),
                    syncId = syncId
                )
            )
            inserted++
        }

        prefs.edit().putLong(KEY_LAST_PULL, maxOf(lastPull, System.currentTimeMillis())).apply()
        return inserted
    }

    private suspend fun pushSets(uid: String, userId: Long): Int {
        assignMissingSyncIds(userId)

        val lastPush = prefs.getLong(KEY_LAST_PUSH, 0L)
        val full = lastPush == 0L || System.currentTimeMillis() - lastPush > FULL_SYNC_MS
        val start = if (full) 0L else lastPush - OVERLAP_MS

        val pending = setDao.getAllWorkoutSetsForUserAll(userId)
            .filter { it.syncId.isNotEmpty() && it.date >= start }
            .sortedBy { it.date }

        if (pending.isEmpty()) {
            prefs.edit().putLong(KEY_LAST_PUSH, maxOf(lastPush, System.currentTimeMillis())).apply()
            return 0
        }

        val ref = db.collection("users").document(uid).collection("sets")
        var written = 0
        var offset = 0
        while (offset < pending.size) {
            val chunk = pending.subList(offset, minOf(offset + BATCH_SIZE, pending.size))
            val batch = db.batch()
            for (set in chunk) {
                val machine = machineDao.getMachineById(set.machineId)
                val data = HashMap<String, Any>()
                data["syncId"] = set.syncId
                data["machineName"] = machine?.name ?: "Ejercicio ${set.machineId}"
                data["machineCategory"] = machine?.category ?: "Otro"
                data["machineIcon"] = machine?.iconName ?: ""
                data["weightKg"] = set.weightKg.toLong()
                set.reps?.let { data["reps"] = it.toLong() }
                data["setsCompleted"] = set.setsCompleted.toLong()
                data["repsPerSetCsv"] = set.repsPerSetCsv
                data["date"] = set.date
                data["roundNumber"] = set.roundNumber.toLong()
                data["isPersonalRecord"] = set.isPersonalRecord
                data["updatedAt"] = System.currentTimeMillis()
                batch.set(ref.document(set.syncId), data)
            }
            batch.commit().await()
            written += chunk.size
            offset += chunk.size
        }

        prefs.edit().putLong(KEY_LAST_PUSH, maxOf(lastPush, pending.last().date)).apply()
        return written
    }

    private suspend fun assignMissingSyncIds(userId: Long) {
        val legacy = setDao.getAllWorkoutSetsForUserAll(userId).filter { it.syncId.isBlank() }
        if (legacy.isEmpty()) return
        for (set in legacy) {
            setDao.updateWorkoutSet(set.copy(syncId = UUID.randomUUID().toString()))
        }
    }

    private suspend fun pullProfile(uid: String, userId: Long): Boolean {
        if (prefs.getBoolean(KEY_PROFILE_DIRTY, false)) return false
        val snapshot = db.collection("users").document(uid).get().await()
        if (!snapshot.exists()) return false

        val serverAt = snapshot.getLong("updatedAt") ?: 0L
        if (serverAt <= prefs.getLong(KEY_PROFILE_AT, 0L)) return false

        val local = userDao.getUserById(userId) ?: return false
        val serverConsent = snapshot.getLong("healthConsentAt") ?: 0L
        val consent = if (serverConsent > 0) serverConsent else 0L
        val updated = local.copy(
            name = snapshot.getString("name") ?: local.name,
            phone = snapshot.getString("phone") ?: local.phone,
            heightCm = if (consent > 0) snapshot.getLong("heightCm")?.toInt() else null,
            weightKg = if (consent > 0) snapshot.getDouble("weightKg") else null,
            age = if (consent > 0) snapshot.getLong("age")?.toInt() else null,
            sex = if (consent > 0) snapshot.getString("sex") ?: local.sex else null,
            activityLevel = if (consent > 0) snapshot.getString("activityLevel") ?: local.activityLevel else null,
            healthConsentAt = consent,
            fitnessGoal = snapshot.getString("fitnessGoal") ?: local.fitnessGoal,
            avatarUrl = snapshot.getString("avatarUrl") ?: local.avatarUrl,
            useRoundsSystem = snapshot.getBoolean("useRoundsSystem") ?: local.useRoundsSystem,
            experienceLevel = snapshot.getString("experienceLevel") ?: local.experienceLevel,
            daysPerWeek = snapshot.getLong("daysPerWeek")?.toInt() ?: local.daysPerWeek,
            sessionMinutes = snapshot.getLong("sessionMinutes")?.toInt() ?: local.sessionMinutes,
            onboardingCompleted = snapshot.getBoolean("onboardingCompleted") ?: local.onboardingCompleted
        )
        userDao.updateUser(updated)
        prefs.edit().putLong(KEY_PROFILE_AT, serverAt).apply()
        return true
    }

    private suspend fun pushProfile(uid: String, userId: Long) {
        val user = userDao.getUserById(userId) ?: return
        val data = HashMap<String, Any>()
        data["name"] = user.name
        data["email"] = user.email
        data["provider"] = user.provider
        data["phone"] = user.phone ?: ""
        data["fitnessGoal"] = user.fitnessGoal ?: ""
        data["experienceLevel"] = user.experienceLevel ?: ""
        data["daysPerWeek"] = user.daysPerWeek
        data["sessionMinutes"] = user.sessionMinutes
        data["avatarUrl"] = user.avatarUrl ?: ""
        data["useRoundsSystem"] = user.useRoundsSystem
        data["onboardingCompleted"] = user.onboardingCompleted
        if (user.age != null && user.age < 16) {
            // The app is 16+: never publish or keep under-age health data.
            data["healthConsentAt"] = 0L
            data["heightCm"] = FieldValue.delete()
            data["weightKg"] = FieldValue.delete()
            data["age"] = FieldValue.delete()
            data["sex"] = FieldValue.delete()
            data["activityLevel"] = FieldValue.delete()
        } else if (user.healthConsentAt > 0) {
            data["healthConsentAt"] = user.healthConsentAt
            user.heightCm?.let { data["heightCm"] = it.toLong() }
            user.weightKg?.let { data["weightKg"] = it }
            user.age?.let { data["age"] = it.toLong() }
            data["sex"] = user.sex ?: ""
            data["activityLevel"] = user.activityLevel ?: ""
        } else {
            // No consent: never publish health data and remove older values.
            data["healthConsentAt"] = 0L
            data["heightCm"] = FieldValue.delete()
            data["weightKg"] = FieldValue.delete()
            data["age"] = FieldValue.delete()
            data["sex"] = FieldValue.delete()
            data["activityLevel"] = FieldValue.delete()
        }
        data["updatedAt"] = System.currentTimeMillis()

        try {
            db.collection("users").document(uid).set(data, SetOptions.merge()).await()
        } catch (e: FirebaseFirestoreException) {
            if (e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
            // A document left over from an older build can carry keys outside
            // the current rules allowlist; merge-then-validate would reject
            // every later update with PERMISSION_DENIED. The payload contains
            // exactly the allowlisted fields, so one full replace is safe and
            // idempotent, and the original error is still reported if it fails.
            Log.w(TAG, "Profile merge rejected (PERMISSION_DENIED); retrying as replace", e)
            db.collection("users").document(uid).set(data).await()
        }
        prefs.edit()
            .putLong(KEY_PROFILE_AT, System.currentTimeMillis())
            .putBoolean(KEY_PROFILE_DIRTY, false)
            .apply()
    }

    suspend fun deleteAccount(user: UserEntity): Result {
                val uid = currentUid()
                            val english = prefs.getString("app_language", "es") == "en"
                            return try {
                                // Email/password accounts are local-only: there is no Firebase
                                // Auth user or cloud profile, so only local data is removed.
                                if (user.provider != "google") {
                                    database.workoutSetDao().deleteWorkoutSetsForUser(user.id)
                                    database.usageLogDao().deleteUsageLogsForUser(user.id)
                                    database.userDao().deleteUserById(user.id)
                                    prefs.edit()
                                        .remove(KEY_LAST_PULL)
                                        .remove(KEY_LAST_PUSH)
                                        .remove(KEY_LAST_OK)
                                        .remove(KEY_ERROR)
                                        .remove(KEY_PROFILE_AT)
                                        .remove(KEY_PROFILE_DIRTY)
                                        .apply()
                                    return Result()
                                }
                                val authUser = FirebaseAuth.getInstance().currentUser
                    if (authUser == null || authUser.uid != uid) {
                        return Result(
                            requiresReauth = true,
                            error = DeleteAccountGuard.message(english)
                        )
                    }
                    // Check recency before touching Firestore or local data. A stale
                    // session must not reach currentUser.delete() or Firestore writes.
                    if (DeleteAccountGuard.needsReauth(
                            authUser.metadata?.lastSignInTimestamp,
                            System.currentTimeMillis()
                        )
                    ) {
                        return Result(
                            requiresReauth = true,
                            error = DeleteAccountGuard.message(english)
                        )
                    }
                    // Delete Firestore first while request.auth.uid is still valid.
                    deleteSets(uid)
                    deleteRoutines(uid)
                    db.collection("users").document(uid).delete().await()
                    // Then close Auth. If this unexpectedly reports a stale login,
                    // Firestore is already gone but the user must reauthenticate;
                    // the recency check above is the normal guard for this case.
                    try {
                        authUser.delete().await()
                    } catch (e: FirebaseAuthRecentLoginRequiredException) {
                        return Result(
                            requiresReauth = true,
                            error = DeleteAccountGuard.message(english)
                        )
                    } catch (e: Exception) {
                        return Result(error = errorText(e))
                    }
                    database.workoutSetDao().deleteWorkoutSetsForUser(user.id)
                    database.usageLogDao().deleteUsageLogsForUser(user.id)
                    database.userDao().deleteUserById(user.id)
                    prefs.edit()
                        .remove(KEY_LAST_PULL)
                        .remove(KEY_LAST_PUSH)
                        .remove(KEY_LAST_OK)
                        .remove(KEY_ERROR)
                        .remove(KEY_PROFILE_AT)
                        .remove(KEY_PROFILE_DIRTY)
                        .apply()
                    Result()
                } catch (e: Exception) {
                    Result(error = errorText(e))
                }
            }

    private suspend fun deleteSets(uid: String) {
            val collection = db.collection("users").document(uid).collection("sets")
            while (true) {
                val batch = db.batch()
                var deleted = 0
                val snapshot = collection.limit(400).get().await()
                for (doc in snapshot.documents) {
                    batch.delete(doc.reference)
                    deleted++
                }
                if (deleted > 0) batch.commit().await()
                if (deleted < 400) break
            }
        }

        private suspend fun deleteRoutines(uid: String) {
            val collection = db.collection("users").document(uid).collection("routines")
            while (true) {
                val batch = db.batch()
                var deleted = 0
                val snapshot = collection.limit(400).get().await()
                for (doc in snapshot.documents) {
                    batch.delete(doc.reference)
                    deleted++
                }
                if (deleted > 0) batch.commit().await()
                if (deleted < 400) break
            }
        }

    private fun currentUid(): String? = FirebaseAuth.getInstance().currentUser?.uid

    private fun errorText(e: Exception): String {
        return when (e) {
            is FirebaseFirestoreException -> describeSyncError(e.code.name, e.message)
            else -> {
                val message = e.message?.takeIf { it.length < 160 } ?: "No se pudo sincronizar."
                "Error de sincronización (${e.javaClass.simpleName}): $message"
            }
        }
    }
}