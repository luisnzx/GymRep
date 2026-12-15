package com.example.gymtracker.ui.screens.machine_details

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.gymtracker.data.local.*

/**
 * Machine Details Screen - Log workouts and view leaderboards
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun MachineDetailsScreen(
    machineId: Long,
    machineName: String,
    currentUser: UserEntity?,
    userAvatarUrl: String?,
    onNavigateBack: () -> Unit = {},
    onSaveWorkout: (WorkoutEntry) -> Unit = {},
    onViewLeaderboard: () -> Unit = {}
) {
    var currentWeight by remember { mutableStateOf(80) }
    var currentReps by remember { mutableStateOf(10) }
    val keyboardOptions = KeyboardOptions.Default.copy(type = KeyboardType.NumberAndSymbols)

    // Default to higher rep range for pull-up style machines
    if (machineName.lowercase().contains("pull") || machineName.lowercase().contains("row")) {
        currentReps = 12
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(machineName) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (currentUser != null) {
                        IconButton(onClick = onViewLeaderboard) {
                            Icon(
                                imageVector = androidx.compose.ui.graphics.vector.ImageVector.Builder()
                                    .build(), // Replace with actual icon in real code
                                contentDescription = "Leaderboard",
                                tint = Color(0xFF636EFA)
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Machine info header with avatar
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = rememberAsyncImagePainter(userAvatarUrl),
                        contentDescription = "Machine Icon",
                        placeholder = null,
                        error = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        alignment = Alignment.Center
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = machineName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        if (currentUser != null) {
                            Text(
                                text = "Logged by: ${currentUser.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }

                }
            }

            // Workout logger
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Log Workout", style = MaterialTheme.typography.titleMedium)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Weight input
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = currentWeight.toString(),
                            onValueChange = { 
                                if (it.all { c -> c.digitToInt() != null }) {
                                    currentWeight = it.toIntOrNull() ?: 0
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Weight (kg)") },
                            keyboardOptions = keyboardOptions,
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.PartiallyTransparent, "Weight")
                            }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedTextField(
                            value = currentReps.toString(),
                            onValueChange = { 
                                if (it.all { c -> c.digitToInt() != null }) {
                                    currentReps = it.toIntOrNull() ?: 0
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Reps") },
                            keyboardOptions = keyboardOptions,
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.PartiallyTransparent, "Reps")
                            }
                        )
                    }

                    // Weight-to-rep slider (smart adjust)
                    Text(
                        text = "Smart Adjustment",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    
                    Slider(
                        value = currentWeight.toFloat(),
                        onValueChange = { newWeight ->
                            // If weight increases, reps should decrease proportionally
                            // Epley formula inverse: reps1/weight1 ≈ reps2/weight2 adjusted
                            val ratio = 40.0 / (currentWeight.toFloat() + 1)
                            val targetReps = ((newWeight - 1) * ratio).coerceIn(1, 50).toInt()
                            
                            currentWeight = newWeight.toInt()
                            currentReps = if (targetReps != currentReps && targetReps >= 1) {
                                targetReps
                            } else {
                                currentReps // Keep existing reps within valid range
                            }
                        },
                        valueRange = 30f..150f,
                        steps = 25,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = {
                        if (currentWeight > 0 && currentReps > 0) {
                            onSaveWorkout(WorkoutEntry(
                                machineId = machineId,
                                userId = currentUser?.id ?: 1L,
                                    weightKg = currentWeight,
                                    reps = currentReps,
                                    setsCompleted = 1,
                                    date = System.currentTimeMillis(),
                                isPersonalRecord = false,
                                    roundNumber = 1
                            ))
                        }
                    }) {
                        Text(
                            text = "Log ${currentWeight}kg x ${currentReps}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                }
            }

            // Instructions/Help Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Padding(
                    padding = PaddingValues(vertical = 12.dp),
                    padding = androidx.compose.foundation.layout.Padding(16.dp)
                ) {
                    Text(
                        text = "💡 Tip: Log your best sets. The app will calculate strength scores automatically!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

// Simple workout entry data class for demo
data class WorkoutEntry(
    val machineId: Long,
    val userId: Long,
    val weightKg: Int,
    val reps: Int,
    val setsCompleted: Int,
    val date: Long,
    val isPersonalRecord: Boolean,
    val roundNumber: Int
)
