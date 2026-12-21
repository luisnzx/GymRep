package com.example.gymtracker.ui

import androidx.compose.ui.graphics.Color

/**
 * Visual styles the user can pick in Profile → Diseño.
 * All designs keep the same layout, data and behaviour; only tokens (colour,
 * typography, shape) change. OBSIDIANA is the default high-contrast dark look.
 * Stored "neutral" preferences fall back to OBSIDIANA.
 */
enum class DesignTheme(
    val pref: String,
    val es: String,
    val en: String,
    val swatch: Color
) {
    CLASSIC("classic", "Clásico", "Classic", Color(0xFFFF6B35)),
    ONYX("onyx", "Onyx", "Onyx", Color(0xFFD8FF3E)),
    PAPER("paper", "Papel", "Paper", Color(0xFFD6492B)),
    MONO("mono", "Mono", "Mono", Color(0xFFD4FF3A)),
    OBSIDIANA("obsidiana", "Obsidiana", "Obsidian", Color(0xFFF2F2F2));

    companion object {
        fun fromPref(value: String?): DesignTheme =
            values().firstOrNull { it.pref == value } ?: OBSIDIANA
    }
}