# Auralis Signal Room

Auralis has one Studio launcher. The Canvas stays visible while the bottom dock
switches between **Layers**, **Controls**, **Presets** and **Audio**. On wider
landscape screens the canvas and tools sit side by side. The Mist and Night
themes use bundled Poppins fonts, with no font download at runtime.

## Control reference

The reference describes nine groups of Avee Windows scene parameters, not an
Android screen layout. This editor uses Auralis layouts and implementations.
The Windows example values are available as a separate **Presets → Reference →
Signal Room Reference** scene, rather than silently changing defaults in
existing projects. Applying a preset preserves the current audio and canvas
aspect ratio. Layer and provider semantics are adapted to the shared Auralis
preview/export renderer; this is not a claim of identical pixels or DSP output.

| Reference group | Where to edit |
| --- | --- |
| Audio Provider | Audio → Audio routing → sampling, frequencies and beat |
| Image | Layers → Image → source, fitting, generated art, colors, mask/key and blur |
| Bars/Segments | Layers → Bars / Spectrum → path, Segment 1, Segment 2, colors and response |
| Text | Layers → Text → content, typeface, size, color and transforms |
| Particles | Layers → Particles → emission, forces, side wave, size, perspective, image and trails |
| Blur | Layers → Blur Effect → actual source composition, mask, radius, multiplier and three glow layers |
| RGB Split | Layers → RGB Split → source, splits, channel colors and compositing |
| Motion Blur | Layers → Motion Blur → source, amount, motion, tint and compositing |
| Mirror | Layers → Mirror Effect → composition, mirror geometry, flip and tint |

On a single composition, adding a post-effect can isolate the source layer in a
named, independently editable composition. If the project already has a valid
source composition, the effect can reference it directly. Existing `.vexo` projects
and `.vex` presets retain their native formats.

Sample provider settings remain subject to engine/device guardrails, including
positive output sizes, finite numeric values, supported GPU limits and available
encoding capabilities. Source artwork and media assets are not copied from the
Windows reference.

The provider's lower frequency begins at 10 Hz (the DC bin is removed), and
output count begins at one bar. The Letter path and generated cover art are
original Auralis implementations of those options.
