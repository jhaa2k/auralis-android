package com.vexo.studio

import com.vexo.studio.engine.audio.AudioDynamics
import com.vexo.studio.engine.audio.FftProcessor
import com.vexo.studio.engine.audio.SpectralOnsetDetector
import com.vexo.studio.model.AudioProviderConfig
import com.vexo.studio.model.WindowType
import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.*
import org.junit.Test

class Phase121AudioAccuracyTest {
    @Test fun dcOffsetDoesNotClipCorrectedSpectrum() {
        val n = 1024
        val input = FloatArray(n) { i ->
            if (i < n / 4) 1f else -1f
        }
        val bins = FloatArray(n / 2)
        FftProcessor(n, WindowType.RECTANGULAR).computeLinearMagnitudes(input, bins)
        assertEquals(0f, bins[0], 0.0001f)
        assertEquals((4 * sin(PI / 4) / PI).toFloat(), bins[1], 0.001f)
    }

    @Test fun frequencyBoundaryBelongsToOnlyOneBand() {
        val bins = FloatArray(128)
        bins[5] = 1f
        assertEquals(0f, AudioDynamics.bandEnergy(bins, 50f, 20f, 250f, 1f), 0f)
        assertTrue(AudioDynamics.bandEnergy(bins, 50f, 250f, 4000f, 1f) > 0f)
    }

    @Test fun unresolvedFrequencyBandDoesNotBorrowAdjacentBin() {
        val bins = FloatArray(128) { 1f }
        assertEquals(0f, AudioDynamics.bandEnergy(bins, 500f, 20f, 250f, 1f), 0f)
    }

    @Test fun largeFftStillRespondsToBassTransientWithoutRepeatedTriggers() {
        val bins = FloatArray(4096)
        val detector = SpectralOnsetDetector()
        val config = AudioProviderConfig(onsetBassBias = .9f, onsetNoiseFloor = .01f, beatSensitivity = 1.5f)
        val spacing = 48000f / 8192f
        assertFalse(detector.update(bins, spacing, 16f, config))
        bins[17] = .25f
        assertTrue(detector.update(bins, spacing, 16f, config))
        repeat(20) { assertFalse(detector.update(bins, spacing, 16f, config)) }
        detector.reset()
        assertFalse(detector.update(bins, spacing, 16f, config))
    }
}
