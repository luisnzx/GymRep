package com.example.gymtracker.ui

/**
 * Visual styles the user can pick in Profile → Diseño.
 * All designs keep the same layout, data and behaviour; only tokens (colour,
 * typography, shape) change. CLASSIC is the original look and the default.
 */
enum class DesignTheme(val pref: String, val es: String, val en: String) {
    CLASSIC("classic", "Clásico", "Classic"),
    ONYX("onyx", "Onyx", "Onyx"),
    PAPER("paper", "Papel", "Paper"),
    MONO("mono", "Mono", "Mono");

    companion object {
        fun fromPref(value: String?): DesignTheme =
            values().firstOrNull { it.pref == value } ?: CLASSIC
    }
}