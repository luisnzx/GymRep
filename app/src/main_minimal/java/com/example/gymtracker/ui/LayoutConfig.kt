package com.example.gymtracker.ui

import android.content.SharedPreferences
import kotlin.math.abs
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Structural layout tokens for Phase 1. Persisted in the "gym_tracker"
 * SharedPreferences and exposed through [LocalLayoutConfig]; the Profile editor
 * (Phase 2) only needs to call [LayoutConfigStore.save] and recompose.
 *
 * Strict enums, no reflection, no brittle string keys beyond the pref names.
 */
enum class LayoutPreset(val pref: String) {
    EQUILIBRADO("equilibrado"),
    EDITORIAL("editorial"),
    COMPACTO("compacto"),
    ENFOQUE("enfoque");
}

enum class CardStyle(val pref: String) {
    SURFACE("surface"),
    OUTLINED("outlined"),
    DIVIDER_LIST("divider_list");
}

enum class CornerStyle(val dp: Int) {
    SHARP(6),
    SOFT(10),
    ROUNDED(20);
}

enum class UiDensity(val scale: Float) {
    COMPACT(0.9f),
    NORMAL(1f);
}

enum class RoutineCardStyle(val pref: String) {
    THUMBNAILS("thumbnails"),
    LIST("list");
}

enum class HomeSection {
    PLAN,
    TODAY_SESSION,
    STATS_ROW,
    LAST_SESSION,
    FEATURED_EXERCISES;
}

data class LayoutConfig(
    val preset: LayoutPreset = LayoutPreset.EQUILIBRADO,
    val cardStyle: CardStyle = CardStyle.SURFACE,
    val corners: CornerStyle = CornerStyle.SOFT,
    val density: UiDensity = UiDensity.NORMAL,
    val routineCards: RoutineCardStyle = RoutineCardStyle.THUMBNAILS,
    val homeSections: List<HomeSection> = HomeSection.entries,
    val enabledSections: Set<HomeSection> = HomeSection.entries.toSet()
) {
    val cardRadius: Dp get() = corners.dp.dp


    val buttonRadius: Dp get() = when (corners) {
        CornerStyle.SHARP -> 6.dp
        CornerStyle.SOFT -> 10.dp
        CornerStyle.ROUNDED -> 12.dp
    }

    val chipRadius: Dp get() = (cardRadius.value - 2f).coerceAtLeast(6f).dp

    val densityScale: Float get() = density.scale

    val isCompact: Boolean get() = density == UiDensity.COMPACT

    /** Vertical rhythm between Home modules: the editorial preset is deliberately airy. */
    val sectionSpacing: Dp get() = when (cardStyle) {
        CardStyle.DIVIDER_LIST -> 20.dp
        CardStyle.OUTLINED -> 14.dp
        CardStyle.SURFACE -> 12.dp
    }

    /** Corner radius used by routine rows and list separators (0 for divider lists). */
    val listRadius: Dp get() = when (cardStyle) {
        CardStyle.DIVIDER_LIST -> 0.dp
        else -> cardRadius
    }

    fun isEnabled(section: HomeSection): Boolean = section in enabledSections

    /** Moves [section] by [delta] (-1 up / +1 down) with bounds guards. */
    fun moveSection(section: HomeSection, delta: Int): LayoutConfig {
        val list = homeSections.toMutableList()
        val index = list.indexOf(section)
        if (index < 0) return this
        val target = (index + delta).coerceIn(0, list.lastIndex)
        if (target == index) return this
        list.removeAt(index)
        list.add(target, section)
        return copy(homeSections = list)
    }

    companion object {
        val DEFAULT = LayoutConfig()

        fun fromPreset(preset: LayoutPreset): LayoutConfig = when (preset) {
            LayoutPreset.EQUILIBRADO -> DEFAULT
            LayoutPreset.EDITORIAL -> DEFAULT.copy(
                preset = LayoutPreset.EDITORIAL,
                cardStyle = CardStyle.DIVIDER_LIST,
                corners = CornerStyle.SHARP,
                density = UiDensity.NORMAL,
                routineCards = RoutineCardStyle.LIST,
                homeSections = listOf(HomeSection.PLAN, HomeSection.TODAY_SESSION),
                enabledSections = setOf(HomeSection.PLAN, HomeSection.TODAY_SESSION)
            )
            LayoutPreset.COMPACTO -> DEFAULT.copy(
                preset = LayoutPreset.COMPACTO,
                cardStyle = CardStyle.OUTLINED,
                corners = CornerStyle.SHARP,
                density = UiDensity.COMPACT,
                routineCards = RoutineCardStyle.LIST,
                homeSections = listOf(HomeSection.TODAY_SESSION, HomeSection.STATS_ROW, HomeSection.LAST_SESSION),
                enabledSections = setOf(HomeSection.TODAY_SESSION, HomeSection.STATS_ROW, HomeSection.LAST_SESSION)
            )
            LayoutPreset.ENFOQUE -> DEFAULT.copy(
                preset = LayoutPreset.ENFOQUE,
                cardStyle = CardStyle.SURFACE,
                corners = CornerStyle.ROUNDED,
                density = UiDensity.NORMAL,
                routineCards = RoutineCardStyle.THUMBNAILS,
                homeSections = listOf(HomeSection.TODAY_SESSION, HomeSection.PLAN, HomeSection.LAST_SESSION),
                enabledSections = setOf(HomeSection.TODAY_SESSION, HomeSection.PLAN, HomeSection.LAST_SESSION)
            )
        }

        fun load(prefs: SharedPreferences): LayoutConfig {
            val preset = runCatching { LayoutPreset.valueOf(prefs.getString("layout_preset", null) ?: "equilibrado") }
                .getOrElse { LayoutPreset.EQUILIBRADO }
            val cardStyle = runCatching { CardStyle.valueOf(prefs.getString("layout_card_style", null) ?: "surface") }
                .getOrElse { CardStyle.SURFACE }
            val corners = runCatching {
                val wanted = prefs.getInt("layout_corners", 10)
                CornerStyle.entries.minByOrNull { abs(it.dp - wanted) } ?: CornerStyle.SOFT
            }.getOrElse { CornerStyle.SOFT }
            val density = runCatching { UiDensity.entries.firstOrNull { it.scale == prefs.getFloat("layout_density", 1f) } ?: UiDensity.NORMAL }
                .getOrElse { UiDensity.NORMAL }
            val routineCards = runCatching { RoutineCardStyle.valueOf(prefs.getString("layout_routine_cards", null) ?: "thumbnails") }
                .getOrElse { RoutineCardStyle.THUMBNAILS }
            val sections = prefs.getString("layout_sections", null)
                ?.split(',')
                ?.mapNotNull { runCatching { HomeSection.valueOf(it.trim()) }.getOrNull() }
                ?.filter { it in HomeSection.entries }
                ?: HomeSection.entries.toList()
            val enabled = prefs.getString("layout_enabled", null)
                ?.split(',')
                ?.mapNotNull { runCatching { HomeSection.valueOf(it.trim()) }.getOrNull() }
                ?.toSet()
                ?: sections.toSet()
            return LayoutConfig(
                preset = preset,
                cardStyle = cardStyle,
                corners = corners,
                density = density,
                routineCards = routineCards,
                homeSections = sections,
                enabledSections = enabled
            )
        }

        fun save(prefs: SharedPreferences, config: LayoutConfig) {
            prefs.edit()
                .putString("layout_preset", config.preset.pref)
                .putString("layout_card_style", config.cardStyle.pref)
                .putInt("layout_corners", config.corners.dp)
                .putFloat("layout_density", config.density.scale)
                .putString("layout_routine_cards", config.routineCards.pref)
                .putString("layout_sections", config.homeSections.joinToString(",") { it.name })
                .putString("layout_enabled", config.enabledSections.joinToString(",") { it.name })
                .apply()
        }
    }
}

val LocalLayoutConfig = staticCompositionLocalOf { LayoutConfig.DEFAULT }