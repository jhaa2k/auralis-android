package com.vexo.studio

import com.vexo.studio.data.AveeJsonCodec
import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.engine.audio.AudioProviderEngine
import com.vexo.studio.engine.audio.normalizedFrequencyEdge
import com.vexo.studio.engine.scene.LegacySpriteProfile
import com.vexo.studio.engine.scene.ParticleSimulator
import com.vexo.studio.engine.scene.SceneGraph
import com.vexo.studio.model.AudioProviderConfig
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.MeasureWhat
import com.vexo.studio.model.SampleProviderType
import com.vexo.studio.model.VexoProject
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class AuralisReferenceEngineTest {
    @Test fun referenceValuesSurviveNativeAndVizRoundTrips() {
        val project = AveeJsonCodec.importFromText("""
            {"compositions":[{"elements":[
                {"objType":"AudioProvider","fftSize":{"v":7},"filterStrength":{"v":2},"freqShift":{"v":1}},
                {"objType":"Image","generatedAlbumArtHint":{"v":7},"generatedAlbumArtColor":{"v":-16711936},
                "saturation":{"v":"Beat 0.7 0.3"},"opacityStrength":{"v":3.4},"transparencyStrength":{"v":2.8}},
                {"objType":"Particles","endSizeZFactor":{"v":24},"customImage":{"v":"composition:1"}},
                {"objType":"RgbSplitEffect","color":{"v":-8355712}},
                {"objType":"BlurEffect","color":{"v":-16776961}}]},
                {"elements":[{"objType":"Image"}]}]}
        """.trimIndent())
        fun validate(p: VexoProject) {
            val dsp = p.audioProviders.first()
            assertEquals(128, dsp.fftSize)
            assertEquals(2f, dsp.filterStrength, 0f)
            assertEquals(1f, dsp.freqShift, 0f)
            val (image, particles, rgb, blur) = p.compositions.first().layers.map { it.config }
            image as LayerConfig.Image
            assertTrue(image.generatedAlbumArtHintShiftHue && image.generatedAlbumArtHintNoText && image.generatedAlbumArtHintForceGen)
            assertEquals(-16711936, image.generatedAlbumArtColorArgb)
            assertEquals(MeasureWhat.BEAT, image.saturationMeasure?.measureWhat)
            assertEquals(.7f, requireNotNull(image.saturationMeasure).amountA, 0f)
            assertEquals(3.4f, image.opacityStrength, 0f)
            assertEquals(2.8f, image.transparencyStrength, 0f)
            particles as LayerConfig.Particles
            assertEquals(24f, particles.endSizeZFactor, 0f)
            assertEquals(setOf(1), SceneGraph.referencesOf(particles))
            assertEquals(-8355712, (rgb as LayerConfig.RgbSplitEffect).colorArgb)
            assertEquals(-16776961, requireNotNull((blur as LayerConfig.BlurEffect).effectTintArgb))
        }
        validate(project)
        validate(NativeVexCodec.decode(NativeVexCodec.encode(project)))
        validate(AveeJsonCodec.importFromText(AveeJsonCodec.exportAveeScene(project)))
    }

    @Test fun extraDspStrengthAddsASecondSmoothingPassAndKeepsGap() {
        val config = AudioProviderConfig(fftSize = 128, sampleOutCount = 24, lowerHz = 80f, higherHz = 3600f,
            sampleProvider = SampleProviderType.SPECTRUM, continuousSpectrum = true, startAndEndGap = 2,
            filterRadius = 2, smooth = 1f, preSmooth = 0f, aWeight = 0f, attackMs = 1f)
        val samples = FloatArray(128) { sin(it * 2.0 * PI * 1250.0 / 8000).toFloat() }
        fun render(strength: Float) = AudioProviderEngine(config.copy(filterStrength = strength))
            .process(samples, 8000, 16f, 1, true, false).bars
        val at1 = render(1f)
        val at2 = render(2f)
        assertEquals(128, AudioProviderEngine.sanitizeFftSize(128))
        assertTrue(at1.indices.any { abs(at1[it] - at2[it]) > .000001f })
        assertTrue(at2.all { it.isFinite() && it >= 0f })
        assertEquals(0f, at2[0], 0f)
        assertEquals(0f, at2[23], 0f)
        val focused = (0..32).map { normalizedFrequencyEdge(it / 32f, 1f) }
        assertEquals(.8f, focused.first(), .0001f)
        assertEquals(1f, focused.last(), .0001f)
        assertTrue(focused.zipWithNext().all { (a, b) -> b > a })
        assertEquals(.5f, normalizedFrequencyEdge(.2f, .3f), 0f)
    }

    @Test fun particleDepthSizeAndLimitsAreSafe() {
        val cfg = LayerConfig.Particles(countLimit = 10, spawnTimeSec = .025f, lifetimeSec = 1f,
            perspectiveDepth = 600f, perspectiveFov = 60f, vectorAngleZ = 1f, speed = 240f)
        fun sizes(config: LayerConfig.Particles): FloatArray {
            val sim = ParticleSimulator(10)
            repeat(20) { sim.step(config, null, 1f / 30, it / 30f, it / 30f, true) }
            assertTrue(sim.activeCount > 0)
            return sim.outSize.copyOf(sim.activeCount)
        }
        assertFalse(sizes(cfg).contentEquals(sizes(cfg.copy(endSizeZFactor = 40f))))
        assertArrayEquals(sizes(cfg.copy(perspectiveDepth = 0f)), sizes(cfg.copy(perspectiveDepth = 0f, endSizeZFactor = 40f)), 0f)
        assertTrue(sizes(cfg.copy(perspectiveFov = 180f, fadeInAndOutTime = 0f)).all { it.isFinite() })
        assertTrue(sizes(cfg.copy(perspectiveFov = 180f, fadeInAndOutTime = .5f)).all { it.isFinite() })
    }

    @Test fun proceduralFlareSpritesAreDistinct() {
        val star = "internalres:lens_flare"
        val streak = "internalres:lens_flare_2"
        assertTrue(LegacySpriteProfile.flareAlpha(star, 0f, .5f) > LegacySpriteProfile.flareAlpha(streak, 0f, .5f))
        assertTrue(LegacySpriteProfile.flareAlpha(streak, .5f, 0f) > LegacySpriteProfile.flareAlpha(streak, 0f, .5f))
        assertTrue(LegacySpriteProfile.alpha("internalres:particle_sharp", .72f) < LegacySpriteProfile.alpha("internalres:particle_circle_w_a_64", .72f))
    }
}
