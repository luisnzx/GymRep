package com.example.gymtracker.beta25

import com.example.gymtracker.entities.SetType
import com.example.gymtracker.entities.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Beta25EnginesTest {

    private fun set(repsCsv: String, type: SetType = SetType.NORMAL) = WorkoutSetEntity(
        userId = 1, machineId = 1, weightKg = 80, reps = 10, setsCompleted = 1,
        date = 0, setType = type.tag, repsPerSetCsv = repsCsv
    )

    @Test
    fun `pro reps hint at max adds weight`() {
        val target = ProReps.TargetRange(min = 8, max = 12)
        assertEquals("+2.5 kg", ProReps.hint(listOf(12, 12, 12), target))
    }

    @Test
    fun `pro reps hint holds inside range and drops below min`() {
        val target = ProReps.TargetRange(min = 8, max = 12)
        assertNull(ProReps.hint(listOf(10, 11), target))
        assertEquals("-1 rep", ProReps.hint(listOf(12, 6), target))
    }

    @Test
    fun `pro reps ignores warmups and missing targets`() {
        val target = ProReps.TargetRange(min = 8, max = 12)
        val set = set("12,12", SetType.WARMUP)
        assertTrue(ProReps.workingReps(set).isEmpty())
        assertNull(ProReps.hintForSet(set, target))
        assertNull(ProReps.hint(listOf(12, 12), null))
        assertNull(ProReps.hint(listOf(12, 12), ProReps.TargetRange()))
    }

    @Test
    fun `superset groups and unlink`() {
        val entries = listOf(
            SupersetRounds.Entry(1, "A"),
            SupersetRounds.Entry(2, "A"),
            SupersetRounds.Entry(3, null)
        )
        assertEquals(mapOf("A" to listOf(1L, 2L)), SupersetRounds.groups(entries))
        val unlinked = SupersetRounds.unlink(entries, 1)
        assertNull(unlinked[1].groupId)
        assertEquals(2L, unlinked[1].exerciseId)
        assertEquals(listOf(1L), SupersetRounds.groups(unlinked)["A"])
    }

    @Test
    fun `superset advance detects end of round`() {
        val entries = listOf(
            SupersetRounds.Entry(1, "A"),
            SupersetRounds.Entry(2, "A"),
            SupersetRounds.Entry(3, "B"),
            SupersetRounds.Entry(4, "B")
        )
        assertEquals(1 to false, SupersetRounds.advance(entries, 0))
        assertEquals(2 to true, SupersetRounds.advance(entries, 1))
        assertEquals(3 to false, SupersetRounds.advance(entries, 2))
        assertEquals(0 to true, SupersetRounds.advance(entries, 3))
    }

    @Test
    fun `superset advance handles blank group ids`() {
        val entries = listOf(SupersetRounds.Entry(1, ""), SupersetRounds.Entry(2, "A"))
        assertEquals(1 to false, SupersetRounds.advance(entries, 0))
        assertEquals(listOf(2L), SupersetRounds.groups(entries)["A"])
    }

    @Test
    fun `reorder moves and swaps without duplicates`() {
        val list = listOf(1L, 2L, 3L, 4L)
        assertEquals(listOf(2L, 1L, 3L, 4L), SwapReorder.move(list, 0, 1))
        assertEquals(listOf(4L, 2L, 3L, 1L), SwapReorder.swap(list, 0, 3))
        assertEquals(list, SwapReorder.move(list, 1, 1))
        assertEquals(list, SwapReorder.swap(list, 0, 99))
        assertTrue(SwapReorder.stableShuffleCheck(list))
    }

    @Test
    fun `swap same muscle picks the next matching exercise`() {
        val list = listOf(1L, 2L, 3L)
        val muscles = mapOf(1L to "chest", 2L to "back", 3L to "chest")
        val (result, swapped) = SwapReorder.swapSameMuscle(list, 0) { muscles[it] }
        assertEquals(listOf(3L, 2L, 1L), result)
        assertEquals(3L, swapped)
        val unchanged = SwapReorder.swapSameMuscle(list, 1) { muscles[it] }
        assertEquals(list, unchanged.first)
        assertNull(unchanged.second)
    }

    @Test
    fun `rpe and rir default to nullable and reject out of range`() {
        assertEquals(RpeRir.Entry(null, null), RpeRir.entry(null, null))
        assertEquals(RpeRir.Entry(8, 2), RpeRir.entry(8, 2))
        assertEquals(RpeRir.Entry(null, null), RpeRir.entry(5, 11))
        assertEquals(RpeRir.Entry(10, null), RpeRir.entry(10, -1))
        assertTrue(RpeRir.isValid(6, 0))
        assertTrue(RpeRir.isValid(10, 4))
        assertFalse(RpeRir.isValid(11, 0))
        assertFalse(RpeRir.isValid(6, 5))
    }

    @Test
    fun `rpe does not change epley 1rm math`() {
        assertEquals(93.333333, RpeRir.e1rmEpleyKg(80.0, 5), 0.001)
        assertEquals(0.0, RpeRir.e1rmEpleyKg(80.0, 0), 0.001)
        val withRpe = set("5").copy(rpe = 8, rir = null)
        assertEquals(RpeRir.Entry(8, null), RpeRir.fromSet(withRpe))
        assertEquals(null, RpeRir.fromSet(set("5")).rpe)
    }
}
