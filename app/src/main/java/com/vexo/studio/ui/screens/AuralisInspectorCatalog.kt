package com.vexo.studio.ui.screens

/** Controls with a signal or rendering implementation, indexed by their legacy inspector title. */
internal object AuralisInspectorCatalog {
    data class Chapter(val title: String, val summary: String)

    private val map = mapOf(
        "General & Transform" to Chapter("Placement and blend", "Visibility, anchors, pixel position, scale and rotation"),
        "Audio reactive" to Chapter("Audio-driven transforms", "Drive position, scale, rotation or opacity"),
        "Surface Projection / 3D Perspective" to Chapter("Surface and perspective", "Pin corners or place the layer in 3D"),
        "Keyframe animation" to Chapter("Keyframes", "Animate at exact points in the timeline"),
        "Quick layer tools" to Chapter("Layer tools", "Copy, paste, align and save a layer style"),
        "Layer timing & fades" to Chapter("Timing and fades", "Set in and out points or fade durations"),
        "GENERAL & SPECTRUM" to Chapter("Sampling and spectrum", "Sample provider, FFT size, output and smoothing"),
        "HZ RANGE & FILTERING" to Chapter("Frequency and filters", "Lower and upper Hz, frequency shift and filters"),
        "RESPONSE & BEAT ENVELOPE" to Chapter("Response and beat", "Beat range, thresholds and pulse behavior"),
        "Source & fitting" to Chapter("Image source and fit", "Custom image, texture, composition and aspect ratio"),
        "Generated album art" to Chapter("Generated album art", "Fallback cover options and color"),
        "Image animation" to Chapter("Image animation", "GIF speed and audio-driven animation"),
        "Mask & chroma key" to Chapter("Mask and color key", "Mask image, mask mode and transparency"),
        "Color & opacity" to Chapter("Image color", "Two tints, color blend and saturation"),
        "Blur" to Chapter("Image blur", "Blurred border, divider and radius"),
        "Path & geometry" to Chapter("Bar path", "Horizontal line, circle, polygon and lettering"),
        "Primary segment" to Chapter("Segment 1", "Height limits, input direction and primary bar style"),
        "Secondary segment" to Chapter("Segment 2", "Second bar style, width and color"),
        "Audio response" to Chapter("Bar behavior", "Softness, reaction delays and audio provider"),
        "Colors" to Chapter("Colors", "Colors, gradients and tint"),
        "Content & typography" to Chapter("Text and typeface", "Text, font size, font asset and alignment"),
        "Color & effects" to Chapter("Text color and effects", "Fill, stroke, gradient and shadow"),
        "Emission" to Chapter("Emission", "Spawn interval, area, count and lifetime"),
        "Motion & forces" to Chapter("Particle behavior", "Speed, gravity and force field"),
        "Particle side wave" to Chapter("Particle side wave", "Frequency, magnitude and variation"),
        "Size & fading" to Chapter("Particle size and fades", "Scale, start and end size, aspect and fade"),
        "Perspective" to Chapter("Particle perspective", "Depth, field of view and near-camera fade"),
        "Texture, mirrors & trails" to Chapter("Particle image and trails", "Custom sprite, mirrors and velocity angle"),
        "Source & compositing" to Chapter("Blur source and mask", "Source composition, content blend and mask image"),
        "Blur parameters" to Chapter("Blur settings", "Radius, multiplier, bloom and quality"),
        "Blur glow layers" to Chapter("Blur glow layers", "Independent glow scale and color"),
        "Source & blend" to Chapter("Source and blend", "Target composition and unmodified content"),
        "Channel offsets" to Chapter("RGB split", "Split amount, multiplier and channel displacement"),
        "Channel colors" to Chapter("RGB colors", "Effect tint and the red, green and blue channels"),
        "Motion trail" to Chapter("Motion blur", "Motion source, multiplier, relative motion and exposure"),
        "Source" to Chapter("Target composition", "Select the image to mirror"),
        "Mirror geometry" to Chapter("Mirror mode", "Horizontal, vertical, both and flip"),
        "Tint" to Chapter("Mirror color", "Tint the reflected image"),
    )

    private val preferredOrder = listOf(
        "General & Transform", "Audio reactive",
        "GENERAL & SPECTRUM", "HZ RANGE & FILTERING", "RESPONSE & BEAT ENVELOPE",
        "Source & fitting", "Generated album art", "Image animation", "Mask & chroma key", "Color & opacity", "Blur",
        "Path & geometry", "Primary segment", "Secondary segment", "Colors", "Audio response",
        "Content & typography", "Color & effects", "Emission", "Motion & forces", "Particle side wave", "Size & fading",
        "Perspective", "Texture, mirrors & trails",
        "Source & compositing", "Blur parameters", "Blur glow layers", "Source & blend", "Channel offsets",
        "Channel colors", "Motion trail", "Source", "Mirror geometry", "Tint",
        "Surface Projection / 3D Perspective", "Keyframe animation",
    )

    val imageTextures = listOf(
        "internalres:white", "internalres:black", "internalres:particle_circle_blur4", "internalres:vignette80",
        "internalres:rainbow128", "internalres:particle_blur01_more", "internalres:lens_flare", "internalres:lens_flare_2"
    )
    val maskTextures = listOf(
        "internalres:transparent", "internalres:white", "internalres:black", "internalres:particle_circle_blur4",
        "internalres:particle_blur01", "internalres:particle_blur_inv", "internalres:vignette80"
    )
    val particleTextures = listOf(
        "internalres:particle_blur01", "internalres:particle_circle_blur4", "internalres:particle_circle_w_a_64",
        "internalres:particle_sharp", "internalres:white", "internalres:flare"
    )

    private val textureLabels = mapOf(
        "white" to "White", "black" to "Black", "transparent" to "Transparent", "vignette80" to "Vignette",
        "rainbow128" to "Rainbow", "particle_blur01_more" to "Defocused dot",
        "particle_circle_blur4" to "Soft disc", "particle_blur01" to "Soft dot",
        "particle_blur_inv" to "Inverse soft dot", "particle_sharp" to "Sharp spark",
        "lens_flare" to "Lens flare", "lens_flare_2" to "Star flare", "particle_circle_w_a_64" to "Solid disc", "flare" to "Radial flare"
    )

    fun assetLabel(key: String): String = when {
        key.isBlank() -> "None"
        key.startsWith("composition:") -> "Composition ${key.substringAfter(':')}"
        key.startsWith("internalres:") -> textureLabels[key.substringAfter(':')] ?: key.substringAfter(':')
        else -> "Imported asset"
    }

    fun chapter(title: String): Chapter = map[title]
        ?: Chapter(if (title.any(Char::isLowerCase)) title else title.lowercase().replaceFirstChar(Char::titlecase), "")

    fun priority(title: String): Int = preferredOrder.indexOf(title).takeIf { it >= 0 } ?: Int.MAX_VALUE

    fun matches(title: String, query: String): Boolean {
        val chapter = chapter(title)
        return InspectorSearch.matches(title, query) || InspectorSearch.matches("${chapter.title} ${chapter.summary}", query)
    }
}
