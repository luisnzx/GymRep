package com.example.gymtracker.ui

import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.UserEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Full JSON backup/restore: profile, machines and sets. Health fields are only
 * written with consent and only restored when the current account also has
 * consent, so restoring a file never silently re-consents a user.
 */
object BackupJson {
    const val MIME = "application/json"
    const val VERSION = 1

    data class ImportResult(
        val addedSets: Int,
        val addedMachines: Int,
        val profileUpdated: Boolean,
        val healthRestored: Boolean,
        val skippedHealth: Boolean
    )

    fun document(user: UserEntity, machines: List<MachineEntity>, sets: List<WorkoutSetEntity>): String {
        val root = JSONObject()
        root.put("version", VERSION)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("user", userJson(user, includeHealth = user.healthConsentAt > 0L))

        val machinesArray = JSONArray()
        machines.forEach { machine ->
            machinesArray.put(JSONObject().apply {
                put("name", machine.name)
                put("category", machine.category)
                put("iconName", machine.iconName)
                put("maxWeightCapacityKg", machine.maxWeightCapacityKg)
                put("sortOrder", machine.sortOrder)
                put("muscleGroups", JSONArray(machine.muscleGroups))
            })
        }
        root.put("machines", machinesArray)

        val setsArray = JSONArray()
        sets.sortedBy { it.date }.forEach { set ->
            val machine = machines.firstOrNull { it.id == set.machineId }
            setsArray.put(JSONObject().apply {
                put("syncId", set.syncId)
                put("machineId", set.machineId)
                put("machineName", machine?.name ?: "Ejercicio")
                put("weightKg", set.weightKg)
                put("reps", set.reps ?: JSONObject.NULL)
                put("setsCompleted", set.setsCompleted)
                put("repsPerSetCsv", set.repsPerSetCsv)
                put("date", set.date)
                put("roundNumber", set.roundNumber)
                put("isPersonalRecord", set.isPersonalRecord)
            })
        }
        root.put("sets", setsArray)
        return root.toString()
    }

    private fun userJson(user: UserEntity, includeHealth: Boolean): JSONObject = JSONObject().apply {
        put("name", user.name)
        put("email", user.email)
        put("provider", user.provider)
        put("phone", user.phone ?: JSONObject.NULL)
        put("fitnessGoal", user.fitnessGoal ?: JSONObject.NULL)
        put("experienceLevel", user.experienceLevel ?: JSONObject.NULL)
        put("daysPerWeek", user.daysPerWeek)
        put("sessionMinutes", user.sessionMinutes)
        put("avatarUrl", user.avatarUrl ?: JSONObject.NULL)
        put("useRoundsSystem", user.useRoundsSystem)
        if (includeHealth) {
            put("heightCm", user.heightCm ?: JSONObject.NULL)
            put("weightKg", user.weightKg ?: JSONObject.NULL)
            put("age", user.age ?: JSONObject.NULL)
            put("sex", user.sex ?: JSONObject.NULL)
            put("activityLevel", user.activityLevel ?: JSONObject.NULL)
            put("healthConsentAt", user.healthConsentAt)
        }
    }

    private fun JSONObject.stringOr(key: String, fallback: String?): String? {
        if (!has(key) || isNull(key)) return fallback
        return optString(key)
    }

    private fun JSONObject.longOr(key: String, fallback: Long): Long {
        if (!has(key) || isNull(key)) return fallback
        return optLong(key, fallback)
    }

    private fun JSONObject.intOr(key: String, fallback: Int): Int {
        if (!has(key) || isNull(key)) return fallback
        return optInt(key, fallback)
    }

    suspend fun import(
        text: String,
        database: GymTrackerDatabase,
        current: UserEntity
    ): ImportResult {
        val root = JSONObject(text)
        if (root.optInt("version") != VERSION) {
            throw IllegalArgumentException("Versión de copia no compatible")
        }

        val userDao = database.userDao()
        val machineDao = database.machineDao()
        val setDao = database.workoutSetDao()

        val machinesJson = root.optJSONArray("machines") ?: JSONArray()
        val existingByName = machineDao.getAllMachinesAsync().associateBy { it.name }
        val machineIds = mutableMapOf<String, Long>()
        var addedMachines = 0

        for (index in 0 until machinesJson.length()) {
            val item = machinesJson.getJSONObject(index)
            val name = item.optString("name")
            if (name.isBlank()) continue
            val existing = existingByName[name]
            if (existing != null) {
                machineIds[name] = existing.id
                continue
            }
            val muscles = item.optJSONArray("muscleGroups")
                ?.let { array -> (0 until array.length()).map { array.getString(it) } }
                .orEmpty()
            val id = machineDao.insertMachine(
                MachineEntity(
                    name = name,
                    category = item.optString("category", "Otro"),
                    iconName = item.optString("iconName", ""),
                    maxWeightCapacityKg = item.optInt("maxWeightCapacityKg", 500),
                    sortOrder = item.optInt("sortOrder", 999),
                    muscleGroups = muscles
                )
            )
            machineIds[name] = id
            addedMachines++
        }

        val setsJson = root.optJSONArray("sets") ?: JSONArray()
        val existingSets = setDao.getAllWorkoutSetsForUser(current.id)
        val seen = existingSets
            .map { it.date to it.machineId to it.weightKg to it.repsPerSetCsv }
            .toHashSet()
        val syncIds = existingSets.mapNotNull { sync -> sync.syncId.takeIf { it.isBlank().not() } }.toHashSet()
        var addedSets = 0

        for (index in 0 until setsJson.length()) {
            val item = setsJson.getJSONObject(index)
            val machineName = item.optString("machineName")
            val machineId = machineIds[machineName] ?: continue
            val date = item.longOr("date", 0L)
            val weight = item.intOr("weightKg", 0)
            val repsPerSet = item.optString("repsPerSetCsv", "")
            val syncId = item.optString("syncId", "")
            val key = date to machineId to weight to repsPerSet
            if (key in seen) continue
            if (syncId.isNotBlank() && syncId in syncIds) continue

            val reps = if (item.has("reps") && !item.isNull("reps")) item.optInt("reps", 0) else null
            setDao.insertWorkoutSet(
                WorkoutSetEntity(
                    userId = current.id,
                    machineId = machineId,
                    weightKg = weight,
                    reps = reps?.takeIf { it > 0 },
                    setsCompleted = item.intOr("setsCompleted", 1).coerceAtLeast(1),
                    repsPerSetCsv = repsPerSet,
                    date = date,
                    isPersonalRecord = item.optBoolean("isPersonalRecord", false),
                    roundNumber = item.intOr("roundNumber", 1),
                    syncId = syncId.ifBlank { UUID.randomUUID().toString() }
                )
            )
            seen.add(key)
            if (syncId.isNotBlank()) syncIds.add(syncId)
            addedSets++
        }

        val userJson = root.optJSONObject("user")
        var profileUpdated = false
        var healthRestored = false
        var skippedHealth = false

        if (userJson != null) {
            val backupConsent = userJson.longOr("healthConsentAt", 0L)
            val restoreHealth = backupConsent > 0L && current.healthConsentAt > 0L
            if (backupConsent > 0L && current.healthConsentAt == 0L) skippedHealth = true

            val updated = current.copy(
                name = userJson.stringOr("name", current.name)?.ifBlank { current.name } ?: current.name,
                phone = userJson.stringOr("phone", current.phone),
                heightCm = if (restoreHealth) userJson.intOr("heightCm", current.heightCm ?: -1).takeIf { it >= 0 } else current.heightCm,
                weightKg = if (restoreHealth) {
                    val raw = if (userJson.has("weightKg") && !userJson.isNull("weightKg")) userJson.optDouble("weightKg") else null
                    raw
                } else current.weightKg,
                age = if (restoreHealth) {
                    val raw = if (userJson.has("age") && !userJson.isNull("age")) userJson.optInt("age", -1) else -1
                    raw.takeIf { it >= 0 }
                } else current.age,
                sex = if (restoreHealth) userJson.stringOr("sex", current.sex) else current.sex,
                activityLevel = if (restoreHealth) userJson.stringOr("activityLevel", current.activityLevel) else current.activityLevel,
                fitnessGoal = userJson.stringOr("fitnessGoal", current.fitnessGoal) ?: current.fitnessGoal,
                experienceLevel = userJson.stringOr("experienceLevel", current.experienceLevel) ?: current.experienceLevel,
                daysPerWeek = userJson.intOr("daysPerWeek", current.daysPerWeek),
                sessionMinutes = userJson.intOr("sessionMinutes", current.sessionMinutes),
                avatarUrl = userJson.stringOr("avatarUrl", current.avatarUrl) ?: current.avatarUrl,
                useRoundsSystem = if (userJson.has("useRoundsSystem") && !userJson.isNull("useRoundsSystem")) {
                    userJson.optBoolean("useRoundsSystem", current.useRoundsSystem)
                } else current.useRoundsSystem,
                healthConsentAt = if (restoreHealth) backupConsent else current.healthConsentAt
            )
            userDao.updateUser(updated)
            profileUpdated = true
            healthRestored = restoreHealth
        }

        return ImportResult(
            addedSets = addedSets,
            addedMachines = addedMachines,
            profileUpdated = profileUpdated,
            healthRestored = healthRestored,
            skippedHealth = skippedHealth
        )
    }
}
