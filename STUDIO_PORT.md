# Auralis Studio integration

The editor uses working controls and the render/playback/export engines from the verified [Vexo Android 3.0.0 source](https://github.com/jhaa2k/Vexo-Audio-Visualization/commit/b1b1c6ae89352ef840db848f0dbd854374dc1d38). Application ID remains `com.auralis.app`. This branch does not publish an APK to Releases.

| Workspace | Included |
| --- | --- |
| Layers & compositions | Original stack tools, blend/mask controls, batch edit, 3D perspective, keyframes and creative FX |
| Properties & assets | Searchable grid, exact numeric steps and entry, transforms, spectrum/wave settings, images, media, text, particles, and effects |
| Audio/FX | Queue and transport, routing, audio providers, analysis, reverb and device-dependent EQ |
| Presets & Projects | Defaults, Legacy, separate My Presets; compatible .vex and .vexo import/export |
| Preview & export | Landscape auto-hide, fit/rotation, preview controls, and supported MP4 encoder options |

The Sea Glass identity uses deep teal, mint, and coral. The original Auralis player, library, templates, and remembered photo remain available in **Studio menu → Classic Auralis player**. The two modes have separate queues; the studio pauses before opening Classic, and Classic pauses when using Back to return. Classic JSON settings are not converted into layer projects.

The existing MIT notice applies to the original Auralis player source. This integration does not declare a new license over Vexo's source, fonts, or third-party dependencies.

## Canvas Desk

Auralis uses its own canvas-first screen. The stage and transport stay visible while the lower dock switches between Layers, Adjust, Looks, and Sound. Landscape uses a separate side-by-side layout. Adjust shows the selected layer’s controls, not one general property wall. All controls opens a separate advanced sheet for the remaining options. Projects, audio processing, and output have dedicated sheets or panels rather than occupying the primary dock.
