package com.example.gymtracker.ui

import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}