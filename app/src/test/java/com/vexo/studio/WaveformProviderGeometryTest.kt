package com.vexo.studio

import com.vexo.studio.engine.audio.AudioProviderEngine
import com.vexo.studio.engine.audio.ContinuousSpectrum
import com.vexo.studio.model.AudioProviderConfig
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.SampleProviderType
import com.vexo.studio.model.StudioSceneCatalog
import org.junit.Assert.*
import org.junit.Test

class WaveformProviderGeometryTest {
    @Test fun mirrorRepeatAndEdgeGapPreserveSignedTransientsOnOddCanvas() {
        val source = floatArrayOf(0f, -.9f, .2f, .4f, 0f, .8f, -.2f, 0f, .1f)
        val actual = FloatArray(9)
        ContinuousSpectrum.remapWaveform(source, actual, gap=1, repeats=2, mirror=true)
        assertArrayEquals(floatArrayOf(0f, -.9f, .8f, -.9f, .8f, -.9f, .8f, -.9f, 0f), actual, .0001f)
        assertEquals(-.9f, source[1], 0f)
    }

    @Test fun providerChangesOnlyOptedInWaveformsAndMatchesTheWaveformPeakBars() {
        val samples = FloatArray(256) { i ->
            when (i) {
                25 -> -.75f
                203 -> .85f
                else -> 0f
            }
        }
        val legacyConfig = AudioProviderConfig(
            fftSize=256,sampleOutCount=9,sampleProvider=SampleProviderType.WAVEFORM,
            startAndEndGap=1,mirrorSamples=true,repeatSamples=2,
            attackMs=0f,releaseMs=0f,smooth=1f,preSmooth=0f,filterRadius=0,outputMultiplier=1f
        )
        fun run(config: AudioProviderConfig) =
            AudioProviderEngine(config).process(samples, 48000, 16f, 1, true, false)
        val legacy = run(legacyConfig)
        val plainLegacy = run(legacyConfig.copy(startAndEndGap=0,mirrorSamples=false,repeatSamples=1))
        assertArrayEquals(plainLegacy.waveform, legacy.waveform, 0f)

        val shaped = run(legacyConfig.copy(continuousSpectrum=true))
        assertEquals(0f, shaped.waveform.first(), 0f)
        assertEquals(0f, shaped.waveform.last(), 0f)
        assertTrue(shaped.waveform.any { it < -.5f })
        assertTrue(shaped.waveform.any { it > .5f })
        for (i in shaped.waveform.indices) {
            assertEquals(shaped.waveform[i], shaped.waveform[shaped.waveform.lastIndex-i], .0001f)
            assertEquals(kotlin.math.abs(shaped.waveform[i]), shaped.bars[i], .0001f)
        }

        val spectrum = run(legacyConfig.copy(continuousSpectrum=true,sampleProvider=SampleProviderType.SPECTRUM2))
        assertArrayEquals(shaped.waveform, spectrum.waveform, .0001f)
    }

    @Test fun theThreeCatalogArrangementsKeepTheirNamesAndSeparateWaveAndSpectrum() {
        val scenes = StudioSceneCatalog.all()
        assertEquals(70, scenes.size)
        val names = setOf("Thunder Gate", "Signal Tunnel", "Broken Halo")
        val matching = scenes.filter { it.name in names }
        assertEquals(names, matching.map { it.name }.toSet())
        for (scene in matching) {
            val layers = scene.compositions.flatMap { it.layers }.mapNotNull { it.config as? LayerConfig.Bars }
            assertTrue(scene.name, layers.any { !it.signedWaveform && it.audioProviderIndex == 1 })
            val trace = layers.single { it.signedWaveform }
            val provider = scene.audioProviders.single { it.index == trace.audioProviderIndex }
            assertEquals(2, provider.index)
            assertTrue(scene.name, provider.continuousSpectrum && provider.startAndEndGap > 0)
            assertTrue(scene.name, provider.mirrorSamples || provider.repeatSamples > 1)
        }
        assertEquals(3, matching.map { scene ->
            scene.compositions.flatMap { it.layers }.mapNotNull { it.config as? LayerConfig.Bars }
                .single { it.signedWaveform }.creativeStyle
        }.distinct().size)
    }
}
