package com.example.gymtracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingValidationTest {

    @Test
    fun `valid profile with consent and sex passes`() {
        val validation = OnboardingValidation.validate("male", "70", "175", "30", true)
        assertTrue(validation.isValid)
        assertEquals(emptyList<ProfileFieldError>(), validation.errors)
    }

    @Test
    fun `female and other are accepted`() {
        assertTrue(OnboardingValidation.validate("female", "65", "165", "28", true).isValid)
        assertTrue(OnboardingValidation.validate("other", "80", "180", "40", true).isValid)
    }

    @Test
    fun `blank sex is allowed until a health field is filled`() {
        val validation = OnboardingValidation.validate("", "70", "175", "30", true)
        assertTrue(validation.isValid)
    }

    @Test
    fun `consent is required when any health field is present`() {
        val validation = OnboardingValidation.validate("male", "70", "", "", false)
        assertFalse(validation.isValid)
        assertTrue(validation.errors.contains(ProfileFieldError.CONSENT_REQUIRED))
    }

    @Test
    fun `no health data needs no consent`() {
        val validation = OnboardingValidation.validate("", "", "", "", false)
        assertTrue(validation.isValid)
    }

    @Test
    fun `weight outside range is rejected`() {
        val low = OnboardingValidation.validate("male", "20", "175", "30", true)
        assertFalse(low.isValid)
        assertTrue(low.errors.contains(ProfileFieldError.WEIGHT_RANGE))

        val high = OnboardingValidation.validate("male", "301", "175", "30", true)
        assertFalse(high.isValid)
        assertTrue(high.errors.contains(ProfileFieldError.WEIGHT_RANGE))
    }

    @Test
    fun `height and age ranges are enforced`() {
        val badHeight = OnboardingValidation.validate("male", "70", "119", "30", true)
        assertFalse(badHeight.isValid)
        assertTrue(badHeight.errors.contains(ProfileFieldError.HEIGHT_RANGE))

        val underAge = OnboardingValidation.validate("male", "70", "175", "15", true)
        assertFalse(underAge.isValid)
        assertTrue(underAge.errors.contains(ProfileFieldError.AGE_RANGE))

        val old = OnboardingValidation.validate("male", "70", "175", "121", true)
        assertFalse(old.isValid)
        assertTrue(old.errors.contains(ProfileFieldError.AGE_RANGE))
    }

    @Test
    fun `non numeric values are rejected`() {
        val validation = OnboardingValidation.validate("male", "seventy", "175", "30", true)
        assertFalse(validation.isValid)
        assertTrue(validation.errors.contains(ProfileFieldError.WEIGHT_RANGE))
    }

    @Test
    fun `invalid sex token is rejected but blank is not`() {
        assertFalse(OnboardingValidation.validate("male ", "70", "175", "30", true).isValid)
        assertTrue(OnboardingValidation.validate("", "70", "175", "30", true).isValid)
    }

    @Test
    fun `sex for map only accepts male and female`() {
        assertEquals("male", OnboardingValidation.sexForMap("male"))
        assertEquals("female", OnboardingValidation.sexForMap("female"))
        assertNull(OnboardingValidation.sexForMap("other"))
        assertNull(OnboardingValidation.sexForMap(null))
        assertNull(OnboardingValidation.sexForMap(""))
    }
}