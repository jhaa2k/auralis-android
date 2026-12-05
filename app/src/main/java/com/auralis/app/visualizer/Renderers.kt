package com.auralis.app.visualizer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun VisualizerView(
    template: VisualizerTemplate,
    engine: VisualizerEngine,
    modifier: Modifier = Modifier,
    background: ImageBitmap? = null
) {
    val spectrum by engine.spectrum.collectAsState()
    val wave by engine.wave.collectAsState()
    // Smoothed copy so bars fall gently instead of flickering.
    val smoothed = remember(template.barCount) { FloatArray(template.barCount) }

    Canvas(modifier.fillMaxSize()) {
        drawRect(template.background)
        if (background != null) drawBackgroundImage(background)
        when (template.type) {
            VisualizerType.BARS -> drawBars(template, spectrum, smoothed)
            VisualizerType.WAVE -> drawWave(template, wave)
            VisualizerType.CIRCLE -> drawRadial(template, spectrum, smoothed)
        }
        drawLayers(template, spectrum)
    }
}

/** Center-crops the image to fill the canvas, then dims it so the visuals stay readable. */
private fun DrawScope.drawBackgroundImage(image: ImageBitmap) {
    val scale = max(size.width / image.width, size.height / image.height)
    val srcW = (size.width / scale).toInt().coerceIn(1, image.width)
    val srcH = (size.height / scale).toInt().coerceIn(1, image.height)
    drawImage(
        image = image,
        srcOffset = IntOffset((image.width - srcW) / 2, (image.height - srcH) / 2),
        srcSize = IntSize(srcW, srcH),
        dstOffset = IntOffset.Zero,
        dstSize = IntSize(size.width.toInt(), size.height.toInt())
    )
    drawRect(Color.Black.copy(alpha = 0.45f))
}

private fun bin(spectrum: FloatArray, i: Int, count: Int): Float {
    if (spectrum.isEmpty()) return 0f
    // Use the lower ~60% of bins; that is where music energy lives.
    val usable = (spectrum.size * 0.6f).toInt().coerceAtLeast(1)
    return spectrum[(i * usable / count).coerceAtMost(spectrum.size - 1)]
}

private fun smooth(buf: FloatArray, i: Int, target: Float, amount: Float): Float {
    buf[i] = if (target > buf[i]) target else buf[i] * amount + target * (1f - amount)
    return buf[i]
}

private fun DrawScope.drawBars(t: VisualizerTemplate, spectrum: FloatArray, buf: FloatArray) {
    val n = t.barCount
    val gap = size.width / n * 0.25f
    val barW = size.width / n - gap
    val stops = t.colors.reversed().let { if (it.size == 1) listOf(it[0], it[0]) else it }
    val brush = Brush.verticalGradient(stops)
    for (i in 0 until n) {
        val v = smooth(buf, i, bin(spectrum, i, n), t.smoothing)
        val h = (v * size.height * 0.85f).coerceAtLeast(4f)
        drawRoundRect(
            brush = brush,
            topLeft = Offset(i * (barW + gap) + gap / 2, size.height - h),
            size = Size(barW, h),
            cornerRadius = CornerRadius(barW / 2)
        )
    }
}

private fun DrawScope.drawWave(t: VisualizerTemplate, wave: FloatArray) {
    val mid = size.height / 2
    val path = Path()
    if (wave.isEmpty()) {
        path.moveTo(0f, mid); path.lineTo(size.width, mid)
    } else {
        val step = size.width / (wave.size - 1)
        path.moveTo(0f, mid + wave[0] * mid * 0.8f)
        for (i in 1 until wave.size) path.lineTo(i * step, mid + wave[i] * mid * 0.8f)
    }
    val brush = Brush.horizontalGradient(if (t.colors.size == 1) listOf(t.colors[0], t.colors[0]) else t.colors)
    drawPath(path, brush, style = Stroke(width = 6f, cap = StrokeCap.Round))
}

private fun DrawScope.drawRadial(t: VisualizerTemplate, spectrum: FloatArray, buf: FloatArray) {
    val n = t.barCount
    val center = Offset(size.width / 2, size.height / 2)
    val base = min(size.width, size.height) * 0.22f
    val maxLen = min(size.width, size.height) * 0.22f
    for (i in 0 until n) {
        val v = smooth(buf, i, bin(spectrum, i, n), t.smoothing)
        val a = (2 * PI * i / n - PI / 2).toFloat()
        val len = v * maxLen + 3f
        val color = t.colors[i * t.colors.size / n]
        drawLine(
            color = color,
            start = Offset(center.x + cos(a) * base, center.y + sin(a) * base),
            end = Offset(center.x + cos(a) * (base + len), center.y + sin(a) * (base + len)),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(t.colors.first(), radius = base - 8f, center = center, style = Stroke(width = 3f))
}

/** Draws the template's decorative layers; reactive ones pulse with the bass. */
private fun DrawScope.drawLayers(t: VisualizerTemplate, spectrum: FloatArray) {
    if (t.layers.isEmpty()) return
    val bass = if (spectrum.isEmpty()) 0f else spectrum.take(6).average().toFloat()
    val minDim = min(size.width, size.height)
    for (layer in t.layers) {
        val scale = if (layer.reactive) 1f + bass * 0.35f else 1f
        val c = Offset(size.width * layer.x, size.height * layer.y)
        when (layer.type) {
            LayerType.CIRCLE -> {
                val r = minDim * layer.size * scale
                if (layer.stroke > 0f) drawCircle(layer.color, r, c, style = Stroke(layer.stroke))
                else drawCircle(layer.color, r, c)
            }
            LayerType.RECT -> {
                val s = minDim * layer.size * 2f * scale
                drawRect(
                    color = layer.color,
                    topLeft = Offset(c.x - s / 2, c.y - s / 2),
                    size = Size(s, s),
                    style = if (layer.stroke > 0f) Stroke(layer.stroke) else Fill
                )
            }
            LayerType.TEXT -> {
                val paint = android.graphics.Paint().apply {
                    color = layer.color.toArgb()
                    textSize = minDim * layer.size * scale
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText(layer.text, c.x, c.y, paint)
            }
        }
    }
}
