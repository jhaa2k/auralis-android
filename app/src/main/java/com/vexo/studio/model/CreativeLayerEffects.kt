package com.vexo.studio.model

import com.vexo.studio.engine.scene.SceneGraph

/** Editable, native layer effects. Each recipe uses a distinct image shader mode. */
enum class CreativeLayerEffect(
    val label: String,
    val hint: String,
    val distortion: CreativeDistortion,
    private val amount: Float,
    private val frequency: Float,
    private val speed: Float
) {
    FISHEYE("Fisheye", "Round lens bend", CreativeDistortion.FISHEYE, .55f, 6f, 0f),
    TWIRL("Twirl", "Soft center twist", CreativeDistortion.TWIRL, .58f, 6f, .16f),
    RIPPLE("Ripple", "Animated water rings", CreativeDistortion.RIPPLE, .72f, 5f, .28f),
    SLICE_SHIFT("Slice Shift", "Offset scan bands", CreativeDistortion.SLICE_SHIFT, .62f, 11f, .14f),
    ECHO("Echo", "Two offset trails", CreativeDistortion.ECHO, .68f, 7f, .12f),
    CONTOUR("Contour", "Luminous edges", CreativeDistortion.CONTOUR, .88f, 10f, 0f);

    fun config(sourceIndex: Int): LayerConfig.Image = LayerConfig.Image(
        sourceType = ImageSourceType.COMPOSITION,
        sourceCompositionIndex = sourceIndex,
        keepAspectRatio = false,
        creative = CreativeImageConfig(distortion = distortion, amount = amount, frequency = frequency, speed = speed)
    )

    data class Applied(val project: VexoProject, val effectLayer: LayerNode)

    /** Isolate the selected layer on a transparent bus without changing the rest of its stack. */
    fun apply(project: VexoProject, compIndex: Int, sourceId: String?): Applied? {
        val composition = project.compositions.firstOrNull { it.index == compIndex } ?: return null
        val source = composition.layers.firstOrNull { it.common.id == sourceId } ?: return null
        // A full-frame overwrite would erase the surrounding stack outside the source.
        if (!source.common.visible || source.common.locked || source.common.blendMode == BlendMode.OVERWRITE || project.compositions.size >= 64 ||
            project.compositions.sumOf { it.layers.size } >= 2048) return null
        val highestIndex = project.compositions.maxOf { it.index }
        if (highestIndex == Int.MAX_VALUE) return null
        val busIndex = highestIndex + 1
        val bus = CompositionNode(
            index = busIndex, name = "Source · ${source.common.name}",
            // The parent blend needs its original backdrop; blend normally inside the isolation.
            layers = listOf(source.copy(common = source.common.copy(blendMode = BlendMode.PRE_MUL_ALPHA)))
        )
        val layer = LayerNode(
            LayerType.IMAGE,
            LayerCommon(
                name = "$label · ${source.common.name}",
                blendMode = source.common.blendMode,
                groupName = source.common.groupName
            ),
            config(busIndex)
        )
        val result = project.copy(compositions = project.compositions.map {
            if (it.index != compIndex) it
            else it.copy(layers = it.layers.map { current -> if (current.common.id == sourceId) layer else current })
        } + bus)
        return if (SceneGraph.introducedRouteProblem(project, result) != null) null else Applied(result, layer)
    }
}
