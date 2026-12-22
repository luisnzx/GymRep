package com.example.gymtracker.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

// ==================== USER ENTITY ====================
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    
    val email: String, // Using email as unique identifier for login
    val name: String,
    val phone: String?,
    
    // Health metrics
    val heightCm: Int? = null,
    val weightKg: Double? = null,
    val age: Int? = null,
    val sex: String? = null, // male | female | other
    val activityLevel: String? = null, // sedentary | light | moderate | active
    val healthConsentAt: Long = 0L,
    
    // Goals and preferences
    val fitnessGoal: String? = "Build muscle", // Build muscle, lose fat, maintain, endurance
    val avatarUrl: String?, // Coil ImageLoader supports this

    // Onboarding / plan
    val onboardingCompleted: Boolean = false,
    val experienceLevel: String? = null, // beginner | intermediate | advanced
    val daysPerWeek: Int = 3,
    val sessionMinutes: Int = 60,

    // Auth / account
    val passwordHash: String = "",
    val provider: String = "email", // email or google
    val googleId: String? = null,
    val firebaseUid: String? = null,
    val createdAt: Long = 0L,

    // User settings
    val useRoundsSystem: Boolean = true, // Toggle for round-based vs weight-based ranking
)

// ==================== MACHINE ENTITY ====================
@Entity(tableName = "machines")
data class MachineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    
    val name: String, // e.g., "Leg Press", "Chest Press", "Lat Pulldown"
    val category: String, // Upper body, lower body, core, cardio
    
    // Machine specs (used for ranking calculations)
    val maxWeightCapacityKg: Int = 500, // For strength normalization
    val muscleGroups: List<String> = emptyList(), // e.g., ["quadriceps", "glutes"]
    
    // Display settings
    val iconName: String = "", // Material icon name for display
    val sortOrder: Int = 999 // Lower = more important
)

// ==================== WORKOUT SET ENTITY ====================
enum class SetType(val tag: String, val badge: String) {
    NORMAL("NORMAL", ""),
    WARMUP("WARMUP", "W"),
    DROP("DROP", "D"),
    FAILURE("FAILURE", "F");

    companion object {
        fun fromTag(tag: String?): SetType = entries.firstOrNull { it.name == tag } ?: NORMAL
        val cycle: List<SetType> get() = entries
    }
}

@Entity(tableName = "workout_sets")
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    
    val userId: Long, // Foreign key to UserEntity
    val machineId: Long, // Foreign key to MachineEntity
    
    // Set details
    val weightKg: Int,
    val reps: Int? = null, // For reps-based machines (pull-ups)
    val setsCompleted: Int = 1,
    val date: Long, // Unix timestamp

    // Logging metadata (nullable/defaulted so pre-beta.22 documents load cleanly)
        val setType: String = SetType.NORMAL.tag, // NORMAL | WARMUP | DROP | FAILURE (primary/legacy)
        val setTypesCsv: String = "", // Per-set tags parallel to repsPerSetCsv, e.g. "NORMAL,WARMUP,NORMAL"
        val note: String = "", // Short per-exercise note, local only
        val rpe: Int? = null, // Optional RPE 6-10 (beta.25, null = not logged)
        val rir: Int? = null, // Optional RIR 0-4 (beta.25, null = not logged)
    
    // Ranking data
    val isPersonalRecord: Boolean = false,
    val roundNumber: Int = 1, // If rounds are enabled
    val syncId: String = "", // Firestore id; empty for legacy local-only sets
    val repsPerSetCsv: String = "" // Reps per set, e.g. "8,10,12"; empty means reps × setsCompleted
    
)

fun parseRepsPerSet(csv: String?): List<Int> =
    csv?.split(",")?.mapNotNull { it.trim().toIntOrNull() }.orEmpty()

fun formatRepsPerSet(reps: List<Int>): String = reps.joinToString(",")

fun WorkoutSetEntity.totalReps(): Int {
    val perSet = parseRepsPerSet(repsPerSetCsv)
    return if (perSet.size == setsCompleted && perSet.isNotEmpty() && perSet.all { it > 0 }) {
        perSet.sum()
    } else {
        (reps ?: 1) * setsCompleted
    }
}

fun WorkoutSetEntity.volumeKg(): Long {
    val perSet = parseRepsPerSet(repsPerSetCsv)
    if (perSet.isEmpty()) {
        val fallbackReps = reps ?: 1
        return if (isWarmup()) 0L else weightKg.toLong() * (fallbackReps * setsCompleted)
    }
    return perSet.mapIndexed { index, repsValue ->
        val type = setTypes().getOrNull(index) ?: effectiveSetType()
        if (type == SetType.WARMUP) 0L else weightKg.toLong() * repsValue
    }.sum()
}

fun WorkoutSetEntity.effectiveSetType(): SetType = SetType.fromTag(setType)

/** Per-set types, aligned with repsPerSetCsv; falls back to [effectiveSetType]. */
fun WorkoutSetEntity.setTypes(): List<SetType> {
    val reps = parseRepsPerSet(repsPerSetCsv)
    val tags = setTypesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    if (reps.isEmpty()) return listOf(effectiveSetType())
    return reps.indices.map { index ->
        tags.getOrNull(index)?.let { SetType.fromTag(it) } ?: effectiveSetType()
    }
}

/** Warm-ups are displayed with their W tag but never count toward volume or 1RM. */
fun WorkoutSetEntity.isWarmup(): Boolean = effectiveSetType() == SetType.WARMUP

/** Volume that counts toward training totals: warm-up sets excluded per set. */
fun WorkoutSetEntity.countedVolumeKg(): Long = volumeKg()

// ==================== USAGE LOG ENTITY ====================
@Entity(tableName = "usage_logs")
data class UsageLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    
    val userId: Long,
    val machineId: Long,
    
    // Summary of the session
    val date: Long,
    val setsDone: Int,
    val totalWeightUsedKg: Double, // Sum of all sets * weight
    
    // Ranking contribution (cached for leaderboard efficiency)
    val strengthScore: Float = 0f, // Normalized score for ranking
    val isPersonalBest: Boolean = false // Did this beat their PR?
)

// ==================== Type Converters ====================
class StringListConverters {
    
    @TypeConverter
    fun fromListToString(value: List<String>): String {
        return value.joinToString(",")
    }
    
    @TypeConverter
    fun fromStringToList(value: String): List<String> {
        return if (value.isEmpty()) emptyList() else value.split(",")
    }
}

// ==================== BODY MEASUREMENTS ====================
@Entity(
    tableName = "body_measurements",
    indices = [Index(value = ["userId", "dateMillis"])]
)
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: Long,
    val dateMillis: Long,
    val weightKg: Double? = null,
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val armCm: Double? = null,
    val thighCm: Double? = null,
    val note: String? = null
)
