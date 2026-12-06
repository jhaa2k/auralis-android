package com.vexo.studio.engine.scene

import com.vexo.studio.model.CompositionNode
import com.vexo.studio.model.LayerCommon
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.LayerNode
import com.vexo.studio.model.LayerType
import com.vexo.studio.model.VexoProject
import org.junit.Assert.*
import org.junit.Test

class AuralisEffectSourceTest {
    private val source = LayerNode(LayerType.BARS, LayerCommon(name = "Editable bars"), LayerConfig.Bars())
    private val effects = listOf(
        LayerType.BLUR_EFFECT to LayerConfig.BlurEffect(),
        LayerType.RGB_SPLIT_EFFECT to LayerConfig.RgbSplitEffect(),
        LayerType.MOTION_BLUR_EFFECT to LayerConfig.MotionBlurEffect(),
        LayerType.MIRROR_EFFECT to LayerConfig.MirrorEffect(),
    )

    @Test fun createsARealSourceForEachEffectOnSingleComposition() {
        val single = VexoProject(compositions = listOf(CompositionNode(index = 0, name = "Output", layers = listOf(source))))
        for ((type, config) in effects) {
            val effect = LayerNode(type, LayerCommon(), config)
            val edited = requireNotNull(AuralisEffectSource.add(single, 0, source.common.id, effect))
            assertEquals(source, edited.compositions.single { it.index == 1 }.layers.single())
            assertEquals(effect.common.id, edited.compositions.single { it.index == 0 }.layers.single().common.id)
            assertEquals(setOf(1), SceneGraph.dependenciesOf(edited.compositions.first()))
            assertFalse(SceneGraph.resolve(edited).hasCycle)
        }
    }

    @Test fun refusesEmptyProjectRatherThanAddingInvisibleEffect() {
        val single = VexoProject(compositions = listOf(CompositionNode(index = 0, name = "Output")))
        assertNull(AuralisEffectSource.add(single, 0, null,
            LayerNode(LayerType.MIRROR_EFFECT, LayerCommon(), LayerConfig.MirrorEffect())))
    }
}
