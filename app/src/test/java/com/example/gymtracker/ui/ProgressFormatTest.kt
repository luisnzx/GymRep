package com.example.gymtracker.ui

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class ProgressFormatTest {

    private val originalTimeZone = TimeZone.getDefault()
    private val originalLocale = Locale.getDefault()

    @Before
    fun setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.ENGLISH)
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTimeZone)
        Locale.setDefault(originalLocale)
        AppLanguageState.english = false
    }

    private fun utcDate(year: Int, month: Int, day: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.clear()
        calendar.set(year, month, day, 0, 0, 0)
        return calendar.timeInMillis
    }

    @Test
    fun englishNumbersUseCommaGrouping() {
        AppLanguageState.english = true
        assertEquals("10,440 kg", formatKg(10_440L))
        assertEquals("1,800 kg", formatKg(1_800L))
    }

    @Test
    fun spanishNumbersUseDots() {
        AppLanguageState.english = false
        assertEquals("10.440 kg", formatKg(10_440L))
        assertEquals("1.800 kg", formatKg(1_800L))
    }

    @Test
    fun englishDateUsesEnglishMonth() {
        AppLanguageState.english = true
        assertEquals("22 Dec 2026", formatDate(utcDate(2026, Calendar.DECEMBER, 22)))
    }

    @Test
    fun spanishDateUsesSpanishMonth() {
        AppLanguageState.english = false
        assertEquals("22 dic 2026", formatDate(utcDate(2026, Calendar.DECEMBER, 22)))
    }

    @Test
    fun englishSheetKeysExist() {
        assertEquals("Estimated 1RM", EnglishStrings["Estimado 1RM"])
        assertEquals("Volume per set", EnglishStrings["Volumen por sesión"])
        assertEquals("Best set ever", EnglishStrings["Mejor serie histórica"])
        assertEquals("Log set", EnglishStrings["Registrar serie"])
        assertEquals("Share summary", EnglishStrings["Compartir resumen"])
        assertEquals("1RM: %s · Volume: %s", EnglishStrings["1RM: %s · Volumen: %s"])
    }
}