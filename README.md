# Auralis Android

Auralis Studio pairs a Sea Glass interface with a layer-based audio visualizer, presets, projects, and MP4 export. Its original lightweight player is still available from the Studio menu.

- [Control coverage and source provenance](STUDIO_PORT.md)
- Build debug: `./gradlew :app:assembleDebug` (JDK 21 for these Gradle tasks; Android SDK 36).
- Supported OS baseline: Android 8.0+ (API 26). Device codec and effects support varies.

## Classic Auralis player

An open-source Android music player with real-time audio visualizers and
designer-friendly JSON templates.

## Features (v0.1)

- Plays music from your device (Media3 / ExoPlayer, background playback, media notification)
- Live visualizers: bars, waveform and radial ring, driven by the player's audio session
- Templates are plain JSON in `app/src/main/assets/templates/`, so you can add looks without code
- Sea Glass dark theme with compact preset previews, a separate searchable Music tab, portrait and split landscape layouts

## Build

1. Open the project in Android Studio (Koala or newer, JDK 17).
2. Let it sync (it creates the Gradle wrapper for you).
3. Run on a device or emulator with Android 8.0+ (API 26).

In **Music**, allow access to scan local songs. In **Looks**, allow sound-reactive
visuals when you want the canvas to respond to playback. Android’s `Visualizer`
API requires microphone permission even though Auralis does not record audio.

## Make your own template

Add a file to `app/src/main/assets/templates/`:

```json
{
  "name": "My Look",
  "type": "bars",
  "background": "#0B0B14",
  "colors": ["#7C5CFF", "#38E1FF"],
  "barCount": 48,
  "smoothing": 0.6
}
```

`type` is one of `bars`, `wave`, `circle`. `colors` is a gradient, 1 or more hex values.

## Structure

```
app/src/main/java/com/auralis/app/
  MainActivity.kt        UI
  player/                PlaybackService (Media3)
  data/                  MediaStore music library
  visualizer/            capture engine, renderers, template loader
```

## Roadmap

- Video export of the visualizer
- Layers, images and text in templates
- Playlists, queue and search
- Template import/share

## License

MIT. Auralis is an independent project and is not affiliated with any other music player app.
