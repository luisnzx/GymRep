package com.example.gymtracker.data

import com.example.gymtracker.entities.UserEntity
import com.example.gymtracker.ui.GoalKey
import com.example.gymtracker.ui.goalKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthMathTest {

    @Test
    fun estimatesForMaleModerateMuscleGoal() {
        val user = UserEntity(
            id = 1L,
            email = "test@example.com",
            name = "Test",
            phone = null,
            avatarUrl = null,
            heightCm = 175,
            weightKg = 70.0,
            age = 30,
            sex = "male",
            activityLevel = "moderate",
            fitnessGoal = "muscle"
        )
        val estimates = HealthMath.estimates(user)

        assertNotNull(estimates.bmi)
        assertNotNull(estimates.bmr)
        assertNotNull(estimates.tdee)
        assertNotNull(estimates.target)

        assertEquals(70.0 / (1.75 * 1.75), estimates.bmi!!, 0.01)
        // Mifflin-St Jeor: 10*70 + 6.25*175 - 5*30 + 5
        assertEquals(1648.75, estimates.bmr!!, 0.01)
        // Moderate activity factor 1.55, plus 250 for muscle gain.
        assertEquals(1648.75 * 1.55, estimates.tdee!!, 0.01)
        assertEquals(1648.75 * 1.55 + 250.0, estimates.target!!, 0.01)
        assertEquals(112.0, estimates.proteinMin!!, 0.001)
        assertEquals(154.0, estimates.proteinMax!!, 0.001)
    }

    @Test
    fun handlesBuildMuscleLabelAndMissingData() {
        val user = UserEntity(
            id = 2L,
            email = "test2@example.com",
            name = "Test",
            phone = null,
            avatarUrl = null,
            heightCm = 170,
            weightKg = 80.0,
            age = 25,
            sex = "female",
            activityLevel = "light",
            fitnessGoal = "Build muscle"
        )
        val estimates = HealthMath.estimates(user)
        // Female BMR: 10*80 + 6.25*170 - 5*25 - 161 = 1576.5
        assertEquals(1576.5 * 1.375 + 250.0, estimates.target!!, 0.01)

        val empty = HealthMath.estimates(UserEntity(id = 3L, email = "x@y.z", name = "X", phone = null, avatarUrl = null))
        assertNull(empty.bmi)
        assertNull(empty.tdee)
        assertNull(empty.target)
    }

    @Test
    fun fatLossFromCanonicalKeyAppliesDeficit() {
        val e = HealthMath.estimates(
            UserEntity(id = 4L, email = "f@x.y", name = "F", phone = null, avatarUrl = null, weightKg = 90.0, heightCm = 185, age = 40, sex = "female", activityLevel = "light", fitnessGoal = "weight_loss")
        )
        assertEquals(e.tdee!! - 400.0, e.target!!, 0.01)
        assertTrue(e.target!! < e.tdee!!)
    }

    @Test
    fun goalKeyUnderstandsCanonicalKeys() {
        assertEquals(GoalKey.LOSE_FAT, goalKey("weight_loss"))
        assertEquals(GoalKey.LOSE_FAT, goalKey("Lose weight"))
        assertEquals(GoalKey.LOSE_FAT, goalKey("perder grasa"))
        assertEquals(GoalKey.GAIN, goalKey("muscle"))
        assertEquals(GoalKey.GAIN, goalKey("Build muscle"))
        assertEquals(GoalKey.ENDURANCE, goalKey("endurance"))
        assertEquals(GoalKey.UNKNOWN, goalKey(null))
    }
}
