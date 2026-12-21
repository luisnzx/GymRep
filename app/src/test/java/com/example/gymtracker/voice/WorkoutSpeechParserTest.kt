package com.example.gymtracker.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutSpeechParserTest {
    private val machines = listOf(
        "Press de banca",
        "Sentadilla con barra",
        "Jalón al pecho",
        "Prensa de piernas"
    )
    private val routines = listOf(
        "Torso" to listOf("Press de banca", "Jalón al pecho"),
        "Piernas" to listOf("Sentadilla con barra", "Prensa de piernas")
    )

    private fun parse(text: String, current: String? = null) =
        WorkoutSpeechParser.parse(text, machines, routines, current)

    private fun assertEntry(entry: ParsedSet, exercise: String, weight: Int, reps: List<Int>) {
        assertEquals(exercise, entry.exercise)
        assertEquals(weight, entry.weightKg)
        assertEquals(reps, entry.repsPerSet)
    }

    @Test
    fun `weight units and full sentence`() {
        val r = parse("he hecho press de banca 80 kilos 10 repeticiones 3 series")
        assertTrue(r.complete)
        assertEquals(1, r.entries.size)
        assertEntry(r.entries.first(), "Press de banca", 80, listOf(10, 10, 10))
    }

    @Test
    fun `digits and kg shorthand`() {
        val r = parse("press de banca 80kg 8 reps 3 sets")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Press de banca", 80, listOf(8, 8, 8))
    }

    @Test
    fun `bare numbers with current exercise`() {
        val r = parse("80 10 3", current = "Press de banca")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Press de banca", 80, listOf(10, 10, 10))
    }

    @Test
    fun `number words`() {
        val r = parse("press de banca ochenta kilos diez repeticiones tres series")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Press de banca", 80, listOf(10, 10, 10))
    }

    @Test
    fun `tens with y`() {
        val r = parse("press de banca cincuenta kilos doce repeticiones cuatro series")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Press de banca", 50, listOf(12, 12, 12, 12))
    }

    @Test
    fun `multiple exercises separated by and`() {
        val r = parse("press de banca 80 10 3 y jalon al pecho 60 10 3")
        assertTrue(r.complete)
        assertEquals(2, r.entries.size)
        assertEntry(r.entries[0], "Press de banca", 80, listOf(10, 10, 10))
        assertEntry(r.entries[1], "Jalón al pecho", 60, listOf(10, 10, 10))
    }

    @Test
    fun `per set reps`() {
        val r = parse("press de banca 80 kilos 10 8 6 3 series")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Press de banca", 80, listOf(10, 8, 6))
    }

    @Test
    fun `bodyweight with only reps and sets`() {
        val r = parse("flexiones 10 reps 3 series", current = "Dips")
        // No machine named flexiones, so the current machine is used.
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Dips", 0, listOf(10, 10, 10))
    }

    @Test
    fun `missing data is incomplete`() {
        val r = parse("press de banca")
        assertFalse(r.complete)
        assertTrue(r.entries.isEmpty() || r.entries.first().repsPerSet.isEmpty())
    }

    @Test
    fun `unknown phrase without current exercise is incomplete`() {
        val r = parse("hoy entrené mucho")
        assertFalse(r.complete)
        assertTrue(r.entries.isEmpty())
        assertNull(r.routineName)
    }

    @Test
    fun `routine name is captured`() {
        val r = parse("rutina torso: press de banca 80 10 3 y jalon al pecho 60 10 3")
        assertTrue(r.complete)
        assertEquals("Torso", r.routineName)
        assertEquals(2, r.entries.size)
    }

    @Test
    fun `current machine fuzzy when only short name spoken`() {
        val r = parse("sentadilla 60 8 3", current = "Sentadilla con barra")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Sentadilla con barra", 60, listOf(8, 8, 8))
    }

    @Test
    fun `natural sentence from tts transcript`() {
        val r = parse("hecho sentadilla con barra ochenta kilos diez repeticiones entre series")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Sentadilla con barra", 80, listOf(10, 10, 10))
    }

    @Test
    fun `spoken tens with y and hundred`() {
        val r = parse("press de banca setenta y cinco kilos ocho repeticiones tres series")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Press de banca", 75, listOf(8, 8, 8))

        val cien = parse("press de banca cien kilos cinco repeticiones tres series")
        assertTrue(cien.complete)
        assertEntry(cien.entries.first(), "Press de banca", 100, listOf(5, 5, 5))
    }

    @Test
    fun `por and x separators`() {
        val por = parse("press de banca 80 por 8 3 series")
        assertTrue(por.complete)
        assertEntry(por.entries.first(), "Press de banca", 80, listOf(8, 8, 8))

        val x = parse("press de banca 60 x 12 3 series")
        assertTrue(x.complete)
        assertEntry(x.entries.first(), "Press de banca", 60, listOf(12, 12, 12))
    }

    @Test
    fun `bare exercise and two numbers use three sets`() {
        val r = parse("press banca 60 12")
        assertTrue(r.complete)
        assertEntry(r.entries.first(), "Press de banca", 60, listOf(12, 12, 12))
    }

    @Test
    fun `partial entries keep valid reps but are not reported complete`() {
        val r = parse("press de banca 80 kilos")
        assertFalse(r.complete)
        assertTrue(r.entries.isEmpty() || r.entries.first().repsPerSet.isEmpty())
    }
}