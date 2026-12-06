package com.vexo.studio.engine.scene

import com.vexo.studio.model.CompositionNode
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.LayerNode
import com.vexo.studio.model.VexoProject

/** Make a new post-effect live immediately without introducing an invalid reference. */
internal object AuralisEffectSource {
    fun supports(config: LayerConfig) = config is LayerConfig.BlurEffect ||
        config is LayerConfig.RgbSplitEffect || config is LayerConfig.MotionBlurEffect || config is LayerConfig.MirrorEffect

    fun add(project: VexoProject, hostIndex: Int, selectedId: String?, effect: LayerNode): VexoProject? {
        if (!supports(effect.config) || project.compositions.sumOf { it.layers.size } >= 2048) return null
        val host = project.compositions.firstOrNull { it.index == hostIndex } ?: return null
        fun route(index: Int): LayerNode = effect.copy(config = when (val config = effect.config) {
            is LayerConfig.BlurEffect -> config.copy(sourceCompositionIndex = index)
            is LayerConfig.RgbSplitEffect -> config.copy(targetCompositionIndex = index)
            is LayerConfig.MotionBlurEffect -> config.copy(targetCompositionIndex = index)
            is LayerConfig.MirrorEffect -> config.copy(targetCompositionIndex = index)
            else -> config
        })
        for (source in project.compositions.asSequence().filter { it.index != hostIndex }
            .filter { comp -> comp.layers.any { it.common.visible } }.sortedBy { it.index == 0 }) {
            val candidate = project.copy(compositions = project.compositions.map {
                if (it.index == hostIndex) it.copy(layers = it.layers + route(source.index)) else it
            })
            if (SceneGraph.introducedRouteProblem(project, candidate) == null) return candidate
        }
        if (project.compositions.size >= 64) return null
        val sourceLayer = host.layers.firstOrNull { it.common.id == selectedId && it.common.visible && !it.common.locked }
            ?: host.layers.firstOrNull { it.common.visible && !it.common.locked && !supports(it.config) } ?: return null
        val newIndex = generateSequence(1) { it + 1 }.first { next -> project.compositions.none { it.index == next } }
        val source = CompositionNode(index = newIndex, name = "${effect.common.name} source", layers = listOf(sourceLayer))
        val candidate = project.copy(compositions = project.compositions.map {
            if (it.index == hostIndex) it.copy(layers = it.layers.map { layer ->
                if (layer.common.id == sourceLayer.common.id) route(newIndex) else layer
            }) else it
        } + source)
        return candidate.takeIf { SceneGraph.introducedRouteProblem(project, it) == null }
    }
}
