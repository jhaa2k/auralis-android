# Auralis Android

Auralis is a canvas-first Android visualizer with editable layers, device audio, original Lookbook editions, local project archives, and on-device MP4 export.

- Use **Controls → All controls** for advanced layer and composition properties, and **Audio → Audio routing** for FFT and audio-provider settings.
- Use **Audio** to import local audio and manage playback. Device Library access is optional.
- **Presets → Archive** retains compatibility presets. Existing Studio projects and presets still import in their established formats.
- [Signal Room layout and nine control groups](docs/signal-room.md)
- [Rendering and control provenance](STUDIO_PORT.md)

## Build

Use JDK 21, Android SDK 36 and the included wrapper:

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

Minimum OS is Android 8.0 (API 26). Encoder and audio-effects support varies by device.

## Customize and share

Start with an edition from **Presets**, or add layers to a new project. Back up the whole project from **Studio menu → Project library**, or save and share a reusable look separately from **Presets**.

## Source structure

```text
app/src/main/java/com/vexo/studio/
  MainActivity.kt        Auralis Studio launcher
  ui/                    editor and controls
  engine/                rendering and audio analysis
  playback/              local audio and media session
  export/                MP4 video export
```

The installed application ID is `com.auralis.app`. See [provenance](STUDIO_PORT.md) for the inherited engine and original Auralis license notice.
