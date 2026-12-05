package com.vexo.studio.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** Presentation-only labels. Full property names remain in help, accessibility and search. */
internal object InspectorLabels {
    private val titles = mapOf(
        "General & Transform" to "Transform",
        "Surface Projection / 3D Perspective" to "3D Surface",
        "Audio reactive" to "Audio Link",
        "Quick layer tools" to "Layer Tools",
        "Layer timing & fades" to "Timing",
        "Keyframe animation" to "Keyframes",
        "Creative spectrum" to "Spectrum FX",
        "Path & geometry" to "Path",
        "Primary segment" to "Bars",
        "Secondary segment" to "Second Bars",
        "Bar fill & stroke" to "Bar Style",
        "Dynamic spectrum" to "Reactivity",
        "Peak marker detail" to "Peak Marks",
        "Wave detail" to "Wave Style",
        "Procedural backgrounds" to "Patterns",
        "Feathered aperture" to "Aperture",
        "Creative gradients" to "Gradients",
        "Creative distortion" to "Distort",
        "Color grading & film" to "Look",
        "Source & fitting" to "Image Fit",
        "Content & typography" to "Text & Font",
        "Particle shapes & rotation" to "Shapes & Spin",
        "Texture, mirrors & trails" to "Texture & Trail",
        "Source & compositing" to "Composite",
        "Blur parameters" to "Blur & Glow",
        "Motion & forces" to "Movement",
        "Size & fading" to "Scale & Fade",
        "GENERAL & SPECTRUM" to "Spectrum",
        "HZ RANGE & FILTERING" to "Hz & Filters",
        "RESPONSE & BEAT ENVELOPE" to "Beat & Peaks"
    )

    private val controls = mapOf(
        "Surface Projection" to "3D Surface", "Precision Placement" to "Pixel Position",
        "POSITION X" to "Pos X", "POSITION Y" to "Pos Y",
        "Glow Audio Binding" to "Glow Audio", "Motion Blur Audio Binding" to "Blur Audio",
        "RGB Split Audio Binding" to "Split Audio", "RGB Multiplier Audio Binding" to "Gain Audio",
        "Green Displacement" to "Green Shift", "Blue Displacement" to "Blue Shift",
        "Trail Persistence" to "Trail Hold", "Manual Zoom Trail" to "Trail Zoom",
        "Particle Animation Mode" to "Animation", "Image Animation Audio Binding" to "Image Audio",
        "Horizontal anchor" to "Align X", "Vertical anchor" to "Align Y",
        "Line / Outline Width" to "Line Width", "Signed PCM Waveform" to "Signed Wave",
        "Smooth Curve Segments" to "Curve Steps", "Reactive Color Mix" to "Color Mix",
        "Peak Hold Markers" to "Peak Marks", "Limit Wave Overshoot" to "Clamp Wave",
        "Preserve Wave Peaks" to "Keep Peaks", "Smooth Wave Joins" to "Smooth Joins",
        "Wave Dash Coverage" to "Dash Fill", "Circular Path Gap" to "Ring Gap",
        "Bar Height Multiplier" to "Height Gain", "Spectrum Sampling" to "Sampling",
        "Bar Count (0 = Provider)" to "Bars (0 = Auto)", "Spectrum Softness" to "Softness",
        "Secondary Segment" to "Second Bars", "Secondary Creative Style" to "Second Style",
        "Segment 2 Fixed Height" to "Fixed Height", "Segment 2 Stroke Width" to "Stroke Width",
        "Segment 2 Stroke Color" to "Stroke Color", "Segment 2 Fill Opacity" to "Fill Opacity",
        "Segment 2 Width Mode" to "Width Mode", "Segment 2 Alternating Direction" to "Alternate",
        "Segment 2 Color From" to "Start Color", "Segment 2 Color To" to "End Color",
        "Segment 2 Width" to "Width", "Segment 2 Height" to "Height", "Segment 2 Mirror" to "Mirror",
        "Inherit Primary Direction" to "Match Main Bars", "Accumulated Delay" to "Total Delay",
        "Aperture Rotation" to "Mask Angle", "Frequency / Sectors" to "Rate / Slices",
        "Effect audio reactivity" to "Audio React", "Source Composition" to "Source Comp",
        "Keep Aspect Ratio" to "Keep Ratio", "Auto Key (image corner)" to "Auto Key",
        "Image Opacity Strength" to "Image Alpha", "Blurred Border (fit mode)" to "Blur Border",
        "Image Blur Radius" to "Blur Radius", "Text Fill Opacity" to "Fill Opacity",
        "Star inner radius" to "Inner Radius", "Spin (degrees/sec)" to "Spin (°/s)",
        "Shape Fill Opacity" to "Fill Opacity", "Shape Gradient Angle" to "Gradient Angle",
        "Border Dash Coverage" to "Dash Fill", "Border Dash Count" to "Dash Count",
        "Border Dash Phase" to "Dash Phase", "Border Dash Speed" to "Dash Speed",
        "Boundary Restitution" to "Bounce", "Lifetime Variation" to "Life Random",
        "Side Wave Frequency" to "Wave Rate", "Side Wave Magnitude" to "Wave Size",
        "Side Wave Frequency Random" to "Rate Random", "Side Wave Magnitude Random" to "Size Random",
        "Vector Relative To Center" to "From Center", "Size Aspect Ratio" to "Size Ratio",
        "Perspective Depth (0 = 2D)" to "Depth (0 = 2D)", "Particle Color Mode" to "Color Mode",
        "Show Unblurred Content" to "Show Original", "Show Unblurred Under" to "Original Below",
        "Mask Original Content" to "Mask Original", "Screen-space Mask" to "Screen Mask",
        "Cross Axis Spread" to "Cross Spread", "Original Content Blend" to "Original Blend",
        "Include Rotation & Zoom" to "Rotate + Zoom", "Exposure Direction" to "Exposure Dir",
        "Motion Effect Blend" to "Motion Blend", "Continuous spectrum mapping" to "Smooth Bands",
        "Spectrum Noise Floor" to "Noise Floor", "Spectrum Compression" to "Band Compress",
        "FFT hop (samples)" to "FFT Hop", "Adaptive Beat Detection" to "Adaptive Beat",
        "Transient Beat Detection" to "Transient Beat", "Onset Threshold Ratio" to "Onset Ratio",
        "Beat Pulse Duration" to "Pulse Length", "Enhanced Frequency Response" to "Enhanced Bands",
        "Band Response Gain" to "Band Gain", "Beat Range Lower" to "Beat Min",
        "Beat Range Higher" to "Beat Max", "Beat Range First" to "First Band",
        "Beat Range Last" to "Last Band", "OUTPUT MULTIPLIER" to "Output Gain",
        "PERSPECTIVE DISTANCE" to "Depth", "Camera Perspective" to "Perspective"
    )

    fun section(title: String): String = titles[title] ?: title
    fun control(label: String): String = controls[label] ?: label
    fun searchAliases(indexed: String): List<String> = controls.mapNotNull { (full, short) ->
        short.takeIf { indexed.contains(full, ignoreCase = true) }
    }
}

internal val LocalCompactInspectorLabels = staticCompositionLocalOf { false }

@Composable
internal fun inspectorControlLabel(label: String): String =
    if (LocalCompactInspectorLabels.current) InspectorLabels.control(label) else label
