package com.vexo.studio

import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.engine.scene.SceneGraph
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test

class CreativeLayerEffectsTest {
    private val original = LayerNode(
        LayerType.SHAPE,
        LayerCommon(name = "Orbit", posX = .31f, opacity = .6f, blendMode = BlendMode.SCREEN, groupName = "Titles"),
        LayerConfig.Shape(sides = 5)
    )
    private val below = original.copy(common = LayerCommon(name = "Below"))
    private val above = original.copy(common = LayerCommon(name = "Above"))
    private val project = VexoProject(compositions = listOf(CompositionNode(layers = listOf(below, original, above))))

    @Test fun eachEffectIsDistinctRoutedAtSameStackPositionAndNativeSerializable() {
        val modes = CreativeLayerEffect.entries.map { effect ->
            val (next, layer) = checkNotNull(effect.apply(project, 0, original.common.id))
            assertEquals(listOf(below, layer, above), next.compositions[0].layers)
            val config = layer.config as LayerConfig.Image
            assertEquals(ImageSourceType.COMPOSITION, config.sourceType)
            assertEquals(BlendMode.SCREEN, layer.common.blendMode)
            assertEquals("Titles", layer.common.groupName)
            val bus = next.compositions.single { it.index == config.sourceCompositionIndex }
            assertEquals(original.copy(common = original.common.copy(blendMode = BlendMode.PRE_MUL_ALPHA)), bus.layers.single())
            assertTrue(config.creative.amount > 0f)
            assertFalse(SceneGraph.resolve(next).hasCycle)
            assertEquals(next, NativeVexCodec.decode(NativeVexCodec.encode(next)))
            config.creative.distortion
        }
        assertEquals(6, modes.toSet().size)
        // Old shader selectors are integer uniforms; additions must remain append-only.
        assertEquals(4, CreativeDistortion.ZOOM_PULSE.ordinal)
        assertEquals((5..10).toList(), modes.map { it.ordinal })
    }

    @Test fun lockedHiddenOverwriteAndCyclicSourcesAreNotApplied() {
        val effect = CreativeLayerEffect.RIPPLE
        for (common in listOf(original.common.copy(locked = true), original.common.copy(visible = false), original.common.copy(blendMode = BlendMode.OVERWRITE))) {
            val blocked = project.copy(compositions = listOf(CompositionNode(layers = listOf(original.copy(common = common)))))
            assertNull(effect.apply(blocked, 0, original.common.id))
        }
        val self = original.copy(type = LayerType.IMAGE, config = LayerConfig.Image(sourceType = ImageSourceType.COMPOSITION, sourceCompositionIndex = 0))
        assertNull(effect.apply(project.copy(compositions = listOf(CompositionNode(layers = listOf(self)))), 0, self.common.id))
        assertNull(effect.apply(project, 0, "missing"))
    }
}
