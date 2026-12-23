package com.example.gymtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Profile → Diseño y estructura editor.
 *
 * The primary view is four tappable template cards, each with a live miniature
 * wireframe of the actual layout it produces. Tapping a card applies the whole
 * LayoutConfig bundle immediately (preset, card style, corners, density, routine
 * view and Home module order). Manual controls stay hidden behind a collapsed
 * accordion so regular users never meet abstract toggles.
 *
 * The title is localized in Spanish and English, the body scrolls, and the
 * "Listo" / "Done" action stays fixed while the content scrolls.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignEditorSheet(
    config: LayoutConfig,
    onConfigChange: (LayoutConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var showCustom by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localized("Diseño y estructura")) },
        text = {
            Column(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        localized("Elige una estructura"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LayoutPreset.entries.forEach { preset ->
                        TemplateCard(
                            preset = preset,
                            selected = config.preset == preset,
                            onSelect = { onConfigChange(LayoutConfig.fromPreset(preset)) }
                        )
                    }

                    if (showCustom) {
                        Text(
                            localized("Personalizar manualmente"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CustomControls(config = config, onConfigChange = onConfigChange)
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = { showCustom = !showCustom },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (showCustom) localized("Ocultar controles") else localized("Personalizar manualmente"))
                }
                TextButton(onClick = onDismiss) { Text(localized("Listo")) }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    )
}

@Composable
private fun TemplateCard(
    preset: LayoutPreset,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) scheme.primaryContainer else scheme.surface,
        border = BorderStroke(1.5.dp, if (selected) scheme.primary else scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        presetTitle(preset),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = localized("Activo"),
                            tint = scheme.primary
                        )
                    }
                }
                Text(
                    presetSubtitle(preset),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                LayoutMiniPreview(
                    preset = preset,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                        .padding(top = 8.dp)
                )
            }
        }
    }
}

private class MiniPalette(
    val fill: Color,
    val stroke: Color,
    val accent: Color,
    val ink: Color,
    val hero: Color
)

/**
 * Crisp wireframe of each preset, drawn with the live theme so the preview
 * matches the real screen in light/dark and every accent colour.
 */
@Composable
private fun LayoutMiniPreview(preset: LayoutPreset, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val palette = MiniPalette(
        fill = scheme.surfaceVariant,
        stroke = scheme.outline,
        accent = scheme.primary,
        ink = scheme.onSurfaceVariant.copy(alpha = 0.65f),
        hero = scheme.primary.copy(alpha = 0.16f)
    )

    Box(modifier = modifier) {
        when (preset) {
            LayoutPreset.EQUILIBRADO -> {
                // Surface cards, soft corners, thumbnails, airy rhythm.
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.hero)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniCard(palette, 10.dp, 22.dp, showThumbnail = true, barHeight = 5.dp, modifier = Modifier.weight(1f))
                        MiniCard(palette, 10.dp, 22.dp, showThumbnail = true, barHeight = 5.dp, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniCard(palette, 10.dp, 18.dp, showThumbnail = true, barHeight = 5.dp, modifier = Modifier.weight(1f))
                        MiniCard(palette, 10.dp, 18.dp, showThumbnail = true, barHeight = 5.dp, modifier = Modifier.weight(1f))
                    }
                }
            }

            LayoutPreset.EDITORIAL -> {
                // Flat divider list, sharp corners, text-only rows, airy gaps.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniListRow(palette, showThumbnail = false, barHeight = 6.dp, barWidth = 0.55f)
                    DividerRule(palette)
                    MiniListRow(palette, showThumbnail = false, barHeight = 5.dp, barWidth = 0.4f)
                    DividerRule(palette)
                    MiniListRow(palette, showThumbnail = false, barHeight = 5.dp, barWidth = 0.65f)
                    DividerRule(palette)
                    MiniListRow(palette, showThumbnail = false, barHeight = 5.dp, barWidth = 0.3f)
                }
            }

            LayoutPreset.COMPACTO -> {
                // Outlined cards, sharp corners, dense dashboard, stats row.
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(3) { MiniTile(palette, 26.dp, Modifier.weight(1f)) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        MiniCard(palette, 2.dp, 24.dp, showThumbnail = false, barHeight = 4.dp, modifier = Modifier.weight(1f))
                        MiniCard(palette, 2.dp, 24.dp, showThumbnail = false, barHeight = 4.dp, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        MiniTextBlock(palette, 4.dp, 0.7f, Modifier.weight(1f))
                        MiniTextBlock(palette, 4.dp, 0.45f, Modifier.weight(1f))
                    }
                }
            }

            LayoutPreset.ENFOQUE -> {
                // Rounded hero card, generous spacing, thumbnails, stacked rows.
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.hero)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniCard(palette, 18.dp, 26.dp, showThumbnail = true, barHeight = 6.dp, modifier = Modifier.weight(1f))
                        MiniCard(palette, 18.dp, 26.dp, showThumbnail = true, barHeight = 6.dp, modifier = Modifier.weight(1f))
                    }
                    MiniCard(palette, 18.dp, 20.dp, showThumbnail = true, barHeight = 6.dp)
                }
            }
        }
    }
}

@Composable
private fun MiniCard(
    palette: MiniPalette,
    radius: Dp,
    height: Dp,
    showThumbnail: Boolean,
    barHeight: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(palette.fill)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (showThumbnail) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(palette.accent.copy(alpha = 0.5f))
                )
                Box(Modifier.weight(1f).height(barHeight).fillMaxWidth(0.8f).background(palette.ink))
            }
        } else {
            Box(Modifier.height(barHeight).fillMaxWidth(0.8f).background(palette.ink))
        }
    }
}

@Composable
private fun MiniTile(palette: MiniPalette, height: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(2.dp))
            .border(1.dp, palette.stroke, RectangleShape)
    )
}

@Composable
private fun MiniListRow(palette: MiniPalette, showThumbnail: Boolean, barHeight: Dp, barWidth: Float) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showThumbnail) {
            Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(palette.accent.copy(alpha = 0.4f)))
        }
        Box(Modifier.height(barHeight).fillMaxWidth(barWidth).background(palette.ink))
    }
}

@Composable
private fun DividerRule(palette: MiniPalette) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(palette.stroke.copy(alpha = 0.4f)))
}

@Composable
private fun MiniTextBlock(palette: MiniPalette, barHeight: Dp, barWidth: Float, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.height(barHeight).fillMaxWidth(barWidth).background(palette.ink))
        Box(Modifier.height(barHeight).fillMaxWidth(0.55f).background(palette.ink.copy(alpha = 0.55f)))
    }
}

private fun presetTitle(preset: LayoutPreset) = localized(when (preset) {
    LayoutPreset.EQUILIBRADO -> "Clásico"
    LayoutPreset.EDITORIAL -> "Editorial"
    LayoutPreset.COMPACTO -> "Compacto"
    LayoutPreset.ENFOQUE -> "Enfoque"
})

private fun presetSubtitle(preset: LayoutPreset) = localized(when (preset) {
    LayoutPreset.EQUILIBRADO -> "Equilibrado y completo"
    LayoutPreset.EDITORIAL -> "Lista con divisores y aire"
    LayoutPreset.COMPACTO -> "Dashboard denso con bordes"
    LayoutPreset.ENFOQUE -> "Hero redondo y menos ruido"
})

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomControls(
    config: LayoutConfig,
    onConfigChange: (LayoutConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(localized("Estilo de tarjeta"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CardStyle.entries.forEach { style ->
                FilterChip(
                    selected = config.cardStyle == style,
                    onClick = { onConfigChange(config.copy(cardStyle = style)) },
                    label = { Text(localized(cardStyleLabel(style))) }
                )
            }
        }

        Text(localized("Esquinas"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CornerStyle.entries.forEach { corner ->
                FilterChip(
                    selected = config.corners == corner,
                    onClick = { onConfigChange(config.copy(corners = corner)) },
                    label = { Text(localized(cornerLabel(corner))) }
                )
            }
        }

        Text(localized("Densidad"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            UiDensity.entries.forEach { density ->
                FilterChip(
                    selected = config.density == density,
                    onClick = { onConfigChange(config.copy(density = density)) },
                    label = { Text(localized(densityLabel(density))) }
                )
            }
        }

        Text(localized("Vista de rutinas"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            RoutineCardStyle.entries.forEach { style ->
                FilterChip(
                    selected = config.routineCards == style,
                    onClick = { onConfigChange(config.copy(routineCards = style)) },
                    label = { Text(localized(routineStyleLabel(style))) }
                )
            }
        }

        Text(
            localized("Módulos de Inicio"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        config.homeSections.forEachIndexed { index, section ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    localized(sectionLabel(section)),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 2
                )
                TextButton(onClick = { onConfigChange(config.moveSection(section, -1)) }, enabled = index > 0) { Text("↑") }
                TextButton(onClick = { onConfigChange(config.moveSection(section, 1)) }, enabled = index < config.homeSections.lastIndex) { Text("↓") }
            }
        }

        TextButton(onClick = { onConfigChange(LayoutConfig.DEFAULT) }) { Text(localized("Restablecer")) }
    }
}

private fun cardStyleLabel(style: CardStyle) = localized(when (style) {
    CardStyle.SURFACE -> "Superficie"
    CardStyle.OUTLINED -> "Con borde"
    CardStyle.DIVIDER_LIST -> "Lista con divisores"
})

private fun cornerLabel(corner: CornerStyle) = localized(when (corner) {
    CornerStyle.SHARP -> "Recto"
    CornerStyle.SOFT -> "Suave"
    CornerStyle.ROUNDED -> "Redondeado"
})

private fun densityLabel(density: UiDensity) = localized(when (density) {
    UiDensity.COMPACT -> "Compacta"
    UiDensity.NORMAL -> "Normal"
})

private fun routineStyleLabel(style: RoutineCardStyle) = localized(when (style) {
    RoutineCardStyle.THUMBNAILS -> "Con miniaturas"
    RoutineCardStyle.LIST -> "Lista compacta"
})

private fun sectionLabel(section: HomeSection) = localized(when (section) {
    HomeSection.PLAN -> "Plan"
    HomeSection.TODAY_SESSION -> "Sesión de hoy"
    HomeSection.STATS_ROW -> "Estadísticas"
    HomeSection.LAST_SESSION -> "Última sesión"
    HomeSection.FEATURED_EXERCISES -> "Ejercicios destacados"
})