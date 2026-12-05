package com.auralis.app.visualizer

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONObject

enum class VisualizerType { BARS, WAVE, CIRCLE }

enum class LayerType { TEXT, CIRCLE, RECT }

/**
 * A decorative layer drawn on top of the visualizer.
 * x, y and size are fractions of the canvas (size is relative to the shorter side).
 * reactive = true makes the layer pulse with the bass.
 */
data class Layer(
    val type: LayerType,
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val size: Float = 0.1f,
    val color: Color = Color.White,
    val text: String = "",
    val stroke: Float = 0f,
    val reactive: Boolean = false
)

/** A visualizer preset. Designers can add JSON files to assets/templates/ with no code. */
data class VisualizerTemplate(
    val name: String,
    val type: VisualizerType,
    val background: Color,
    val colors: List<Color>,
    val barCount: Int = 48,
    val smoothing: Float = 0.6f,
    val layers: List<Layer> = emptyList()
)

object TemplateLoader {
    fun loadAll(context: Context): List<VisualizerTemplate> {
        val dir = "classic-templates"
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
        val layers = o.optJSONArray("layers")?.let { arr ->
            List(arr.length()) { parseLayer(arr.getJSONObject(it)) }
        } ?: emptyList()
        return VisualizerTemplate(
            name = o.getString("name"),
            type = VisualizerType.valueOf(o.getString("type").uppercase()),
            background = parseColor(o.optString("background", "#0B0B14")),
            colors = colors.ifEmpty { listOf(Color.White) },
            barCount = o.optInt("barCount", 48),
            smoothing = o.optDouble("smoothing", 0.6).toFloat(),
            layers = layers
        )
    }

    private fun parseLayer(o: JSONObject) = Layer(
        type = LayerType.valueOf(o.optString("type", "circle").uppercase()),
        x = o.optDouble("x", 0.5).toFloat(),
        y = o.optDouble("y", 0.5).toFloat(),
        size = o.optDouble("size", 0.1).toFloat(),
        color = parseColor(o.optString("color", "#FFFFFF")),
        text = o.optString("text", ""),
        stroke = o.optDouble("stroke", 0.0).toFloat(),
        reactive = o.optBoolean("reactive", false)
    )

    private fun parseColor(hex: String): Color = Color(android.graphics.Color.parseColor(hex))

    val fallback = VisualizerTemplate(
        "Neon Bars", VisualizerType.BARS, Color(0xFF0B0B14),
        listOf(Color(0xFF7C5CFF), Color(0xFF38E1FF))
    )
}
