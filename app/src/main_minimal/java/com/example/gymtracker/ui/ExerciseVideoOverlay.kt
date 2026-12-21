package com.example.gymtracker.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebSettings
import android.webkit.WebViewClient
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
    val webView = remember { WebView(context) }
    val html = """\
<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
<style>
  html, body { margin:0; padding:0; width:100%; height:100%; display:flex; align-items:center; justify-content:center; background:#000000; overflow:hidden; }
  img { max-width:100%; max-height:100%; width:auto; height:auto; object-fit:contain; display:block; margin:auto; }
</style>
</head>
<body>
<img src="$url" alt="animacion">
</body>
</html>
""".trimIndent()
    DisposableEffect(url) {
            val settings = webView.settings
            settings.javaScriptEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.allowFileAccessFromFileURLs = false
            settings.allowUniversalAccessFromFileURLs = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.mediaPlaybackRequiresUserGesture = false
            webView.webViewClient = WebViewClient()

            // Only https GIFs are loaded; http or untrusted schemes are dropped
            // instead of being fetched.
            val safeUrl = url.trim()
            if (safeUrl.startsWith("https://")) {
                webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }

            onDispose {
                runCatching { webView.stopLoading() }
                webView.destroy()
            }
        }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(
            factory = { webView },
            modifier = Modifier
                .fillMaxWidth()
                .height(videoHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { webView.reload() }) {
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
