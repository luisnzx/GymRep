package com.example.gymtracker.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceParserTest {

    private val machines = listOf(
        "Press de banca",
        "Press militar",
        "Sentadilla",
        "Peso muerto",
        "Jalón",
        "Prensa de piernas",
        "Hip thrust",
        "Remo"
    )
    private val routines = listOf("Torso completo" to listOf("Press de banca", "Sentadilla"))
    private val previous = PreviousSet(60.0, listOf(8, 8, 8))

    private fun parse(
        text: String,
        current: String? = "Press de banca",
        prev: PreviousSet? = previous,
        candidates: List<String> = listOf(text)
    ) = parseCandidates(candidates, machines, routines, current, prev)

    private fun draft(result: VoiceParseOutcome): VoiceDraft {
        val d = result.drafts.firstOrNull()
        assertNotNull("expected a draft, got: ${result.message}", d)
        return d!!
    }

    private fun assertSet(
        result: VoiceParseOutcome,
        weight: Double?,
        reps: List<Int>?,
        type: VoiceSetType = VoiceSetType.NORMAL,
        exercise: String? = null,
        complete: Boolean? = null
    ) {
        val d = draft(result)
        if (weight != null) assertEquals("weight draft=$d", weight, d.weightKg!!, 0.001)
        if (reps != null) assertEquals("reps draft=$d", reps, d.repsPerSet)
        assertEquals("setType draft=$d", type, d.setType)
        if (exercise != null) assertEquals("exercise draft=$d", exercise, d.exercise)
        if (complete != null) assertEquals("complete draft=$d", complete, d.complete)
    }

    // --- Short context-aware forms (exercise already open) ---

    @Test
    fun `short 80 by 8 uses current exercise`() {
        val r = parse("80 por 8")
        assertSet(r, 80.0, listOf(8), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `short 80 x 8 uses current exercise`() {
        val r = parse("80 x 8")
        assertSet(r, 80.0, listOf(8), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `short 80 for 8 in english`() {
        val r = parse("80 for 8")
        assertSet(r, 80.0, listOf(8), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `decimal comma 82 comma 5 by 6`() {
        val r = parse("82 coma 5 por 6")
        assertSet(r, 82.5, listOf(6), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `dot decimal 82 point 5 by 6`() {
        val r = parse("82.5 por 6")
        assertSet(r, 82.5, listOf(6), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `two and a half weight`() {
        val r = parse("2 y medio por 5")
        assertSet(r, 2.5, listOf(5), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `three sets of twelve with fifty`() {
        val r = parse("tres series de doce con cincuenta")
        assertSet(r, 50.0, listOf(12, 12, 12), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `three of ten at sixty kilos`() {
        val r = parse("3 de 10 a 60 kilos")
        assertSet(r, 60.0, listOf(10, 10, 10), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `bare pair is a single set`() {
        val r = parse("80 8")
        assertSet(r, 80.0, listOf(8), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `english three sets of ten at sixty kilos`() {
        val r = parse("3 sets of 10 at 60 kg", current = null, candidates = listOf("3 sets of 10 at 60 kg"))
        // No exercise named and none open: the parse must not invent one.
        val d = draft(r)
        assertEquals(60.0, d.weightKg!!, 0.001)
        assertEquals(listOf(10, 10, 10), d.repsPerSet)
        assertTrue(d.flags.any { it == "Exercise not recognized" })
    }

    // --- Relative commands ---

    @Test
    fun `same as last copies previous`() {
        val r = parse("igual que la anterior")
        assertSet(r, 60.0, listOf(8, 8, 8), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `english same as last copies previous`() {
        val r = parse("same as last", current = null, candidates = listOf("same as last"))
        val d = draft(r)
        assertEquals(60.0, d.weightKg!!, 0.001)
        assertEquals(listOf(8, 8, 8), d.repsPerSet)
    }

    @Test
    fun `add two and a half`() {
        val r = parse("sube 2 y medio")
        assertSet(r, 62.5, listOf(8, 8, 8), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `english add five`() {
        val r = parse("add 5", current = null, candidates = listOf("add 5"))
        val d = draft(r)
        assertEquals(65.0, d.weightKg!!, 0.001)
        assertEquals(listOf(8, 8, 8), d.repsPerSet)
    }

    @Test
    fun `drop five kilos`() {
        val r = parse("baja 5")
        assertSet(r, 55.0, listOf(8, 8, 8), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `one more rep`() {
        val r = parse("una mas")
        assertSet(r, 60.0, listOf(9), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `another set copies last set`() {
        val r = parse("otra serie")
        assertSet(r, 60.0, listOf(8, 8, 8), exercise = "Press de banca", complete = true)
    }

    @Test
    fun `relative without previous flags instead of guessing`() {
        val r = parse("sube 5", prev = null)
        val d = draft(r)
        assertNull(d.weightKg)
        assertTrue(d.flags.any { it == "Previous weight unavailable" })
    }

    // --- Set types ---

    @Test
    fun `warmup spanish`() {
        val r = parse("calentamiento 40 por 10")
        assertSet(r, 40.0, listOf(10), type = VoiceSetType.WARMUP, exercise = "Press de banca", complete = true)
    }

    @Test
    fun `warmup english`() {
        val r = parse("warmup 40 for 10")
        assertSet(r, 40.0, listOf(10), type = VoiceSetType.WARMUP, exercise = "Press de banca", complete = true)
    }

    @Test
    fun `failure spanish`() {
        val r = parse("al fallo 80 por 6")
        assertSet(r, 80.0, listOf(6), type = VoiceSetType.FAILURE, exercise = "Press de banca", complete = true)
    }

    @Test
    fun `failure english`() {
        val r = parse("to failure 80 for 6")
        assertSet(r, 80.0, listOf(6), type = VoiceSetType.FAILURE, exercise = "Press de banca", complete = true)
    }

    @Test
    fun `drop set is not a decrease`() {
        val r = parse("drop set 50 por 12")
        assertSet(r, 50.0, listOf(12), type = VoiceSetType.DROP, exercise = "Press de banca", complete = true)
    }

    @Test
    fun `drop set english`() {
        val r = parse("drop set 50 for 12")
        assertSet(r, 50.0, listOf(12), type = VoiceSetType.DROP, exercise = "Press de banca", complete = true)
    }

    @Test
    fun `drop decrease still works without set marker`() {
        val r = parse("baja 5")
        assertEquals(VoiceSetType.NORMAL, draft(r).setType)
    }

    // --- Multi-hypothesis selection ---

    @Test
    fun `does not trust first hypothesis`() {
        val r = parseCandidates(
            listOf("por 8", "80 por 8"),
            machines, routines, "Press de banca", previous
        )
        val d = draft(r)
        assertEquals(80.0, d.weightKg!!, 0.001)
        assertEquals(listOf(8), d.repsPerSet)
    }

    @Test
    fun `junk first hypothesis rejected in favour of valid second`() {
        val r = parseCandidates(
            listOf("series de ocho", "80 por 8"),
            machines, routines, "Press de banca", previous
        )
        assertEquals(80.0, draft(r).weightKg!!, 0.001)
    }

    @Test
    fun `alternates are exposed for the confirmation card`() {
        val r = parseCandidates(
            listOf("80 por 8", "60 por 10"),
            machines, routines, "Press de banca", previous
        )
        assertTrue(r.drafts.first().alternates.isNotEmpty())
    }

    // --- Global fuzzy matching / safety ---

    @Test
    fun `fuzzy spanish typo matches exercise`() {
        // Multi-word names with one typo match fuzzy; a lone token next to
        // numbers is rejected instead of guessed, to protect the log.
        val r = parse("pres de banca 80 por 8", current = null)
        assertEquals("Press de banca", draft(r).exercise)
        assertEquals(80.0, draft(r).weightKg!!, 0.001)
    }

    @Test
    fun `never guesses an exercise when none is open`() {
        val r = parse("80 por 8", current = null)
        val d = draft(r)
        assertTrue(d.exercise.isBlank())
        assertTrue(d.flags.any { it == "Exercise not recognized" })
    }

    @Test
    fun `missing reps is flagged not invented`() {
        val r = parse("80")
        val d = draft(r)
        assertEquals(80.0, d.weightKg!!, 0.001)
        assertNull(d.repsPerSet)
        assertTrue(d.flags.any { it == "Missing reps" })
        assertFalse(d.complete)
    }

    @Test
    fun `missing weight is flagged`() {
        val r = parse("por 8")
        val d = draft(r)
        assertNull(d.weightKg)
        assertTrue(d.flags.any { it == "Missing weight" })
        assertFalse(d.complete)
    }

    @Test
    fun `zero weight is flagged suspicious`() {
        val r = parse("0 por 8")
        val d = draft(r)
        assertEquals(0.0, d.weightKg!!, 0.001)
        assertTrue(d.flags.any { it == "Suspicious weight" })
        assertFalse(r.complete)
    }

    @Test
    fun `empty candidates returns no draft`() {
        val r = parseCandidates(emptyList(), machines, routines, "Press de banca", previous)
        assertTrue(r.drafts.isEmpty())
        assertFalse(r.complete)
    }
}












