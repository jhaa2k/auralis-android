package com.vexo.studio.model

import java.util.UUID

/** The studio's original poster editions. Saved and imported projects are left intact. */
internal object AuralisLookbook {
    data class Edition(
        val name: String, val note: String, val ink: Int, val accent: Int, val paper: Int, val mark: Mark,
        val project: VexoProject
    )
    enum class Mark { DIAL, OFFSET, FOLD, INDEX, CROSS }

    val editions: List<Edition> by lazy {
        listOf(
            edition("Lithograph", "A stamped orbit with warm bass ticks", 0xFF151A35, 0xFFF3C593, 0xFFF9E8D3,
                Mark.DIAL, CreativeSpectrumPath.CIRCLE, CreativeSpectrumStyle.TICKS, ShapeCreativeGeometry.RING, 63),
            edition("Offset Print", "Two staggered planes with a folded trace", 0xFF3C1630, 0xFFFF928A, 0xFFF9DFD8,
                Mark.OFFSET, CreativeSpectrumPath.DIAGONAL, CreativeSpectrumStyle.CHEVRON, ShapeCreativeGeometry.DIAMOND, 42),
            edition("Folio", "Three spectral folds in indigo and ice", 0xFF26236C, 0xFFBFCFFF, 0xFFEAE7FF,
                Mark.FOLD, CreativeSpectrumPath.TRIANGLE, CreativeSpectrumStyle.DOUBLE_LINE, ShapeCreativeGeometry.LEGACY, 72),
            edition("Index 64", "Fine address marks across a matte field", 0xFF17392D, 0xFFB9E68C, 0xFFE6EDD8,
                Mark.INDEX, CreativeSpectrumPath.LEGACY, CreativeSpectrumStyle.BRACKET, ShapeCreativeGeometry.ARC, 64),
            edition("Crossfade", "A crossing pair of curves with soft trails", 0xFF402A22, 0xFFFFC978, 0xFFF6E9D0,
                Mark.CROSS, CreativeSpectrumPath.FIGURE_EIGHT, CreativeSpectrumStyle.RIBBON, ShapeCreativeGeometry.ARC, 84),
        )
    }

    fun newDraft(): VexoProject = editions.first().project.let { base ->
        base.copy(id = UUID.randomUUID().toString(), name = "Untitled study", updatedAtMs = System.currentTimeMillis(),
            compositions = base.compositions.map { it.copy(id = UUID.randomUUID().toString(),
                layers = it.layers.map { layer -> layer.copy(common = layer.common.copy(id = UUID.randomUUID().toString())) }) })
    }

    private fun edition(name: String, note: String, ink: Long, accent: Long, paper: Long, mark: Mark,
                        path: CreativeSpectrumPath, style: CreativeSpectrumStyle, shape: ShapeCreativeGeometry, count: Int): Edition {
        val id = UUID.nameUUIDFromBytes("auralis-edition-1-$name".encodeToByteArray()).toString()
        val circle = mark == Mark.DIAL
        val stamp = LayerNode(LayerType.SHAPE, LayerCommon(id = "$id-stamp", name = "Print mark",
            scaleX = if (circle) .80f else .67f, scaleY = .75f, rotationDeg = if (mark == Mark.OFFSET) 20f else 0f),
            LayerConfig.Shape(kind = if (mark == Mark.FOLD) ShapeKind.POLYGON else ShapeKind.ELLIPSE,
                sides = if (mark == Mark.FOLD) 3 else 6, creativeGeometry = shape, radius = .235f,
                fillMode = ShapeFillMode.SOLID, fillColorArgb = accent.toInt(),
                fillOpacity = .14f, strokeWidth = 2.5f, strokeColorArgb = accent.toInt()))
        val live = LayerNode(LayerType.BARS, LayerCommon(id = "$id-ink", name = "Reactive ink",
            posY = if (mark == Mark.INDEX) .58f else .48f, scaleX = .78f, scaleY = .77f),
            LayerConfig.Bars(creativePath = path, creativeStyle = style, audioProviderIndex = 1,
                colorFromArgb = accent.toInt(), colorToArgb = paper.toInt(), heightScale = .68f, minHeightScale = .012f,
                maxHeightScale = .58f, barCount = count, barWidth = .66f, circleRadius = if (circle) .29f else .25f,
                creativeStrokeWidth = 2.3f, showPeaks = false, mirror = mark == Mark.INDEX))
        val index = LayerNode(LayerType.TEXT, LayerCommon(id = "$id-index", name = "Edition stamp",
            posX = .77f, posY = .82f, scaleX = .31f, scaleY = .27f),
            LayerConfig.Text(text = "A / 0${mark.ordinal + 1}", fontSize = 33, letterSpacing = .14f,
                colorArgb = paper.toInt(), bold = true, shadowRadius = 0f))
        val source = AudioProviderConfig(index = 1, tag = "Ink response", lowerHz = 32f,
            higherHz = if (mark == Mark.INDEX) 10000f else 6800f, fftSize = 2048, sampleOutCount = 96,
            attackMs = 9f, releaseMs = 115f, outputMultiplier = 3.4f, continuousSpectrum = true)
        return Edition(name, note, ink.toInt(), accent.toInt(), paper.toInt(), mark,
            VexoProject(id = id, name = name, updatedAtMs = 0L, canvas = CanvasConfig(backgroundColorArgb = ink.toInt()),
                audioProviders = listOf(source),
                compositions = listOf(CompositionNode(id = "$id-canvas", name = "Artwork", layers = listOf(stamp, live, index)))))
    }
}
