package com.vexo.studio.model

import com.vexo.studio.model.CreativeSpectrumPath as Path
import com.vexo.studio.model.CreativeSpectrumStyle as Style
import java.util.UUID

/** Curated, editable designs. Legacy factory presets are still available separately. */
internal object ModernDefaultPresets {
    private val low = AudioProviderConfig(
        index = 1, tag = "Bass", lowerHz = 28f, higherHz = 630f, fftSize = 4096,
        sampleOutCount = 96, continuousSpectrum = true, outputMultiplier = 3.6f,
        onsetMode = AudioOnsetMode.SPECTRAL_FLUX, onsetBassBias = .83f, attackMs = 7f, releaseMs = 105f,
    )
    private val high = low.copy(
        index = 2, tag = "Detail", lowerHz = 440f, higherHz = 14500f, fftSize = 2048,
        outputMultiplier = 4.3f, attackMs = 10f, releaseMs = 120f, onsetBassBias = .18f,
    )

    private fun signal(
        name: String, path: Path, style: Style, from: Long, to: Long = from,
        x: Float = .5f, y: Float = .5f, width: Float = .8f, height: Float = width,
        gain: Float = .77f, provider: Int = 1, count: Int = 58, wave: Boolean = false,
        angle: Float = 0f, radius: Float = .23f, gap: Float = 0f, opacity: Float = 1f,
        mirror: Boolean = false, alternating: Boolean = false,
        modify: (LayerConfig.Bars) -> LayerConfig.Bars = { it },
    ) = LayerNode(
        LayerType.BARS,
        LayerCommon(name = name, posX = x, posY = y, scaleX = width, scaleY = height,
            rotationDeg = angle, opacity = opacity),
        modify(LayerConfig.Bars(
            creativePath = path, creativeStyle = style, audioProviderIndex = provider,
            colorFromArgb = from.toInt(), colorToArgb = to.toInt(), barCount = count,
            circleRadius = radius, pathGap = gap, mirror = mirror, alternatingDirection = alternating,
            heightScale = gain, minHeightScale = .003f, maxHeightScale = .36f, barWidth = .61f,
            showPeaks = false, roundness = 1f, signedWaveform = wave, curveSubdivisions = if (wave) 4 else 1,
            preserveWavePeaks = wave, limitWaveOvershoot = wave, creativeStrokeWidth = 2.2f,
        ))
    )

    private fun caption(y: Float, tint: Long = 0xFFF1F2F5, x: Float = .5f) = LayerNode(
        LayerType.TEXT,
        LayerCommon(name = "Track title", posX = x, posY = y, scaleX = .76f),
        LayerConfig.Text(
            text = "{Title}", colorArgb = tint.toInt(), fontSize = 30,
            bold = true, letterSpacing = .075f, shadowRadius = 0f, shadowOffsetY = 0f,
            textCase = TextCase.UPPERCASE, autoFit = true,
        )
    )

    private fun design(slug: String, title: String, ink: Long, edge: Long, vararg layers: LayerNode): VexoProject {
        val id = UUID.nameUUIDFromBytes("vexo-modern-$slug".encodeToByteArray()).toString()
        val usedProviders = layers.mapNotNull { (it.config as? LayerConfig.Bars)?.audioProviderIndex }.toSet()
        return VexoProject(
            id = id, name = title, updatedAtMs = 0L,
            canvas = CanvasConfig(backgroundColorArgb = ink.toInt(), backgroundGradientEnabled = true,
                backgroundEndColorArgb = edge.toInt(), backgroundAngleDeg = 118f),
            audioProviders = listOf(low, high).filter { it.index in usedProviders },
            compositions = listOf(CompositionNode(id = "$id-final", layers = layers.mapIndexed { index, layer ->
                layer.copy(common = layer.common.copy(id = "$id-layer-$index"))
            })),
        )
    }

    val designs: List<VexoProject> by lazy {
        listOf(
            design("auralis-sea-glass", "Sea Glass", 0xFF0B1519, 0xFF1C343D,
                signal("Sea glass orbit", Path.CIRCLE, Style.CAPSULE, 0xFF50ADAE, 0xFFA1E9D5,
                    y = .47f, radius = .29f, gain = .66f, count = 72),
                signal("Warm inner echo", Path.ARC, Style.TICKS, 0xFFBC735F, 0xFFFFB398,
                    y = .47f, radius = .20f, gain = .41f, count = 48, provider = 2, gap = .30f),
                caption(.80f, 0xFFF3F7F0)),
            design("zero-line", "Zero Line", 0xFF0D0F12, 0xFF1B1F26,
                signal("Ivory bass pulses", Path.LEGACY, Style.CAPSULE, 0xFF959CA5, 0xFFF4F3EB,
                    y = .55f, gain = .91f, count = 56, mirror = true),
                signal("Lime peak rail", Path.LEGACY, Style.DOTS, 0xFF9CCA52, 0xFFD5FF8B,
                    y = .66f, width = .67f, height = .27f, gain = .33f, provider = 2, count = 40),
                caption(.30f)),
            design("quiet-orbit", "Quiet Orbit", 0xFF071218, 0xFF10262B,
                signal("Bass orbit", Path.CIRCLE, Style.TICKS, 0xFF53B0A0, 0xFF8BF0D0,
                    y = .49f, radius = .30f, gain = .54f, count = 84),
                signal("Inner waveform arc", Path.ARC, Style.LINE, 0xFF6EC9CA, 0xFFAAF7E1,
                    y = .49f, radius = .21f, gain = .54f, provider = 2, count = 90, wave = true, gap = .23f),
                caption(.83f, 0xFFCAF3E9)),
            design("paper-signal", "Paper Signal", 0xFFE9E3D8, 0xFFCDC7BD,
                signal("Ink waveform", Path.LEGACY, Style.DOUBLE_LINE, 0xFF453E39, 0xFF171A1C,
                    y = .50f, gain = .64f, count = 100, wave = true),
                signal("Cobalt ticks", Path.LEGACY, Style.TICKS, 0xFF2257CA,
                    y = .63f, width = .65f, height = .31f, gain = .32f, provider = 2, count = 41),
                caption(.27f, 0xFF171A1C)),
            design("amber-stair", "Amber Stair", 0xFF17110E, 0xFF251D19,
                signal("Rising bass staircase", Path.DIAGONAL, Style.STEPS, 0xFFA75A32, 0xFFFFB372,
                    x = .43f, y = .50f, width = .72f, gain = .66f, count = 48) { it.copy(stepCount = 7) },
                signal("Fine counterweight", Path.LEGACY, Style.DASH, 0xFFECD2A3,
                    x = .74f, y = .71f, width = .26f, height = .43f, gain = .35f, provider = 2, count = 24),
                caption(.82f, 0xFFFFDABD, .41f)),
            design("split-meter", "Split Meter", 0xFF151021, 0xFF1D1628,
                signal("Left bass meter", Path.LEGACY, Style.STACK_DOTS, 0xFFA48CF7, 0xFFCBB5FF,
                    x = .28f, y = .56f, width = .38f, height = .72f, count = 30, gain = .82f),
                signal("Right detail meter", Path.LEGACY, Style.CAPSULE, 0xFFE96DB2, 0xFFFFA5D5,
                    x = .72f, y = .56f, width = .38f, height = .72f, provider = 2, count = 32, gain = .73f),
                caption(.39f, 0xFFF2E9FF)),
            design("folded-prism", "Folded Prism", 0xFF0B1223, 0xFF111C31,
                signal("Bass triangle", Path.TRIANGLE, Style.OUTLINE, 0xFF567FF4, 0xFFA6BBFC,
                    y = .47f, count = 66, radius = .27f, gain = .46f),
                signal("Inset prisms", Path.TRIANGLE, Style.DIAMOND, 0xFF78BFE9, 0xFFD9ECFF,
                    y = .47f, count = 42, provider = 2, radius = .18f, angle = 180f, gain = .31f),
                caption(.82f, 0xFFDFEAFF)),
            design("soft-fold", "Soft Fold", 0xFF15132C, 0xFF272449,
                signal("Broad silk ribbon", Path.SINE, Style.RIBBON, 0xFF6C79E8, 0xFFBD9AF5,
                    y = .49f, width = .83f, height = .56f, count = 96, wave = true, gain = .9f) {
                    it.copy(pathTurns = 1.2f, pathSpread = .16f, waveRibbonWidth = 1.5f)
                },
                signal("Offbeat trace", Path.LEGACY, Style.LINE, 0xFFC0BEF1,
                    y = .66f, width = .69f, height = .39f, provider = 2, count = 80, wave = true,
                    gain = .55f, opacity = .68f),
                caption(.25f, 0xFFE6DEFF)),
            design("mint-beacon", "Mint Beacon", 0xFF0A1711, 0xFF101F19,
                signal("Open bass arcs", Path.ARC, Style.CAPPED, 0xFF75A776, 0xFFB1F69A,
                    x = .38f, y = .48f, radius = .23f, angle = -36f, gap = .28f, count = 65, gain = .58f),
                signal("Outer detail arc", Path.ARC, Style.DOTS, 0xFFBBF9A2,
                    x = .38f, y = .48f, radius = .32f, angle = 144f, gap = .56f, count = 35, gain = .42f, provider = 2),
                caption(.73f, 0xFFD9F6CF, .62f)),
            design("rose-grid", "Rose Grid", 0xFF1D151B, 0xFF291C26,
                signal("Square bass frame", Path.SQUARE, Style.TICKS, 0xFF9C536D, 0xFFEB8FB3,
                    y = .49f, radius = .28f, count = 72, gain = .43f, alternating = true),
                signal("Diagonal center echo", Path.DIAGONAL, Style.LINE, 0xFFF5C2D8,
                    y = .49f, width = .38f, height = .44f, count = 72, wave = true, gain = .49f, provider = 2),
                caption(.83f, 0xFFF8DBE8)),
            design("blue-ticks", "Blue Ticks", 0xFF0C1520, 0xFF172D46,
                signal("Wide peak ticks", Path.LEGACY, Style.TICKS, 0xFF6996D1, 0xFFB1E7FF,
                    y = .54f, width = .85f, height = .82f, count = 65, gain = .90f, mirror = true),
                signal("Subtle waveform base", Path.LEGACY, Style.FILL, 0xFF4472BC, 0xFF8CD3F4,
                    y = .63f, width = .85f, height = .44f, count = 100, gain = .54f, provider = 2,
                    wave = true, opacity = .45f),
                caption(.32f, 0xFFDEF2FF)),
        )
    }
}
