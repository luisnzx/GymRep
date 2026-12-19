package com.example.gymtracker.ui

import java.util.Locale

/**
 * Pure helpers for the training tools: plate math, warm-up ramp and the
 * progression suggestion. No Android/Compose imports so they can be unit tested.
 */
object TrainingMath {

    const val BAR_KG = 20
    private val PLATE_STEPS = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5)
    const val DEFAULT_TOP_REPS = 12

    data class PlatePlan(
        val barKg: Int,
        val perSideKg: Double,
        val plates: List<Double>,
        val summary: String
    )

    private fun fmt(kg: Double): String =
        if (kg % 1.0 == 0.0) kg.toInt().toString() else String.format(Locale.US, "%.1f", kg)

    /** Plates per side for a barbell load. Returns a plain message for light loads. */
    fun platePlan(totalKg: Int): PlatePlan {
        if (totalKg <= BAR_KG) {
            return PlatePlan(totalKg, 0.0, emptyList(), "Sin discos (barra o mancuerna ligera)")
        }
        val perSide = (totalKg - BAR_KG) / 2.0
        var remaining = perSide
        val used = mutableListOf<Double>()
        for (plate in PLATE_STEPS) {
            while (remaining + 0.001 >= plate) {
                used.add(plate)
                remaining -= plate
            }
        }
        val summary = if (used.isEmpty()) {
            "Barra de ${BAR_KG} kg"
        } else {
            used.joinToString(" + ") { fmt(it) } + " por lado"
        }
        return PlatePlan(BAR_KG, perSide, used, summary)
    }

    /** 40/60/80% ramp with fixed reps; only for loads that need a bar. */
    fun warmUpRamp(totalKg: Int): List<Triple<Int, Int, String>> {
        if (totalKg < BAR_KG + 10) return emptyList()
        val steps = listOf(0.4 to 5, 0.6 to 5, 0.8 to 3)
        return steps.mapIndexed { index, (fraction, reps) ->
            val weight = ((totalKg * fraction) / 2.5).roundToHalf() * 2.5
            Triple(weight.toInt(), reps, if (index == steps.lastIndex) "Último calentamiento" else "Calentamiento")
        }
    }

    private fun Double.roundToHalf(): Double = Math.round(this * 2.0) / 2.0

    /**
     * Suggests the next load when the last set reached the top of the rep range.
     * Weights are stored as whole kilograms, so jumps are +2 / +5 kg.
     */
    fun suggestNextWeight(currentKg: Int, lastReps: Int, topReps: Int = DEFAULT_TOP_REPS): Int? {
        if (currentKg <= 0 || lastReps < topReps) return null
        return if (currentKg >= 60) currentKg + 5 else currentKg + 2
    }

    fun formatDuration(totalSeconds: Int): String {
        val m = totalSeconds / 60
        val s = totalSeconds % 60
        return "%d:%02d".format(m, s)
    }
}
