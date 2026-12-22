package com.example.gymtracker.beta25

import com.example.gymtracker.entities.WorkoutSetEntity

/**
 * Optional RPE/RIR. Defaults to null (unknown) and the UI toggle is OFF by
 * default, so the logging sheet stays clean. Out-of-range values are rejected
 * (nulled) rather than stored. RPE/RIR never change the Epley e1RM used for PRs.
 */
object RpeRir {

    const val RPE_MIN = 6
    const val RPE_MAX = 10
    const val RIR_MIN = 0
    const val RIR_MAX = 4

    data class Entry(val rpe: Int? = null, val rir: Int? = null)

    fun entry(rpe: Int?, rir: Int?): Entry = Entry(
        rpe = rpe?.takeIf { it in RPE_MIN..RPE_MAX },
        rir = rir?.takeIf { it in RIR_MIN..RIR_MAX }
    )

    fun isValid(rpe: Int?, rir: Int?): Boolean = when {
        rpe != null && rpe !in RPE_MIN..RPE_MAX -> false
        rir != null && rir !in RIR_MIN..RIR_MAX -> false
        else -> true
    }

    fun e1rmEpleyKg(weightKg: Double, reps: Int): Double {
        if (reps <= 0 || weightKg <= 0.0) return 0.0
        return weightKg * (1.0 + reps / 30.0)
    }

    fun fromSet(set: WorkoutSetEntity): Entry = entry(
        rpe = set.rpe?.takeIf { it in RPE_MIN..RPE_MAX },
        rir = set.rir?.takeIf { it in RIR_MIN..RIR_MAX }
    )
}