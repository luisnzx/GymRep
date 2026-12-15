package com.example.gymtracker.ui.screens.leaderboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

/**
 * Leaderboard Screen - Shows top performers on a machine
 */
@Composable
fun LeaderboardScreen(
    machineName: String,
    users: List<UserDataItem>,
    onNavigateBack: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$machineName Rankings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Leaderboard header
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = androidx.compose.ui.graphics.vector.ImageVector.Builder()
                            .build(), // Top ranking icon
                        contentDescription = "Leaderboard Icon",
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "🏆 Top Performers",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                        
                        Text(
                            text = "Ranked by strength and total volume lifted",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                }
            }

            // Rankings list
            users.take(20).forEachIndexed { index, userData ->
                RankingCard(
                    rank = index + 1,
                    name = userData.name ?: "Unknown",
                    avatarUrl = userData.avatarUrl,
                    lastWeight = userData.lastWeightKg,
                    totalVolume = userData.totalVolumeKg,
                    isTopThree = index < 3
                )
            }

            if (users.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Padding(
                        padding = PaddingValues(vertical = 16.dp),
                        padding = androidx.compose.foundation.layout.Padding(16.dp)
                    ) {
                        Text(
                            "No workout data yet!\n\nStart logging workouts to see rankings.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RankingCard(
    rank: Int,
    name: String,
    avatarUrl: String?,
    lastWeightKg: Int? = null,
    totalVolumeKg: Double? = null,
    isTopThree: Boolean = false
) {
    val rowColors = when (rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isTopThree) rowColors else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank badge
            Text(
                text = "${if (rank == 1) "🥇" else if (rank == 2) "🥈" else if (rank == 3) "🥉" else rank}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                modifier = Modifier.width(60.dp).textAlign { align(Alignment.CenterHorizontally) }
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Avatar (user initials or placeholder)
            AsyncImage(
                model = rememberAsyncImagePainter(avatarUrl),
                contentDescription = "Avatar for $name",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                placeholder = painterResource(android.R.drawable.ic_menu_myprofile),
                error = painterResource(android.R.drawable.ic_menu_myprofile)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // User info
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isTopThree) FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                )

                if (lastWeightKg != null || totalVolumeKg != null) {
                    Text(
                        text = "Last: ${if (lastWeightKg > 0) "${lastWeightKg}kg" else "?"}${if (totalVolumeKg != null && lastWeightKg != null) " • Vol: ${String.format("%.1f", totalVolumeKg)}kg" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Rank points/strength indicator (placeholder)
            if (rank <= 3 && totalVolumeKg != null) {
                Text(
                    text = String.format("%.0f", totalVolumeKg).take(2),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// User data item for leaderboard (combines user + latest workout)
data class UserDataItem(
    val id: Long,
    val name: String?,
    val avatarUrl: String?,
    val lastWeightKg: Int?,
    val totalVolumeKg: Double?
)
