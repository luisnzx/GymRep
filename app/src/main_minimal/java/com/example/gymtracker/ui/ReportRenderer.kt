package com.example.gymtracker.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.gymtracker.data.ReportCleanup
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Renders the shareable Obsidiana summary directly to an offscreen bitmap with
 * android.graphics.Canvas. No screen captures, no view hierarchy, stable size.
 */
object ReportRenderer {
    private const val WIDTH = 1080
    private const val HEIGHT = 1920
    private val INK = Color.parseColor("#F2F2F2")
    private val MUTED = Color.parseColor("#9A9A92")
    private val PANEL = Color.parseColor("#141414")
    private val ACCENT = Color.parseColor("#FF6B35")

    fun render(
        report: ShareReport,
        machineNames: Map<Long, String>,
        sex: String = "male"
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.BLACK)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 64f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = MUTED
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 84f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 40f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val pad = 72f
        canvas.drawText("GYMTRACKER", pad, 150f, labelPaint)
        canvas.drawText("RESUMEN", pad, 235f, labelPaint)
        canvas.drawText(report.title, pad, 350f, titlePaint)
        val dateText = SimpleDateFormat("d MMMM yyyy", Locale("es", "ES")).format(Date(report.date))
        canvas.drawText(dateText.uppercase(Locale("es", "ES")), pad, 425f, labelPaint)

        // Divider and hero metrics.
        canvas.drawRect(pad, 490f, WIDTH - pad, 494f, Paint().apply { color = Color.parseColor("#333333") })
        val metrics = listOf(
            "VOLÚMINO" to "%.0f kg".format(Locale.US, report.totalVolumeKg / 1000.0),
            "SERIES" to report.totalSets.toString(),
            "DÍAS" to report.workoutDays.toString(),
            "DURACIÓN" to if (report.durationMinutes >= 60) {
                "${report.durationMinutes / 60} h ${report.durationMinutes % 60} min"
            } else {
                "${report.durationMinutes} min"
            }
        )
        metrics.forEachIndexed { index, (label, value) ->
            val x = pad + (index % 2) * 470f
            val y = 600f + (index / 2) * 210f
            canvas.drawText(label, x, y, labelPaint)
            canvas.drawText(value, x, y + 95f, valuePaint)
        }

        // Exercises and PRs.
        val exercisesY = 1080f
        canvas.drawText("EJERCICIOS", pad, exercisesY, labelPaint)
        var y = exercisesY + 65f
        report.exercises.take(6).forEach { name ->
            canvas.drawText("• $name", pad, y, smallPaint)
            y += 58f
        }
        if (report.exercises.size > 6) {
            canvas.drawText("+${report.exercises.size - 6} más", pad, y, labelPaint)
        }

        val prsText = if (report.prs > 0) "PRs: ${report.prs}" else "Sin PRs nuevos"
        canvas.drawText(prsText, pad, 1540f, labelPaint)
        canvas.drawText("Generado con GymTracker", pad, 1840f, labelPaint)

        // Mini front/back maps from the same anatomical artwork used by the app.
        drawMap(canvas, "maleFront", sex, pad + 40f, 1240f, 420f, 560f, false)
        drawMap(canvas, "maleRear", sex, WIDTH - pad - 460f, 1240f, 420f, 560f, true)
        return bitmap
    }

    private fun drawMap(
        canvas: Canvas,
        key: String,
        sex: String,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        back: Boolean
    ) {
        val art = muscleMapArt(sex, back) ?: return
        val silhouette = androidPath(art.silhouette)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1C1C")
            style = Paint.Style.FILL
        }
        canvas.save()
        canvas.scale(width / 100f, height / 178f, left, top)
        canvas.drawPath(silhouette, paint)
        canvas.restore()

        // The silhouette is enough at report-card scale; the muscle paths stay
        // available to the live map, where they are individually tinted.
        canvas.drawRect(left, top, left + width, top + height, Paint().apply {
            color = Color.TRANSPARENT
            style = Paint.Style.STROKE
            strokeWidth = 3f
        })
    }

    private fun androidPath(pathData: String): Path {
        val path = Path()
        val tokens = Regex("[MLCZmlcz]|-?\\d+(?:\\.\\d+)?").findAll(pathData).map { it.value }.toList()
        var index = 0
        var command = 'M'
        fun number(): Float {
            val value = tokens[index++].toFloat()
            return value
        }
        while (index < tokens.size) {
            val token = tokens[index]
            when {
                token.equals("M", true) -> { command = 'M'; index++ }
                token.equals("L", true) -> { command = 'L'; index++ }
                token.equals("C", true) -> { command = 'C'; index++ }
                token.equals("Z", true) -> { path.close(); index++ }
                token.equals("m", true) -> { command = 'm'; index++ }
                token.equals("c", true) -> { command = 'c'; index++ }
                token.equals("z", true) -> { path.close(); index++ }
                else -> when (command) {
                    'M' -> path.moveTo(number(), number())
                    'L' -> path.lineTo(number(), number())
                    'C' -> {
                        val x1 = number(); val y1 = number()
                        val x2 = number(); val y2 = number()
                        val x3 = number(); val y3 = number()
                        path.cubicTo(x1, y1, x2, y2, x3, y3)
                    }
                    else -> index++
                }
            }
        }
        return path
    }

    fun saveToGallery(context: Context, bitmap: Bitmap, title: String): String? {
        val name = "${title.replace(Regex("[^A-Za-z0-9_-]"), "_")}-${System.currentTimeMillis()}.png"
        val values = android.content.ContentValues().apply {
            put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, name)
            put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
                android.provider.MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/GymTracker"
            )
            put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = context.contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return null
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: throw IllegalStateException("No se pudo abrir el destino")
            values.clear()
            values.put(android.provider.MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
            uri.toString()
        }.getOrNull()
    }

    fun share(context: Context, bitmap: Bitmap, title: String, text: String) {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
                // Remove reports left by older sessions only; the URI granted to the
                // sharing app stays valid for the file being shared right now.
                ReportCleanup.pruneStaleReports(dir)
                val file = File(dir, "${System.currentTimeMillis()}-report.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            putExtra(android.content.Intent.EXTRA_SUBJECT, title)
            putExtra(android.content.Intent.EXTRA_TEXT, text)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(intent, "Compartir resumen"))
    }
}