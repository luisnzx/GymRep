package com.example.gymtracker.ui

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

/**
 * WCAG 2.x relative luminance for sRGB [Color] components (0..1).
 * Pure Kotlin so it can be unit-tested without Android.
 */
internal fun Color.luminance(): Float {
    fun linearize(channel: Float): Float =
        if (channel <= 0.03928f) channel / 12.92f else ((channel + 0.055f) / 1.055f).pow(2.4f)
    return 0.2126f * linearize(red) + 0.7152f * linearize(green) + 0.0722f * linearize(blue)
}

/** WCAG contrast ratio between two colors, 1:1 (identical) to 21:1 (black on white). */
internal fun contrastRatio(first: Color, second: Color): Float {
    val a = first.luminance()
    val b = second.luminance()
    val lighter = maxOf(a, b)
    val darker = minOf(a, b)
    return (lighter + 0.05f) / (darker + 0.05f)
}

/**
 * Picks black or white ink for [background] based on measured luminance, so a
 * button can never keep a hardcoded foreground that collides with its container.
 */
fun contentColorFor(background: Color): Color =
    if (contrastRatio(background, Color.White) >= contrastRatio(background, Color.Black)) Color.White else Color.Black