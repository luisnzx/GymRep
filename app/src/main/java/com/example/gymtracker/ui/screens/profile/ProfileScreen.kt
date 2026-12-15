package com.example.gymtracker.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.gymtracker.data.local.*
import kotlinx.coroutines.flow.first

/**
 * Profile Screen - User health metrics and settings
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ProfileScreen(
    currentUser: UserEntity?,
    userRepository: UserRepositoryInterface,
    machineRepository: MachineRepositoryInterface,
    onNavigateBack: () -> Unit = {}
) {
    var name by remember { mutableStateOf(currentUser?.name ?: "") }
    var email by remember { mutableStateOf(currentUser?.email ?: "") }
    var heightCm by remember { 
        mutableStateOf(
            if (currentUser != null && currentUser.heightCm != null) currentUser.heightCm.toString()
            else ""
        )
    }
    var weightKg by remember { 
        mutableStateOf(
            if (currentUser != null && currentUser.weightKg != null) 
                String.format("%.1f", currentUser.weightKg) 
            else ""
        )
    }
    var age by remember { mutableStateOf(currentUser?.age?.toString() ?: "") }
    val fitnessGoals = listOf("Build Muscle", "Lose Fat", "Maintain Weight", "Improve Endurance")
    var selectedGoal by remember { 
        mutableStateOf(currentUser?.fitnessGoal ?: "Build Muscle") 
    }
    var useRoundsSystem by remember { 
        mutableStateOf(currentUser?.useRoundsSystem ?: true) 
    }

    // Load current user data if not set
    LaunchedEffect(Unit) {
        if (currentUser != null && (name.isEmpty() || email.isEmpty())) {
            name = currentUser.name
            email = currentUser.email
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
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
            // Avatar
            Surface(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                color = Color(0xFFE3F2FD)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFBB86FC),
                        modifier = Modifier
                            .size(100.dp)
                            .padding(4.dp)
                    ) {
                        AsyncImage(
                            model = rememberAsyncImagePainter(currentUser?.avatarUrl),
                            contentDescription = "Profile Avatar",
                            placeholder = painterResource(android.R.drawable.ic_menu_myprofile),
                            error = painterResource(android.R.drawable.ic_menu_myprofile)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text("Username", style = MaterialTheme.typography.bodyLarge)
                        // Username is email-based for this app
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                modifier = Modifier.weight(1f),
                                label = { Text("Email") },
                                enabled = false,
                                singleLine = true
                            )
                            if (currentUser?.email.isNotEmpty() == true) {
                                IconButton(onClick = { /* Edit username */ }) {}
                            }
                        }
                    }

                }
            }
            
            // Health Metrics Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Health Metrics", style = MaterialTheme.typography.titleMedium)
                    
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Height
                        OutlinedTextField(
                            value = heightCm,
                            onValueChange = { 
                                if (it.all { c -> c.digitToInt() != null || c == '-' }) {
                                    heightCm = it
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions.Default.copy(type = KeyboardType.Number),
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.PartiallyTransparent, "Height")
                            }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Weight
                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { 
                                if (it.all { c -> c.digitToInt() != null || c == '.' || c == '-' }) {
                                    weightKg = it
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions.Default.copy(type = KeyboardType.NumberAndSymbols),
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.PartiallyTransparent, "Weight")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Age
                    OutlinedTextField(
                        value = age,
                        onValueChange = { 
                            if (it.all { c -> c.digitToInt() != null || c == '-' }) {
                                age = it
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions.Default.copy(type = KeyboardType.Number),
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.PartiallyTransparent, "Age")
                        }
                    )

                }
            }

            // Fitness Goal Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Fitness Goal", style = MaterialTheme.typography.titleMedium)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        fitnessGoals.forEach { goal ->
                            Card(
                                modifier = if (selectedGoal == goal) Modifier.weight(1f) else Modifier,
                                onClick = { selectedGoal = goal },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedGoal == goal) 
                                        MaterialTheme.colorScheme.primaryContainer 
                                        else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(goal, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Use rounds system toggle
                    Switch(
                        checked = useRoundsSystem,
                        onCheckedChange = { useRoundsSystem = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Use rounds system for ranking (vs weight-based)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
