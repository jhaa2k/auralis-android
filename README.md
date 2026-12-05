# Auralis Android

Auralis has two Android workspaces. **Studio** is an editorial, canvas-first visualizer with a paper/ink interface, original Lookbook editions, precision layer controls, project archives, and on-device MP4 export. **Classic** is a separate local listening room with large album artwork, a queue, music library search, and fullscreen audio visuals.

- Open Classic from **Studio menu → Classic Auralis player**. The back button returns to the existing Studio session.
- Use **Adjust → All controls** for advanced layer and composition properties, and **Sound → Audio routing** for FFT and audio-provider settings.
- Studio's **Looks → Archive** retains compatibility presets. Existing project and preset files still import in their established formats.
- Classic's visual direction takes inspiration from the [PrismPlayer screenshots](https://github.com/NauvalAssidq/PrismPlayer#screenshot-preview); no Prism code or artwork is used.
- [Rendering/control provenance](STUDIO_PORT.md)

## Build

Use JDK 21, Android SDK 36 and the included wrapper:

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

Minimum OS is Android 8.0 (API 26). Codec, EQ and visualization support vary by device. In Classic **Library**, allow media access to scan local songs. Classic **Visuals** can request microphone permission to read visualizer data from the player's audio session; it does not record audio.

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
