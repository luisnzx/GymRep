package com.example.gymtracker.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class LocaleNumbersTest {

    private val es = Locale("es", "ES")
    private val en = Locale("en", "US")

    @Test
    fun `integer grouping follows locale`() {
        assertEquals("6.848", LocaleNumbers.integer(es, 6848L))
        assertEquals("6,848", LocaleNumbers.integer(en, 6848L))
    }

    @Test
    fun `decimal separator follows locale`() {
        assertEquals("5,14", LocaleNumbers.decimal(es, 5.14, 2))
        assertEquals("5.14", LocaleNumbers.decimal(en, 5.14, 2))
    }

    @Test
    fun `distance never mixes separators`() {
        assertEquals("5,14 km", LocaleNumbers.distanceKm(es, 5.14))
        assertEquals("5.14 km", LocaleNumbers.distanceKm(en, 5.14))
    }

    @Test
    fun `steps and kcal use integer grouping`() {
        assertEquals("6.848 pasos", LocaleNumbers.steps(es, 6848L) + " pasos")
        assertEquals("6,848 steps", LocaleNumbers.steps(en, 6848L) + " steps")
        assertEquals("3.600 kcal", LocaleNumbers.kcal(es, 3600L))
        assertEquals("3,600 kcal", LocaleNumbers.kcal(en, 3600L))
    }

    @Test
    fun `kg drops decimals for whole kilos and keeps one for half kilos`() {
        assertEquals("60 kg", LocaleNumbers.kg(es, 60.0))
        assertEquals("60 kg", LocaleNumbers.kg(en, 60.0))
        assertEquals("60,5 kg", LocaleNumbers.kg(es, 60.5))
        assertEquals("60.5 kg", LocaleNumbers.kg(en, 60.5))
    }

    @Test
    fun `one locale never mixes separators in a single string`() {
        assertEquals("6.848", LocaleNumbers.steps(es, 6848L))
        assertEquals("6,848", LocaleNumbers.steps(en, 6848L))
        assertEquals("60 kg", LocaleNumbers.kg(es, 60.0))
        assertEquals("60 kg", LocaleNumbers.kg(en, 60.0))
        assertEquals("5,14 km", LocaleNumbers.distanceKm(es, 5.14))
        assertEquals("5.14 km", LocaleNumbers.distanceKm(en, 5.14))
        // ES grouping is a dot and the decimal separator is a comma; EN is the reverse.
        assertFalse("ES distance must not use a dot decimal", LocaleNumbers.distanceKm(es, 5.14).contains('.'))
        assertFalse("EN distance must not use a comma decimal", LocaleNumbers.distanceKm(en, 5.14).contains(','))
    }

    private fun assertFalse(message: String, condition: Boolean) {
        org.junit.Assert.assertFalse(message, condition)
    }
}