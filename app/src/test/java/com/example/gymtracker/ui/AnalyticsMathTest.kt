package com.example.gymtracker.ui

import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsMathTest {
    private val chest = MachineEntity(id = 1L, name = "Press de banca", category = "Push")
    private val lat = MachineEntity(id = 2L, name = "Jalón al pecho", category = "Pull")

    private fun set(
        machine: MachineEntity,
        weight: Int,
        reps: Int,
        date: Long,
        sets: Int = 1,
        perSet: List<Int> = listOf(reps)
    ) = WorkoutSetEntity(
        userId = 1L,
        machineId = machine.id,
        weightKg = weight,
        reps = reps,
        setsCompleted = sets,
        date = date,
        repsPerSetCsv = perSet.joinToString(",")
    )

    @Test
    fun `epley uses weight times one plus reps over thirty`() {
        assertEquals(116.66666666666667, e1rmKg(100, 5), 0.0001)
        assertEquals(0.0, e1rmKg(100, 0), 0.0001)
        assertEquals(0.0, e1rmKg(0, 10), 0.0001)
    }

    @Test
    fun `exercise detail groups by day and keeps best set and volume`() {
        val day1 = 1_700_000_000_000L
        val day2 = day1 + 86_400_000L
        val sets = listOf(
            set(chest, 100, 5, day1, sets = 2, perSet = listOf(5, 3)),
            set(chest, 80, 10, day2),
            set(lat, 120, 5, day1)
        )
        val detail = exerciseDetail(sets, chest.id, "Press de banca")

        assertEquals(2, detail.points.size)
        assertEquals(2, detail.sessions)
        assertEquals(100, detail.points.first().bestWeightKg)
        assertEquals(5, detail.points.first().bestReps)
        assertEquals(100L * 8L, detail.points.first().volumeKg)
        assertEquals(80L * 10L, detail.points.last().volumeKg)
        assertNotNull(detail.bestSet)
        assertEquals(80, detail.bestSet!!.weightKg)
        assertEquals(10, detail.bestSet!!.reps)
        assertEquals(80L * 10L, detail.bestSet!!.volumeKg)
    }

    @Test
    fun `recovery is fatigued soon after training and recovered after a day`() {
        val now = 1_700_000_000_000L
        val recent = set(chest, 100, 5, now - 10 * 3_600_000L)
        val snapshot = recoverySnapshot(listOf(recent), mapOf(chest.id to chest), now)

        assertEquals(RecoveryStatus.FATIGUED, snapshot[Muscle.CHEST]!!.status)
        assertEquals("Fatigado / entrenado hace poco", recoveryLabel(snapshot[Muscle.CHEST]!!.status))
        assertTrue(snapshot[Muscle.CHEST]!!.hoursSince!! <= 10.0001)
        assertEquals("Hace 10 h", hoursSinceText(snapshot[Muscle.CHEST]!!.hoursSince))
    }

    @Test
    fun `recovery transitions recovering and recovered`() {
        val now = 1_700_000_000_000L
        val recovering = set(chest, 100, 5, now - 30 * 3_600_000L)
        val recovered = set(chest, 100, 5, now - 100 * 3_600_000L)

        val recoveringSnapshot = recoverySnapshot(listOf(recovering), mapOf(chest.id to chest), now)
        val recoveredSnapshot = recoverySnapshot(listOf(recovered), mapOf(chest.id to chest), now)

        assertEquals(RecoveryStatus.RECOVERING, recoveringSnapshot[Muscle.CHEST]!!.status)
        assertEquals("En recuperación", recoveryLabel(recoveringSnapshot[Muscle.CHEST]!!.status))
        assertEquals(RecoveryStatus.RECOVERED, recoveredSnapshot[Muscle.CHEST]!!.status)
        assertEquals("Listo para entrenar", recoveryLabel(recoveredSnapshot[Muscle.CHEST]!!.status))
    }

    @Test
    fun `missing recovery is no record`() {
        val snapshot = recoverySnapshot(emptyList(), mapOf(chest.id to chest), 1_700_000_000_000L)
        assertEquals(RecoveryStatus.NO_RECORD, snapshot[Muscle.CHEST]!!.status)
        assertEquals("Sin registro", recoveryLabel(snapshot[Muscle.CHEST]!!.status))
        assertEquals("Sin registro", hoursSinceText(null))
    }

    @Test
    fun `period comparison reports absolute and percent delta`() {
        val current = HeatSnapshot(
            windowDays = 7,
            muscles = emptyMap(),
            totalVolumeKg = 1_200L,
            totalSets = 12,
            lastDate = null
        )
        val previous = current.copy(totalVolumeKg = 1_000L, totalSets = 10)
        val comparison = comparePeriod(current, previous)

        assertEquals(200L, comparison.deltaKg)
        val percent = comparison.deltaPercent
        assertNotNull(percent)
        assertTrue(percent!! > 19.9 && percent < 20.1)
        assertTrue(formatVolumeDelta(comparison).contains("+200"))
        assertTrue(formatVolumeDelta(comparison).contains("+20.0%"))
    }

    @Test
    fun `period comparison handles empty previous period`() {
        val current = HeatSnapshot(7, emptyMap(), 500L, 5, null)
        val comparison = comparePeriod(current, current.copy(totalVolumeKg = 0L, totalSets = 0))
        assertEquals(null, comparison.deltaPercent)
        assertTrue(formatVolumeDelta(comparison).contains("vs período anterior"))
    }
}