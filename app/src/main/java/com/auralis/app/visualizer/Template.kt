package com.auralis.app.visualizer

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONObject

enum class VisualizerType { BARS, WAVE, CIRCLE }

/** A visualizer preset. Designers can add JSON files to assets/templates/ with no code. */
data class VisualizerTemplate(
    val name: String,
    val type: VisualizerType,
    val background: Color,
    val colors: List<Color>,
    val barCount: Int = 48,
    val smoothing: Float = 0.6f
)

object TemplateLoader {
    fun loadAll(context: Context): List<VisualizerTemplate> {
        val dir = "templates"
        val files = context.assets.list(dir).orEmpty().filter { it.endsWith(".json") }.sorted()
        return files.mapNotNull { file ->
            runCatching {
                val text = context.assets.open("$dir/$file").bufferedReader().use { it.readText() }
                parse(JSONObject(text))
            }.getOrNull()
        }.ifEmpty { listOf(fallback) }
    }

    private fun parse(o: JSONObject): VisualizerTemplate {
        val colors = o.getJSONArray("colors").let { arr ->
            List(arr.length()) { parseColor(arr.getString(it)) }
        }
        return VisualizerTemplate(
            name = o.getString("name"),
            type = VisualizerType.valueOf(o.getString("type").uppercase()),
            background = parseColor(o.optString("background", "#0B0B14")),
            colors = colors.ifEmpty { listOf(Color.White) },
            barCount = o.optInt("barCount", 48),
            smoothing = o.optDouble("smoothing", 0.6).toFloat()
        )
    }

    private fun parseColor(hex: String): Color = Color(android.graphics.Color.parseColor(hex))

    val fallback = VisualizerTemplate(
        "Neon Bars", VisualizerType.BARS, Color(0xFF0B0B14),
        listOf(Color(0xFF7C5CFF), Color(0xFF38E1FF))
    )
}
