package com.example.gymtracker.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.min

/**
 * Colour and geometry tokens for the muscular map.
 *
 * The map is a data visualisation, not a screen surface, but its "no data" base
 * still has to be readable: a silhouette that blends into its container turns
 * the whole card into a black slab. Every pair below is checked by
 * [MuscleMapArtTest] so the base body can never drift back into the background.
 */
internal data class MuscleMapToneSet(
    val container: Color,
    val silhouetteFill: Color,
    val silhouetteEdge: Color,
    val untrained: Color,
    val low: Color,
    val medium: Color,
    val high: Color,
    val peak: Color
) {
    fun forLevel(level: Int): Color = when (level) {
        0 -> untrained
        1 -> low
        2 -> medium
        3 -> high
        else -> peak
    }
}

internal object MuscleMapPalette {
    /**
     * Minimum difference in relative luminance between the base body and its
     * container. 0.03 is a clearly visible step on an OLED panel, where two
     * colours that are close in sRGB still read as one flat field.
     */
    const val MIN_BASE_LUMINANCE_DELTA = 0.03

    fun dark(): MuscleMapToneSet = MuscleMapToneSet(
        // These are deliberately lifted above pure black: with no data (or in
        // recovery mode with no records) every muscle falls back to
        // [untrained], and a near-black base on a near-black container reads as
        // a solid black slab. Luminance: container ~0.008, silhouette ~0.086,
        // untrained ~0.115.
        container = Color(0xFF151813),
        silhouetteFill = Color(0xFF4E5447),
        silhouetteEdge = Color(0xFF9AA08C),
        untrained = Color(0xFF5E6557),
        low = Color(0xFF2F6FB5),
        medium = Color(0xFF4C9A5A),
        high = Color(0xFFC08A2E),
        peak = Color(0xFFE05A3C)
    )

    fun light(): MuscleMapToneSet = MuscleMapToneSet(
        container = Color(0xFFE7E4DA),
        silhouetteFill = Color(0xFFFCFAF4),
        silhouetteEdge = Color(0xFF6E6C60),
        untrained = Color(0xFFCFCABD),
        low = Color(0xFF2F6FB5),
        medium = Color(0xFF3F8F4E),
        high = Color(0xFFB9821F),
        peak = Color(0xFFC2412C)
    )

    fun forDark(dark: Boolean): MuscleMapToneSet = if (dark) dark() else light()

    /** sRGB relative luminance (WCAG 2.x formula), 0.0 = black, 1.0 = white. */
    fun relativeLuminance(color: Color): Double {
        fun channel(value: Float): Double {
            val c = value.toDouble()
            return if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(color.red) +
            0.7152 * channel(color.green) +
            0.0722 * channel(color.blue)
    }

    fun luminanceDelta(a: Color, b: Color): Double = abs(relativeLuminance(a) - relativeLuminance(b))
}

/** Normalized artwork space: 100 x 178 units, independent of canvas pixels. */
internal const val MAP_ART_WIDTH = 100f
internal const val MAP_ART_HEIGHT = 178f
private const val MAP_PADDING = 8f
private const val MAP_MIN_SCALE = 0.01f
private const val MAP_MAX_SCALE = 100f

internal data class ArtRect(val scale: Float, val left: Float, val top: Float) {
    fun toArt(x: Float, y: Float): Offset = Offset((x - left) / scale, (y - top) / scale)
}

/**
 * Maps the 100 x 178 artwork into a canvas while preserving aspect ratio and
 * centering it. The result always fits inside the canvas (the artwork is scaled
 * from the available space, never zoomed in), so the silhouette cannot be
 * pushed off-screen by an odd size.
 */
internal fun artRect(
    canvasWidth: Float,
    canvasHeight: Float,
    artWidth: Float = MAP_ART_WIDTH,
    artHeight: Float = MAP_ART_HEIGHT,
    padding: Float = MAP_PADDING
): ArtRect {
    val w = if (canvasWidth.isFinite() && canvasWidth > 0f) canvasWidth else 1f
    val h = if (canvasHeight.isFinite() && canvasHeight > 0f) canvasHeight else 1f
    val availableW = (w - padding * 2f).coerceAtLeast(1f)
    val availableH = (h - padding * 2f).coerceAtLeast(1f)
    val scale = min(availableW / artWidth, availableH / artHeight).coerceIn(MAP_MIN_SCALE, MAP_MAX_SCALE)
    // Never let the artwork exceed the canvas: tiny or degenerate measurements
    // would otherwise push the figure off-screen (negative left/top).
    val drawW = min(artWidth * scale, w)
    val drawH = min(artHeight * scale, h)
    return ArtRect(scale, (w - drawW) / 2f, (h - drawH) / 2f)
}