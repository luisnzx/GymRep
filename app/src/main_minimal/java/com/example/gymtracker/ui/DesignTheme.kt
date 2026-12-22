package com.example.gymtracker.ui

import androidx.compose.ui.graphics.Color

/**
 * Visual styles the user can pick in Profile → Diseño.
 * All designs keep the same layout, data and behaviour; only tokens (colour,
 * typography, shape) change. CARMESI is the default high-contrast crimson /
 * chrome / black editorial look. "Clásico" was removed: its pref migrates to
 * CARMESI so existing installs never crash and never fall back to orange.
 * "neutral" and unknown values keep falling back to OBSIDIANA.
 */
enum class DesignTheme(
    val pref: String,
    val es: String,
    val en: String,
    val swatch: Color
) {
    CARMESI("carmesi", "Carmesí", "Crimson", Color(0xFFD41111)),
    ONYX("onyx", "Onyx", "Onyx", Color(0xFFD8FF3E)),
    PAPER("paper", "Papel", "Paper", Color(0xFFD6492B)),
    MONO("mono", "Mono", "Mono", Color(0xFFD4FF3A)),
    OBSIDIANA("obsidiana", "Obsidiana", "Obsidian", Color(0xFFF2F2F2));

    companion object {
        /** Legacy "classic" (and ASCII variants) maps to the new default theme. */
        private const val LEGACY_CLASSIC = "classic"

        fun fromPref(value: String?): DesignTheme = when {
            value == null -> CARMESI
            value.equals(LEGACY_CLASSIC, ignoreCase = true) ||
                value.equals("clasico", ignoreCase = true) -> CARMESI
            value.equals("neutral", ignoreCase = true) -> OBSIDIANA
            else -> values().firstOrNull { it.pref == value } ?: OBSIDIANA
        }
    }
}