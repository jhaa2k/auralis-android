package com.auralis.app.visualizer

import android.media.audiofx.Visualizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.min

/** Captures live waveform + FFT from the player's audio session (needs RECORD_AUDIO). */
class VisualizerEngine {

    private var visualizer: Visualizer? = null

    private val _wave = MutableStateFlow(FloatArray(0))
    private val _spectrum = MutableStateFlow(FloatArray(0))

    /** Samples in -1..1. */
    val wave: StateFlow<FloatArray> = _wave

    /** Magnitudes in 0..1, low to high frequency. */
    val spectrum: StateFlow<FloatArray> = _spectrum

    fun attach(audioSessionId: Int) {
        release()
        if (audioSessionId == 0) return
        try {
            val viz = Visualizer(audioSessionId)
            // Explicit setter calls: Visualizer's setters return a status code, not Unit.
            viz.setCaptureSize(min(1024, Visualizer.getCaptureSizeRange()[1]))
            viz.setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(v: Visualizer?, bytes: ByteArray, rate: Int) {
                        _wave.value = FloatArray(bytes.size) { i ->
                            ((bytes[i].toInt() and 0xFF) - 128) / 128f
                        }
                    }

                    override fun onFftDataCapture(v: Visualizer?, bytes: ByteArray, rate: Int) {
                        val n = bytes.size / 2
                        _spectrum.value = FloatArray(n - 1) { k ->
                            val re = bytes[2 * (k + 1)].toFloat()
                            val im = bytes[2 * (k + 1) + 1].toFloat()
                            (ln(1f + hypot(re, im)) / ln(182f)).coerceIn(0f, 1f)
                        }
                    }
                },
                Visualizer.getMaxCaptureRate() / 2,
                true,
                true
            )
            viz.setEnabled(true)
            visualizer = viz
        } catch (e: Exception) {
            // Missing RECORD_AUDIO permission or unsupported device: UI falls back to idle.
            visualizer = null
        }
    }

    fun release() {
        visualizer?.let { viz ->
            viz.setEnabled(false)
            viz.release()
        }
        visualizer = null
        _wave.value = FloatArray(0)
        _spectrum.value = FloatArray(0)
    }
}
