package com.vexo.studio

import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.data.PresetDraft
import com.vexo.studio.data.TemplateDiagnostics
import com.vexo.studio.engine.scene.DynamicSpectrum
import com.vexo.studio.engine.scene.PresetCategory
import com.vexo.studio.engine.scene.PresetPreviewData
import com.vexo.studio.engine.scene.SceneGraph
import com.vexo.studio.engine.scene.SpectrumCreativeControls
import com.vexo.studio.engine.scene.SpectrumStudioMesh
import com.vexo.studio.model.AspectRatioPreset
import com.vexo.studio.model.CanvasConfig
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.ModernDefaultPresets
import com.vexo.studio.model.StudioSceneCatalog
import com.vexo.studio.model.VexoProject
import org.junit.Assert.*
import org.junit.Test

class ModernDefaultPresetsTest {
    @Test fun curatedPresetsAreCompactDistinctAndKeepTheLegacyCatalog() {
        val all = ModernDefaultPresets.designs
        assertEquals(11, all.size)
        val legacy = StudioSceneCatalog.all()
        assertEquals(70, legacy.size)
        assertEquals(11, all.map { it.id }.toSet().size)
        assertTrue(all.none { it.name in legacy.map { legacyPreset -> legacyPreset.name } })
        assertTrue(all.all { it.compositions.single().layers.size <= 3 })
        val signatures = all.map { p ->
            p.compositions.single().layers.mapNotNull { layer ->
                (layer.config as? LayerConfig.Bars)?.let { it.creativePath to it.creativeStyle }
            }
        }
        assertEquals(all.size, signatures.toSet().size)
        assertTrue(PresetPreviewData.matches(all.single { it.name == "Zero Line" }, "ivory bass", PresetCategory.WAVE))
        assertTrue(PresetPreviewData.matches(all.single { it.name == "Quiet Orbit" }, "orbit", PresetCategory.GEOMETRIC))
    }

    @Test fun bothCanvasOrientationsHaveValidEditableAnimatedGeometry() {
        for (template in ModernDefaultPresets.designs) {
            val roundTrip = NativeVexCodec.decode(NativeVexCodec.encode(template))
            assertEquals(template.id, roundTrip.id)
            for (ratio in listOf(AspectRatioPreset.RATIO_16_9, AspectRatioPreset.RATIO_9_16)) {
                val stage = VexoProject(canvas = CanvasConfig(aspectRatio = ratio))
                val draft = PresetDraft.create(stage, roundTrip, "file:///local-song.wav")
                assertEquals(ratio, draft.canvas.aspectRatio)
                assertEquals(ratio, draft.exportSettings.aspectRatio)
                assertEquals("file:///local-song.wav", draft.audioUri)
                assertTrue(template.name, TemplateDiagnostics.inspect(draft).issues.isEmpty())
                val (w, h) = if (ratio == AspectRatioPreset.RATIO_16_9) 256 to 144 else 144 to 256
                for (layer in SceneGraph.resolveOutput(draft, 0).order.flatMap { it.layers }) {
                    val bars = layer.config as? LayerConfig.Bars ?: continue
                    val provider = draft.audioProviders.single { it.index == bars.audioProviderIndex }
                    fun positions(time: Float): List<Pair<Float, Float>> {
                        val sample = PresetPreviewData.sample(provider, time)
                        val copy = DynamicSpectrum.evaluate(bars, sample, (time * 1000).toLong())
                        val values = SpectrumCreativeControls.resample(copy, if (copy.signedWaveform) sample.waveform else sample.bars)
                        val positions = mutableListOf<Pair<Float, Float>>()
                        SpectrumStudioMesh.emit(copy, values, null, w, h) { x, y, _ ->
                            assertTrue(template.name, x.isFinite() && y.isFinite())
                            positions += x to y
                        }
                        assertTrue(template.name, positions.isNotEmpty() && positions.size % 3 == 0)
                        return positions
                    }
                    assertNotEquals("${template.name}: ${layer.common.name}", positions(.12f), positions(.38f))
                }
            }
        }
    }
}
