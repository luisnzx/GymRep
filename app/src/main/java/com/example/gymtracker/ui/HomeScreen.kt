package com.example.gymtracker.ui

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymtracker.R
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import kotlinx.coroutines.launch

private data class ExerciseSeed(val name: String, val category: String, val drawable: Int, val description: String)

private val exerciseSeeds = listOf(
    ExerciseSeed("Sentadilla", "Piernas", R.drawable.squat, "Piernas y glúteos"),
    ExerciseSeed("Prensa de piernas", "Piernas", R.drawable.leg_press, "Cuádriceps y glúteos"),
    ExerciseSeed("Peso muerto", "Espalda", R.drawable.deadlift, "Espalda baja y femoral"),
    ExerciseSeed("Hip thrust", "Glúteos", R.drawable.hip_thrust, "Glúteos e isquios"),
    ExerciseSeed("Press de banca", "Pecho", R.drawable.bench_press, "Pecho y tríceps"),
    ExerciseSeed("Cruce de poleas", "Pecho", R.drawable.cable_crossover, "Pectoral completo"),
    ExerciseSeed("Jalón al pecho", "Espalda", R.drawable.lat_pulldown, "Dorsales y bíceps"),
    ExerciseSeed("Curl de bíceps", "Brazos", R.drawable.bicep_curl, "Bíceps"),
    ExerciseSeed("Extensión de tríceps", "Brazos", R.drawable.tricep_pushdown, "Tríceps"),
    ExerciseSeed("Press de hombros", "Hombros", R.drawable.shoulder_press, "Hombros y tríceps"),
    ExerciseSeed("Curl femoral", "Piernas", R.drawable.leg_curl, "Isquios y glúteos")
)

@Composable
fun GymAppTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val light = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF526B57), onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFF8A6548), background = Color(0xFFF4F5F0),
        surface = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFEEF0E9),
        onBackground = Color(0xFF172019), onSurface = Color(0xFF172019)
    )
    val dark = androidx.compose.material3.darkColorScheme(
        primary = Color(0xFFA6BEA8), onPrimary = Color(0xFF142019),
        secondary = Color(0xFFD2B39A), background = Color(0xFF111411),
        surface = Color(0xFF171B17), surfaceContainerLow = Color(0xFF202520),
        onBackground = Color(0xFFE5E8E1), onSurface = Color(0xFFE5E8E1)
    )
    androidx.compose.material3.MaterialTheme(colorScheme = if (darkTheme) dark else light, content = content)
}

@Composable
fun HomeScreen(database: GymTrackerDatabase) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gym_tracker", Context.MODE_PRIVATE) }
    var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", false)) }
    var tab by remember { mutableIntStateOf(0) }

    GymAppTheme(darkTheme) {
        Scaffold(bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Inicio") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text("Ejercicios") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Rutinas") })
                NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Progreso") })
                NavigationBarItem(selected = tab == 4, onClick = { tab = 4 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Perfil") })
            }
        }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    0 -> HomeTab(database)
                    1 -> ExercisesTab(database)
                    2 -> RoutinesTab(database)
                    3 -> ProgressTab(database)
                    4 -> ProfileTab(darkTheme, prefs) { enabled -> darkTheme = enabled }
                }
            }
        }
    }
}

@Composable
private fun HomeTab(database: GymTrackerDatabase) {
    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())
    var selectedMachine by remember { mutableStateOf<MachineEntity?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val current = database.machineDao().getAllMachines().value.orEmpty()
        if (current.isEmpty()) {
            exerciseSeeds.forEachIndexed { index, exercise ->
                database.machineDao().insertMachine(MachineEntity(name = exercise.name, category = exercise.category, iconName = exercise.drawable.toString(), sortOrder = index))
            }
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Buen entrenamiento", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Tu sesión está lista", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary), shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayArrow, null, tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) {
                        Text("Rutina rápida", color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        Text("45 minutos · Fuerza", color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item { Text("Ejercicios destacados", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        items(exerciseSeeds.take(6)) { exercise ->
            val machine = machines.firstOrNull { it.name == exercise.name }
            Card(onClick = { if (machine != null) selectedMachine = machine }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(exercise.drawable), null, modifier = Modifier.size(78.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) {
                        Text(exercise.name, fontWeight = FontWeight.SemiBold)
                        Text(exercise.category + " · " + exercise.description, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    selectedMachine?.let { machine -> WorkoutDialog(database, machine) { selectedMachine = null } }
}

@Composable
private fun ExercisesTab(database: GymTrackerDatabase) {
    var category by remember { mutableStateOf("Todas") }
    val categories = listOf("Todas") + exerciseSeeds.map { it.category }.distinct()
    val visible = if (category == "Todas") exerciseSeeds else exerciseSeeds.filter { it.category == category }
    var selected by remember { mutableStateOf<ExerciseSeed?>(null) }
    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Ejercicios", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(categories) { name -> FilterChip(selected = category == name, onClick = { category = name }, label = { Text(name) }) } } }
        items(visible) { exercise ->
            Card(onClick = { selected = exercise }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(exercise.drawable), null, modifier = Modifier.size(88.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) {
                        Text(exercise.name, fontWeight = FontWeight.SemiBold)
                        Text(exercise.description, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(exercise.category, style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
    selected?.let { exercise ->
        val machine = machines.firstOrNull { it.name == exercise.name }
        if (machine != null) WorkoutDialog(database, machine) { selected = null }
    }
}

@Composable
private fun RoutinesTab(database: GymTrackerDatabase) {
    val routines = listOf(
        "Torso completo" to listOf("Press de banca", "Jalón al pecho", "Press de hombros"),
        "Piernas y glúteos" to listOf("Sentadilla", "Prensa", "Hip thrust"),
        "Espalda y brazos" to listOf("Peso muerto", "Remo sentado", "Curl de bíceps")
    )
    var selectedRoutine by remember { mutableStateOf<Pair<String, List<String>>?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Mis rutinas", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        items(routines) { routine ->
            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) { Column(Modifier.padding(16.dp)) {
                Text(routine.first, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp)); routine.second.forEach { Text("· $it", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium) }
                Spacer(Modifier.height(12.dp)); OutlinedButton(onClick = { selectedRoutine = routine }) { Text("Ver rutina") }
            } }
        }
    }
    selectedRoutine?.let { routine -> AlertDialog(onDismissRequest = { selectedRoutine = null }, confirmButton = { TextButton(onClick = { selectedRoutine = null }) { Text("Cerrar") } }, title = { Text(routine.first) }, text = { Column { routine.second.forEach { Text("${it}  ·  3 series") } } }) }
}

@Composable
private fun ProgressTab(database: GymTrackerDatabase) {
    var sessionCount by remember { mutableStateOf(0) }
    var bestWeight by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        val machines = database.machineDao().getAllMachines().value.orEmpty()
        var count = 0; var best = 0
        machines.forEach { machine ->
            val sets = database.workoutSetDao().getWorkoutSetsForMachine(1L, machine.id)
            count += sets.size
            best = maxOf(best, sets.maxOfOrNull { it.weightKg } ?: 0)
        }
        sessionCount = count
        bestWeight = best
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Progreso", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) { Column(Modifier.padding(16.dp)) { Text("Actividad", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold); Spacer(Modifier.height(8.dp)); Text("$sessionCount registros", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall); Text("Mejor peso registrado: $bestWeight kg", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant) } } }
    }
}

@Composable
private fun ProfileTab(darkTheme: Boolean, prefs: android.content.SharedPreferences, onThemeChange: (Boolean) -> Unit) {
    var name by remember { mutableStateOf(prefs.getString("profile_name", "Mi perfil") ?: "Mi perfil") }
    var weight by remember { mutableStateOf(prefs.getString("profile_weight", "") ?: "") }
    var goal by remember { mutableStateOf(prefs.getString("profile_goal", "Aumentar fuerza") ?: "Aumentar fuerza") }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Perfil", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(R.drawable.profile_reference), null, modifier = Modifier.size(120.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            Spacer(Modifier.height(12.dp)); OutlinedTextField(value = name, onValueChange = { name = it; prefs.edit().putString("profile_name", it).apply() }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp)); OutlinedTextField(value = weight, onValueChange = { weight = it; prefs.edit().putString("profile_weight", it).apply() }, label = { Text("Peso corporal") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp)); OutlinedTextField(value = goal, onValueChange = { goal = it; prefs.edit().putString("profile_goal", it).apply() }, label = { Text("Objetivo") }, modifier = Modifier.fillMaxWidth())
        } } }
        item { Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) { Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Modo oscuro", fontWeight = FontWeight.SemiBold); Text("Cambiar apariencia", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant) }; Switch(checked = darkTheme, onCheckedChange = { onThemeChange(it); prefs.edit().putBoolean("dark_theme", it).apply() }) } } }
    }
}

@Composable
private fun WorkoutDialog(database: GymTrackerDatabase, machine: MachineEntity, onClose: () -> Unit) {
    var weight by remember { mutableStateOf("60") }
    var reps by remember { mutableStateOf("10") }
    var sets by remember { mutableStateOf("3") }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = {
                scope.launch {
                    database.workoutSetDao().insertWorkoutSet(
                        WorkoutSetEntity(
                            userId = 1L,
                            machineId = machine.id,
                            weightKg = weight.toIntOrNull() ?: 0,
                            reps = reps.toIntOrNull(),
                            setsCompleted = sets.toIntOrNull() ?: 1,
                            date = System.currentTimeMillis()
                        )
                    )
                }
                onClose()
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("Cancelar")
            }
        },
        title = { Text(machine.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Peso kg") }
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Repeticiones") }
                )
                OutlinedTextField(
                    value = sets,
                    onValueChange = { sets = it },
                    label = { Text("Series") }
                )
            }
        }
    )
}
