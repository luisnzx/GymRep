package com.example.gymtracker.ui

import com.example.gymtracker.entities.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionSummaryTest {

    private fun set(
        machineId: Long,
        weightKg: Int,
        reps: Int,
        setsCompleted: Int,
        repsPerSetCsv: String
    ) = WorkoutSetEntity(
        userId = 1L,
        machineId = machineId,
        weightKg = weightKg,
        reps = reps,
        setsCompleted = setsCompleted,
        repsPerSetCsv = repsPerSetCsv,
        date = 1_700_000_000_000L + machineId
    )

    @Test
    fun summarizesVolumeSetsExercisesAndNewRecords() {
        val sets = listOf(
            set(1, 100, 5, 3, "5,5,5"),   // 100 * 15 = 1500 kg
            set(2, 50, 10, 2, "10,10")    // 50 * 20 = 1000 kg
        )
        val previous = mapOf(1L to 90, 2L to 60)

        val summary = buildSessionSummary(sets, previous)

        assertEquals(2500L, summary.totalVolumeKg)
        assertEquals(5, summary.totalSets)
        assertEquals(2, summary.exerciseCount)
        assertEquals(100, summary.bestWeightKg)
        assertTrue(summary.newRecordMachines.contains(1L))
        assertFalse(summary.newRecordMachines.contains(2L))
    }

    @Test
    fun emptySummaryIsZero() {
        val summary = buildSessionSummary(emptyList(), emptyMap())
        assertEquals(0L, summary.totalVolumeKg)
        assertEquals(0, summary.totalSets)
        assertEquals(0, summary.exerciseCount)
        assertEquals(0, summary.bestWeightKg)
        assertTrue(summary.newRecordMachines.isEmpty())
    }
}
