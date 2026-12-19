package com.example.gymtracker.ui

import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.totalReps
import com.example.gymtracker.entities.volumeKg

/**
 * Pure summary math for a finished routine. Kept outside Compose so the
 * volume, set count, best set and new-record detection can be unit tested.
 */
data class SessionSummary(
    val totalVolumeKg: Long,
    val totalSets: Int,
    val exerciseCount: Int,
    val bestWeightKg: Int,
    val newRecordMachines: Set<Long>
)

fun buildSessionSummary(
    sets: List<WorkoutSetEntity>,
    previousBestByMachine: Map<Long, Int>
): SessionSummary {
    val totalVolume = sets.sumOf { it.volumeKg() }
    val totalSets = sets.sumOf { it.setsCompleted }
    val exerciseCount = sets.map { it.machineId }.distinct().size
    val best = sets.maxByOrNull { it.weightKg * it.totalReps() }
    val newRecords = sets
        .map { it.machineId }
        .distinct()
        .filter { machineId ->
            sets.any { set ->
                set.machineId == machineId && set.weightKg > (previousBestByMachine[machineId] ?: 0)
            }
        }
        .toSet()
    return SessionSummary(
        totalVolumeKg = totalVolume,
        totalSets = totalSets,
        exerciseCount = exerciseCount,
        bestWeightKg = best?.weightKg ?: 0,
        newRecordMachines = newRecords
    )
}
