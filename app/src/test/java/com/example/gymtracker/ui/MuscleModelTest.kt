package com.example.gymtracker.ui

import androidx.compose.ui.geometry.Offset
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleModelTest {

    private val day = 86_400_000L

    private fun machine(id: Long, name: String) = MachineEntity(id = id, name = name, category = "Piernas")

    private fun set(machineId: Long, weightKg: Int, reps: Int, daysAgo: Long): WorkoutSetEntity =
        WorkoutSetEntity(
            userId = 1L,
            machineId = machineId,
            weightKg = weightKg,
            reps = reps,
            setsCompleted = 1,
            date = System.currentTimeMillis() - daysAgo * day
        )

    @Test
    fun `bench press maps to chest and triceps`() {
        val muscles = musclesForExercise("Press de banca")
        assertTrue(muscles.contains(Muscle.CHEST))
        assertTrue(muscles.contains(Muscle.TRICEPS))
    }

    @Test
    fun `romanian deadlift keeps hamstrings glutes and lower back`() {
        val muscles = musclesForExercise("Peso muerto rumano")
        assertTrue(muscles.contains(Muscle.HAM))
        assertTrue(muscles.contains(Muscle.GLUTES))
        assertTrue(muscles.contains(Muscle.LOWER_BACK))
    }

    @Test
    fun `snapshot attributes volume to every involved muscle`() {
        val machines = mapOf(
            1L to machine(1L, "Prensa de piernas"),
            2L to machine(2L, "Gemelos en prensa")
        )
        val sets = listOf(
            set(1L, 100, 10, 1),
            set(2L, 20, 10, 2)
        )
        val snapshot = muscleSnapshot(sets, machines, 7)
        assertEquals(1_000L, snapshot.muscles.getValue(Muscle.QUAD).volumeKg)
        assertEquals(200L, snapshot.muscles.getValue(Muscle.CALVES).volumeKg)
        assertEquals(1, snapshot.muscles.getValue(Muscle.QUAD).sets)
        assertEquals(0, snapshot.muscles.getValue(Muscle.ABS).sets)
    }

    @Test
    fun `window excludes older sets`() {
        val machines = mapOf(1L to machine(1L, "Prensa de piernas"))
        val sets = listOf(set(1L, 100, 10, 1), set(1L, 100, 10, 30))
        val snapshot = muscleSnapshot(sets, machines, 7)
        assertEquals(1_000L, snapshot.muscles.getValue(Muscle.QUAD).volumeKg)
        assertEquals(1, snapshot.muscles.getValue(Muscle.QUAD).sets)
    }

    @Test
    fun `recommendations target the lowest volume group`() {
        val machines = mapOf(
            1L to machine(1L, "Prensa de piernas"),
            2L to machine(2L, "Gemelos en prensa")
        )
        val sets = listOf(set(1L, 100, 10, 1), set(2L, 20, 10, 1))
        val snapshot = muscleSnapshot(sets, machines, 7)
        val recs = recommendations(snapshot, GoalKey.GAIN)
        assertEquals(Muscle.CALVES, recs.first().muscle)
        assertTrue(recs.first().neglected)
        assertFalse(recs.any { it.muscle == Muscle.QUAD && it.neglected })
    }

    @Test
    fun `empty logs produce a zeroed snapshot and safe recommendations`() {
        val snapshot = muscleSnapshot(emptyList(), emptyMap(), 7)
        assertEquals(0L, snapshot.totalVolumeKg)
        assertEquals(0, snapshot.totalSets)
        assertEquals(0L, snapshot.maxVolume)
        assertEquals(0, snapshot.trainedCount)

        val recs = recommendations(snapshot, GoalKey.GAIN)
        assertEquals(3, recs.size)
        assertTrue(recs.all { it.sets == 0 && !it.neglected })
    }

    @Test
    fun `zero volume never divides by zero or produces negative levels`() {
        val machines = mapOf(1L to machine(1L, "Prensa de piernas"))
        val sets = listOf(set(1L, 0, 0, 1))
        val snapshot = muscleSnapshot(sets, machines, 7)
        assertEquals(0L, snapshot.maxVolume)
        assertEquals(0L, snapshot.muscles.getValue(Muscle.QUAD).volumeKg)
        assertNotNull(recommendations(snapshot, GoalKey.GAIN).firstOrNull())
    }

    @Test
    fun `non-positive window is clamped instead of underflowing`() {
        val machines = mapOf(1L to machine(1L, "Prensa de piernas"))
        val sets = listOf(set(1L, 100, 10, 0))
        val snapshot = muscleSnapshot(sets, machines, 0)
        assertEquals(1, snapshot.windowDays)
        assertTrue(snapshot.muscles.getValue(Muscle.QUAD).sets >= 1)
    }
    @Test
    fun `full bucket renders as full body not truncated Full`() {
        assertEquals("Cuerpo completo", muscleLabel("full", english = false))
        assertEquals("Full body", muscleLabel("full", english = true))
        // Real keys keep their localized names.
        assertEquals("Pecho", muscleLabel("chest", english = false))
        assertEquals("Chest", muscleLabel("chest", english = true))
        // Unknown keys still degrade to a capitalized label.
        assertEquals("Core", muscleLabel("core", english = false))
    }
}
