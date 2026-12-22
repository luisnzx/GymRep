package com.example.gymtracker.data

import com.example.gymtracker.entities.UserEntity

data class HealthEstimates(
    val bmi: Double?,
    val bmr: Double?,
    val tdee: Double?,
    val target: Double?,
    val proteinMin: Double?,
    val proteinMax: Double?
)

/**
 * Rough energy estimates. Mifflin-St Jeor for BMR, standard activity factors,
 * and a small goal adjustment. These are planning numbers, not medical advice.
 */
object HealthMath {
    private fun goalKey(raw: String?): String = when (raw?.lowercase()?.trim()) {
        "muscle", "build muscle", "aumentar músculo", "aumentar fuerza", "hipertrofia" -> "muscle"
        "fat_loss", "lose fat", "perder grasa", "cut" -> "fat_loss"
        "endurance", "resistencia" -> "endurance"
        else -> "maintain"
    }

    fun estimates(user: UserEntity): HealthEstimates {
        val weight = user.weightKg
        val height = user.heightCm?.toDouble()
        val age = user.age
        val bmi = if (weight != null && height != null && height > 0) {
            val meters = height / 100.0
            weight / (meters * meters)
        } else null

        if (weight == null || height == null || age == null || age < 16) {
            return HealthEstimates(bmi, null, null, null, null, null)
        }

        val base = 10 * weight + 6.25 * height - 5 * age
        val bmr = if (user.sex == "male") base + 5 else base - 161
        val factor = when (user.activityLevel) {
            "light" -> 1.375
            "moderate" -> 1.55
            "active" -> 1.725
            else -> 1.2
        }
        val tdee = bmr * factor
        val rawGoal = user.fitnessGoal?.lowercase().orEmpty()
        val adjustment = when {
            rawGoal.contains("weight_loss", true) || rawGoal.contains("lose weight", true) || rawGoal.contains("perder", true) || rawGoal.contains("grasa", true) -> -400.0
            rawGoal.contains("endurance", true) || rawGoal.contains("resistencia", true) -> 200.0
            rawGoal.contains("muscle", true) || rawGoal.contains("masa", true) || rawGoal.contains("fuerza", true) -> 250.0
            else -> 0.0
        }
        return HealthEstimates(
            bmi = bmi,
            bmr = bmr,
            tdee = tdee,
            target = tdee + adjustment,
            proteinMin = weight * 1.6,
            proteinMax = weight * 2.2
        )
    }
}
