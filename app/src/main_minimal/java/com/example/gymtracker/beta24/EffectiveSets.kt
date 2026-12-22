package com.example.gymtracker.beta24

import com.example.gymtracker.entities.SetType
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.isWarmup
import com.example.gymtracker.entities.parseRepsPerSet
import com.example.gymtracker.entities.setTypes

/**
 * Effective-set math. A set counts only when it is a working set: WARMUP rows are
 * excluded from every count, DROP/FAILURE/NORMAL count once per logged set.
 */
object EffectiveSets {

    data class Bucket(
        val last7Days: Map<String, Int> = emptyMap(),
        val weeklyAverage30Days: Map<String, Double> = emptyMap(),
        val totalSets7Days: Int = 0
    )

    private const val DAY_MS = 86_400_000L

    fun workingTypes(set: WorkoutSetEntity): List<SetType> {
        val types = set.setTypes()
        return if (types.isEmpty()) listOf(SetType.NORMAL) else types
    }

    private fun isWorking(set: WorkoutSetEntity): Boolean = !set.isWarmup()

    /** Sets per muscle for the trailing [days] days (default 7), warm-ups removed. */
    fun byMuscle(
        sets: List<WorkoutSetEntity>,
        musclesOf: (Long) -> List<String>,
        now: Long,
        days: Int = 7
    ): Map<String, Int> {
        val start = now - days * DAY_MS
        val counts = LinkedHashMap<String, Int>()
        sets.forEach { set ->
            if (!isWorking(set)) return@forEach
            if (set.date < start || set.date > now) return@forEach
            musclesOf(set.machineId).ifEmpty { listOf("full") }.forEach { muscle ->
                counts[muscle] = (counts[muscle] ?: 0) + 1
            }
        }
        return counts.toSortedMap()
    }

    /**
     * 30-day view averaged into 7-day blocks, so a single heavy week does not
     * look like a permanent level. Returns the average sets per 7-day block.
     */
    fun weeklyAverage30Days(
        sets: List<WorkoutSetEntity>,
        musclesOf: (Long) -> List<String>,
        now: Long,
        days: Int = 30
    ): Map<String, Double> {
        val start = now - days * DAY_MS
        val blocks = LinkedHashMap<String, IntArray>()
        sets.forEach { set ->
            if (!isWorking(set)) return@forEach
            if (set.date < start || set.date > now) return@forEach
            val blockDays = minOf(7, ((set.date - start) / DAY_MS + 1).toInt())
            musclesOf(set.machineId).ifEmpty { listOf("full") }.forEach { muscle ->
                val arr = blocks.getOrPut(muscle) { IntArray(days / 7 + 1) }
                val block = minOf(arr.size - 1, blockDays - 1)
                arr[block] += 1
            }
        }
        val result = LinkedHashMap<String, Double>()
        blocks.forEach { (muscle, arr) ->
            val active = arr.count { it > 0 }
            if (active > 0) result[muscle] = arr.sumOf { it }.toDouble() / active
        }
        return result
    }

    /** Per-set working reps (first non-empty per-set list, else reps × sets). */
    fun workingReps(set: WorkoutSetEntity): Int {
        val perSet = parseRepsPerSet(set.repsPerSetCsv)
        val reps = if (perSet.size == set.setsCompleted && perSet.isNotEmpty()) perSet.sum() else (set.reps ?: 0) * set.setsCompleted
        return reps
    }

    fun totalWorkingSets(sets: List<WorkoutSetEntity>, now: Long, days: Int = 7): Int =
        byMuscle(sets, { emptyList() }, now, days).values.sumOf { it }

    fun typesLabel(set: WorkoutSetEntity): String =
        workingTypes(set).joinToString(",") { it.tag }
}