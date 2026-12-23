package com.example.gymtracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Minimal Profile → Diseño y estructura editor. Saves immediately; the theme
 * listens to prefs and recomposes, so changes appear live.
 *
 * Options use FlowRow (max 2 per row) so a 360 dp phone can never compress the
 * third chip to one character. Content scrolls inside the dialog while the title
 * and "Listo" action stay fixed; the surface is a neutral theme surface with no
 * tonal elevation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignEditorSheet(
    config: LayoutConfig,
    onConfigChange: (LayoutConfig) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localized("Diseño y estructura")) },
        text = {
            Column(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                Text(
                    localized("Preset"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    LayoutPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = config.preset == preset,
                            onClick = { onConfigChange(LayoutConfig.fromPreset(preset)) },
                            label = { Text(localized(presetLabel(preset))) }
                        )
                    }
                }

                Text(localized("Estilo de tarjeta"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    CardStyle.entries.forEach { style ->
                        FilterChip(
                            selected = config.cardStyle == style,
                            onClick = { onConfigChange(config.copy(cardStyle = style)) },
                            label = { Text(localized(cardStyleLabel(style))) }
                        )
                    }
                }

                Text(localized("Esquinas"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    CornerStyle.entries.forEach { corner ->
                        FilterChip(
                            selected = config.corners == corner,
                            onClick = { onConfigChange(config.copy(corners = corner)) },
                            label = { Text(localized(cornerLabel(corner))) }
                        )
                    }
                }

                Text(localized("Densidad"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    UiDensity.entries.forEach { density ->
                        FilterChip(
                            selected = config.density == density,
                            onClick = { onConfigChange(config.copy(density = density)) },
                            label = { Text(localized(densityLabel(density))) }
                        )
                    }
                }

                Text(localized("Vista de rutinas"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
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
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { onConfigChange(config.moveSection(section, -1)) },
                            enabled = index > 0
                        ) { Text("↑") }
                        TextButton(
                            onClick = { onConfigChange(config.moveSection(section, 1)) },
                            enabled = index < config.homeSections.lastIndex
                        ) { Text("↓") }
                    }
                }

                TextButton(onClick = { onConfigChange(LayoutConfig.DEFAULT) }) {
                    Text(localized("Restablecer"))
                }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(localized("Listo")) } },
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    )
}

private fun presetLabel(preset: LayoutPreset) = localized(when (preset) {
        LayoutPreset.EQUILIBRADO -> "Equilibrado"
        LayoutPreset.COMPACTO -> "Compacto"
        LayoutPreset.ENFOQUE -> "Enfoque"
    })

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