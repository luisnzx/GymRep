package com.example.gymtracker.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import com.example.gymtracker.ui.theme.RepDisplayFont
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseVideoOverlay(exerciseName: String, onClose: () -> Unit) {
    val english = LocalAppLanguage.current == AppLanguage.ENGLISH
    val context = LocalContext.current
    val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }
    val video = videoFor(exerciseName)
    val searchQuery = if (english) "$exerciseName how to" else "$exerciseName como hacer"
    val searchUrl = "https://www.youtube.com/results?search_query=${Uri.encode(searchQuery)}"

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = localized(exerciseName),
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = RepDisplayFont,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = localized(exercise?.category ?: ""),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = localized("Cerrar"))
                    }
                }

                if (exercise != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        tonalElevation = 0.dp
                    ) {
                        Image(
                            painterResource(exercise.drawable),
                            contentDescription = localized(exercise.name),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Text(
                    text = localized(exercise?.description ?: localized("Sin descripción para este ejercicio.")),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (video != null) {
                                    Text(
                                        text = localized(video.tip),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ExerciseVideoPlayer(url = video.url)
                                    Text(
                                        text = localized("Animación: Open Exercises Dataset (CC BY 4.0)"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(onClick = { openUrl(context, video.url) }) {
                                        Text(localized("Abrir animación en el navegador"))
                                    }
                                }

                                Button(
                                    onClick = { openUrl(context, searchUrl) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(localized("Buscar en YouTube"))
                                }
                            }
                        }
                    }
                }

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

@Composable
private fun ExerciseVideoPlayer(url: String) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val videoHeight = with(configuration) { (screenHeightDp * 0.30f).coerceAtLeast(200f).dp }
    var hasError by remember(url) { mutableStateOf(false) }
    var isLoading by remember(url) { mutableStateOf(true) }
    // Only https URLs from the bundled catalog are ever requested; anything else
    // falls through to the visible error state instead of an empty black box.
    val safeUrl = url.trim()
    val canLoad = safeUrl.startsWith("https://")

    // Install the GIF-capable loader before the first frame request.
    CoilImageLoader.install(context)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(videoHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (canLoad && !hasError) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(safeUrl)
                        .crossfade(false)
                        .build(),
                    contentDescription = localized("Animación del ejercicio"),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    onLoading = { isLoading = true; hasError = false },
                    onSuccess = { isLoading = false },
                    onError = { isLoading = false; hasError = true }
                )
            } else {
                hasError = true
            }

            if (isLoading && !hasError) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }

            if (hasError) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = localized("No se pudo cargar la animación."),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = localized("Comprueba tu conexión y reintenta. También puedes abrir el vídeo en el navegador."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { hasError = false; isLoading = true }) {
                            Text(localized("Reintentar"))
                        }
                        TextButton(onClick = { openUrl(context, safeUrl) }, enabled = canLoad) {
                            Text(localized("Abrir en navegador"))
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { hasError = false; isLoading = true }) {
                Text(localized("Repetir animación"))
            }
            Text(
                text = localized("Se reproduce de nuevo al abrirlo."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
