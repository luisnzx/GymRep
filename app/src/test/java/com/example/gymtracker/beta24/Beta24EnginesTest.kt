package com.example.gymtracker.beta24

import com.example.gymtracker.entities.SetType
import com.example.gymtracker.entities.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Beta24EnginesTest {

    private val day = 86_400_000L

    private fun s(
        machine: Long,
        date: Long,
        weight: Int,
        reps: Int,
        sets: Int = 1,
        type: SetType = SetType.NORMAL,
        repsCsv: String = "",
        typesCsv: String = ""
    ) = WorkoutSetEntity(
        userId = 1,
        machineId = machine,
        weightKg = weight,
        reps = reps,
        setsCompleted = sets,
        date = date,
        setType = type.tag,
        setTypesCsv = typesCsv,
        repsPerSetCsv = repsCsv
    )

    // ---------- Effective sets ----------

    @Test
    fun `warmups are excluded from effective sets`() {
        val now = 1000L * day
        val sets = listOf(
            s(1, now, 100, 5),
            s(2, now - day * 2, 60, 8, type = SetType.WARMUP)
        )
        val counts = EffectiveSets.byMuscle(sets, { if (it == 1L) listOf("chest") else listOf("back") }, now, 7)
        assertEquals(1, counts["chest"])
        assertEquals(0, counts["back"] ?: 0)
    }

    @Test
    fun `drop failure and normal sets all count`() {
        val now = 500L * day
        val sets = listOf(
            s(1, now, 80, 5, type = SetType.NORMAL),
            s(2, now - day, 70, 6, type = SetType.DROP),
            s(3, now - day * 2, 90, 4, type = SetType.FAILURE)
        )
        val counts = EffectiveSets.byMuscle(sets, { listOf("full") }, now, 7)
        assertEquals(3, counts["full"])
    }

    @Test
    fun `seven day cutoff is respected`() {
        val now = 1000L * day
        val sets = listOf(
            s(1, now - day * 6, 100, 5),
            s(2, now - day * 8, 100, 5)
        )
        val counts = EffectiveSets.byMuscle(sets, { listOf("legs") }, now, 7)
        assertEquals(1, counts["legs"])
    }

    @Test
    fun `warmup per set types are excluded while normal rows count`() {
        val now = 2000L * day
        val sets = listOf(
            s(1, now, 100, 5, sets = 2, repsCsv = "5,8", typesCsv = "NORMAL,WARMUP")
        )
        val counts = EffectiveSets.byMuscle(sets, { listOf("chest") }, now, 7)
        assertEquals(1, counts["chest"])
        assertEquals(2, EffectiveSets.workingTypes(sets[0]).size)
    }

    // ---------- PR / plateau ----------

    @Test
    fun `warmup never creates a weight PR`() {
        val now = 3000L * day
        val sets = listOf(
            s(1, now, 120, 5, type = SetType.WARMUP),
            s(1, now - day, 80, 5)
        )
        val analysis = PrEngine.analyze(sets, { "Press" }, now)
        val snap = analysis.snapshots["Press"]!!
        assertEquals(80.0, snap.maxWeightKg, 0.001)
        assertTrue(snap.bestE1rmKg > 80.0)
    }

    @Test
    fun `best reps at max weight is tracked`() {
        val now = 4000L * day
        val sets = listOf(
            s(1, now, 80, 5),
            s(1, now - day, 80, 8)
        )
        val snap = PrEngine.analyze(sets, { "Press" }, now).snapshots["Press"]!!
        assertEquals(80.0, snap.maxWeightKg, 0.001)
        assertEquals(8, snap.bestRepsAtMax)
    }

    @Test
    fun `plateau triggers after three stalled sessions and clears on progress`() {
        val now = 5000L * day
        val stalled = (0 until 5).map { s(1, now - day * (4 - it), 80, 5) }
        val analysis = PrEngine.analyze(stalled, { "Press" }, now)
        val plateau = analysis.plateaus.firstOrNull { it.exercise == "Press" }
        assertNotNull(plateau)
        assertEquals(4, plateau!!.stalledSessions)

        val progressed = stalled.dropLast(1) + s(1, now, 85, 5)
        val cleared = PrEngine.analyze(progressed, { "Press" }, now).plateaus.none { it.exercise == "Press" }
        assertTrue(cleared)
    }

    @Test
    fun `beats previous detects a new max and ignores warmups`() {
        val snap = PrEngine.Snapshot(maxWeightKg = 80.0, bestRepsAtMax = 5, bestE1rmKg = 93.33, sessions = 2)
        assertTrue(PrEngine.beatsPrevious(s(1, 0, 85, 5), snap))
        assertFalse(PrEngine.beatsPrevious(s(1, 0, 80, 5), snap))
        assertFalse(PrEngine.beatsPrevious(s(1, 0, 200, 1, type = SetType.WARMUP), snap))
    }

    // ---------- Body stats ----------

    @Test
    fun `seven day moving average handles sparse entries`() {
        val now = 12L * day
        val readings = listOf(
            BodyStats.Reading(2L * day, 60.0),
            BodyStats.Reading(6L * day, 70.0),
            BodyStats.Reading(9L * day, 80.0),
            BodyStats.Reading(12L * day, 90.0)
        )
        assertEquals(80.0, BodyStats.movingAverageWeight(readings, now, 7)!!, 0.001)
        assertEquals(20.0, BodyStats.deltaVsDaysAgo(readings, now, 7)!!, 0.001)
        assertNull(BodyStats.movingAverageWeight(listOf(BodyStats.Reading(1L * day, 60.0)), now, 7))
    }

    @Test
    fun `daily trend is one point per day`() {
        val now = 10L * day
        val readings = listOf(
            BodyStats.Reading(1L * day, 70.0),
            BodyStats.Reading(1L * day + 3600_000, 71.0),
            BodyStats.Reading(3L * day, 72.0)
        )
        val trend = BodyStats.dailyTrend(readings, now, 14)
        assertEquals(2, trend.size)
        assertEquals(71.0, trend.first().second, 0.001)
    }

    // ---------- CSV ----------

    @Test
    fun `rfc4180 parser handles quotes commas and newlines`() {
        val records = CsvWorkout.parseRecords("\"a,b\",c,\"he said \"\"hi\"\"\",\"multi\nline\"\nlast")
        assertEquals(2, records.size)
        assertEquals(listOf("a,b", "c", "he said \"hi\"", "multi\nline"), records[0])
        assertEquals(listOf("last"), records[1])
    }

    @Test
    fun `gym export round trips and is idempotent on re-import`() {
        val now = 6000L * day
        val sets = listOf(
            s(1, now, 100, 5, sets = 2, repsCsv = "5,8", typesCsv = "NORMAL,WARMUP"),
            s(2, now - day, 60, 10)
        )
        val names = mapOf(1L to "Press", 2L to "Row")
        val csv = CsvWorkout.export(sets, names)
        assertTrue(csv.contains("NORMAL"))
        assertTrue(csv.contains("WARMUP"))

        val first = CsvWorkout.parse(csv)
        assertEquals(3, first.rows.size)
        assertEquals(0, first.skipped)
        assertEquals(0, first.duplicates)
        assertEquals(2, first.sessions)

        val keys = first.rows.map { CsvWorkout.keyOf(it.dateMillis, it.machine, it.exercise, it.setIndex, it.weightKg, it.reps, it.setType) }.toSet()
        val again = CsvWorkout.parse(csv, existingKeys = keys)
        assertEquals(0, again.rows.size)
        assertEquals(3, again.duplicates)
    }

    @Test
    fun `hevy headers map and lbs converts to kg`() {
        val csv = """
            start_time,exercise_title,set_order,weight,reps,set_type
            2026-12-20T09:00:00Z,Bench Press,1,200,8,NORMAL
            2026-12-20T09:00:00Z,Bench Press,2,180,10,WARMUP
        """.trimIndent()
        val preview = CsvWorkout.parse(csv)
        assertFalse(preview.convertedFromLbs)
        assertEquals(2, preview.rows.size)
        assertEquals(200.0, preview.rows[0].weightKg, 0.001) // no lbs header -> kg as-is
    }

    @Test
    fun `hevy lbs header converts to kg`() {
        val csv = """
            start_time,exercise_title,set_order,weight_lbs,reps,set_type
            2026-12-20T09:00:00Z,Bench Press,1,200,8,NORMAL
        """.trimIndent()
        val preview = CsvWorkout.parse(csv)
        assertTrue(preview.convertedFromLbs)
        assertEquals(200 * 0.45359237, preview.rows[0].weightKg, 0.01)
        assertEquals("Bench Press", preview.rows[0].exercise)
        assertEquals(SetType.WARMUP, CsvWorkout.parseSetType("WARMUP"))
    }

    @Test
    fun `malformed rows are skipped and Spanish accents survive`() {
        val csv = """
            date,machine,exercise,setIndex,setType,weightKg,reps,note
            1766232000000,"Press, con acentos","Sentadilla",1,NORMAL,80,5,"buena, técnica"
            not-a-date,Row,Row,1,NORMAL,50,5,
        """.trimIndent()
        val preview = CsvWorkout.parse(csv)
        assertEquals(1, preview.rows.size)
        assertEquals(1, preview.skipped)
        assertEquals("Press, con acentos", preview.rows[0].machine)
        assertEquals("buena, técnica", preview.rows[0].note)
        assertTrue(CsvWorkout.escape("a,b\"c") == "\"a,b\"\"c\"")
    }
}