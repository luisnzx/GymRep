package com.example.gymtracker.ui

import com.example.gymtracker.entities.SetType
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.countedVolumeKg
import com.example.gymtracker.entities.effectiveSetType
import com.example.gymtracker.entities.setTypes
import com.example.gymtracker.entities.isWarmup
import com.example.gymtracker.entities.volumeKg
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetTypeMathTest {

    private fun set(
        weight: Int,
        reps: List<Int>,
        type: SetType,
        date: Long = 1_700_000_000_000L,
        machineId: Long = 7L
    ) = WorkoutSetEntity(
        userId = 1L,
        machineId = machineId,
        weightKg = weight,
        reps = reps.firstOrNull(),
        setsCompleted = reps.size,
        repsPerSetCsv = reps.joinToString(","),
        date = date,
        setType = type.tag
    )

    @Test
    fun `warmup keeps its tag but contributes zero volume`() {
        val warmup = set(100, listOf(5), SetType.WARMUP)
        val working = set(60, listOf(10), SetType.NORMAL)

        assertTrue(warmup.isWarmup())
        assertEquals(0L, warmup.volumeKg())
        assertEquals(0L, warmup.countedVolumeKg())
        assertEquals(600L, working.volumeKg())
        assertEquals("W", warmup.effectiveSetType().badge)
        assertEquals("", working.effectiveSetType().badge)
    }

    @Test
    fun `exercise detail best and volume exclude warmups`() {
        val now = 1_700_000_000_000L
        val sets = listOf(
            set(200, listOf(1), SetType.WARMUP, date = now - 60_000),
            set(60, listOf(10), SetType.NORMAL, date = now)
        )

        val detail = exerciseDetail(sets, machineId = 7L, now = now)

        assertEquals(1, detail.points.size)
        assertEquals(60, detail.points.first().bestWeightKg)
        assertEquals(600L, detail.points.first().volumeKg)
        assertEquals(60, detail.bestSet?.weightKg)
        assertEquals(e1rmKg(60, 10), detail.bestSet!!.e1rmKg, 0.001)
    }

    @Test
    fun `progress best e1rm ignores a warmup-only day`() {
        val now = 1_700_000_000_000L
        val sets = listOf(set(150, listOf(3), SetType.WARMUP, date = now))

        val point = exerciseProgress(sets).first()

        assertEquals(0, point.bestWeightKg)
        assertEquals(0.0, point.bestE1rmKg, 0.001)
        assertEquals(0L, point.volumeKg)
    }

    @Test
    fun `unknown set type falls back to normal and still counts`() {
        val legacy = WorkoutSetEntity(
            userId = 1L, machineId = 7L, weightKg = 40, reps = 8, setsCompleted = 1,
            repsPerSetCsv = "8", date = 1_700_000_000_000L, setType = ""
        )
        assertFalse(legacy.isWarmup())
        assertEquals(320L, legacy.volumeKg())
        assertEquals(SetType.NORMAL, legacy.effectiveSetType())
    }

    @Test
    fun `per-set warmup tags exclude only that set from volume`() {
        val mixed = WorkoutSetEntity(
            userId = 1L, machineId = 7L, weightKg = 60, reps = 10, setsCompleted = 3,
            repsPerSetCsv = "10,10,10", setTypesCsv = "NORMAL,WARMUP,NORMAL",
            date = 1_700_000_000_000L
        )
        // 600 + 0 + 600; the whole entry is not a warm-up.
        assertEquals(1200L, mixed.volumeKg())
        assertEquals(listOf(SetType.NORMAL, SetType.WARMUP, SetType.NORMAL), mixed.setTypes())
    }
}