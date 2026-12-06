package com.vexo.studio.data

import com.vexo.studio.engine.scene.SceneGraph
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.LayerType
import com.vexo.studio.model.SampleProviderType
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SignalRoomReferenceTest {
    @Test fun decodesAllNineSuppliedGroupsWithAcyclicEffectRouting() {
        val relative = "src/main/assets/reference/signal-room.json"
        val sample = sequenceOf(File(relative), File("app", relative)).first { it.isFile }
        val project = sample.inputStream().use { AveeJsonCodec.importAuto(it, "Signal Room Reference") }
        val audio = project.audioProviders.single()
        assertEquals(SampleProviderType.SPECTRUM, audio.sampleProvider)
        assertEquals(8192, audio.fftSize)
        assertEquals(100, audio.sampleOutCount)
        assertEquals(52.5f, audio.lowerHz, .001f)
        assertEquals(500f, audio.higherHz, .001f)
        assertEquals(.753f, audio.outputMultiplier, .001f)
        val source = project.compositions.single { it.index == 1 }
        assertEquals("Reference source", source.name)
        assertEquals(listOf(LayerType.IMAGE, LayerType.BARS, LayerType.TEXT, LayerType.PARTICLES), source.layers.map { it.type })
        assertEquals(2089, (source.layers.last().config as LayerConfig.Particles).countLimit)
        val output = project.compositions.single { it.index == 0 }
        assertEquals(listOf(LayerType.BLUR_EFFECT, LayerType.RGB_SPLIT_EFFECT, LayerType.MOTION_BLUR_EFFECT, LayerType.MIRROR_EFFECT),
            output.layers.map { it.type })
        assertEquals(setOf(1), SceneGraph.dependenciesOf(output))
        assertFalse(SceneGraph.resolve(project).hasCycle)
    }
}
