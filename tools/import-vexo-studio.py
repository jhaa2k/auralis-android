#!/usr/bin/env python3
"""Import the exact tested Studio engine into the Auralis Android app."""
from pathlib import Path
from shutil import copy2, copytree
import sys

root, source = map(lambda p: Path(p).resolve(), sys.argv[1:3])
kiss = "b1b1c6ae89352ef840db848f0dbd854374dc1d38"

def patch(path, substitutions, check=True):
    p = root / path
    value = p.read_text()
    for old, new in substitutions:
        if check and old not in value:
            raise RuntimeError(f"Port baseline changed: {path}: {old!r}")
        value = value.replace(old, new)
    p.write_text(value)

for file in ("build.gradle.kts", "settings.gradle.kts", "gradle.properties", "gradlew", "gradlew.bat"):
    copy2(source / file, root / file)
classic_assets = root / "app/src/main/assets"
(classic_assets / "templates").rename(classic_assets / "classic-templates")
for folder in ("gradle", "app"):
    copytree(source / folder, root / folder, dirs_exist_ok=True, ignore=lambda d, ns: {"build", ".gradle", ".cxx"} & set(ns))
for name in ("studio-fonts.txt",):
    (root / "tools").mkdir(exist_ok=True)
    copy2(source / "tools" / name, root / "tools" / name)
(root / ".github/scripts").mkdir(exist_ok=True)
for name in ("device-smoke.sh", "gradle-ci.sh"):
    copy2(source / ".github/scripts" / name, root / ".github/scripts" / name)

patch("settings.gradle.kts", [('rootProject.name = "Vexo"', 'rootProject.name = "Auralis"')])
patch("app/build.gradle.kts", [
    ('applicationId = "com.vexo.studio"', 'applicationId = "com.auralis.app"'),
    ("minSdk = 24", "minSdk = 26"), ("versionCode = 3", "versionCode = 2"),
    ('versionName = "3.0.0"', 'versionName = "0.2.0"'),
    ("VEXO_RELEASE_", "AURALIS_RELEASE_"),
])
patch("app/src/main/AndroidManifest.xml", [
    ('android:name=".MainActivity"', 'android:name="com.vexo.studio.MainActivity"'),
    ('android:name=".VexoApplication"', 'android:name="com.vexo.studio.VexoApplication"'),
    ('android:name=".playback.VexoPlaybackService"', 'android:name="com.vexo.studio.playback.VexoPlaybackService"'),
    ('android:name=".export.ExportService"', 'android:name="com.vexo.studio.export.ExportService"'),
    ('        <service', '''        <activity
            android:name="com.auralis.app.MainActivity"
            android:label="Auralis Player"
            android:exported="false"
            android:theme="@style/Theme.Auralis" />

        <service
            android:name="com.auralis.app.player.PlaybackService"
            android:exported="false"
            android:foregroundServiceType="mediaPlayback" />

        <service''',),
])
# The copied service declarations each begin with <service. Deduplicate the inserted classic pair.
manifest = root / "app/src/main/AndroidManifest.xml"
s = manifest.read_text()
first = s.index('        <activity\n            android:name="com.auralis.app.MainActivity"')
second = s.index('        <activity\n            android:name="com.auralis.app.MainActivity"', first + 1)
end = s.index('        <service\n            android:name="com.vexo.studio.export.ExportService"', second)
manifest.write_text(s[:second]+s[end:])
patch("app/src/main/res/values/strings.xml", [('>Vexo<', '>Auralis<')])
patch("app/src/main/res/values/colors.xml", [("#0B0F11", "#0B1519")])
patch("app/src/main/res/drawable/ic_vexo_icon_bed.xml", [("#263329", "#24483F")])
res = root / "app/src/main/res"
def mark(wave, bead):
    return f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <group android:name="signal" android:pivotX="54" android:pivotY="54">
        <path android:strokeColor="{wave}" android:strokeWidth="5"
            android:strokeLineCap="round" android:strokeLineJoin="round"
            android:pathData="M30,57L42,57L50,42L60,67L68,54L78,54" />
        <path android:name="lift" android:fillColor="{bead}"
            android:pathData="M65,31A3,3 0,1 1,65 37A3,3 0,1 1,65 31Z" />
    </group>
</vector>
"""
(res / "drawable/ic_vexo_launcher.xml").write_text(mark("#A1E9D5", "#FFB398"))
(res / "drawable/ic_vexo_monochrome.xml").write_text(mark("#FFFFFFFF", "#FFFFFFFF"))
copy2(res / "drawable/ic_launcher.xml", res / "mipmap-anydpi/ic_launcher.xml")
src = "app/src/main/java/com/vexo/studio/"
glass = [("0xFFC5F84A", "0xFFA1E9D5")]
for name in ("data/SettingsRepository.kt", "model/VexoModels.kt", "ui/components/StudioControls.kt", "ui/screens/StudioPages.kt", "ui/screens/VexoStartupBrand.kt"):
    patch(src + name, glass)
patch(src + "model/VexoModels.kt", [('LIME_STUDIO("Signal Lime")', 'LIME_STUDIO("Sea Glass")')])
patch(src + "ui/theme/VexoTheme.kt", [
    ("0xFF0D0E10", "0xFF0B1519"), ("0xFF17191D", "0xFF14242A"), ("0xFF22252A", "0xFF1B3037"),
    ("0xFF33363B", "0xFF344D51"), ("0xFFF4F5F7", "0xFFF3F7F0"), ("0xFFADB0B7", "0xFFB2C7C7"),
])
patch(src + "ui/screens/VexoStartupBrand.kt", [('"VEXO"', '"AURALIS"'), ("0xFF223121", "0xFF224B42")])
patch(src + "ui/screens/StudioPages.kt", [
    ("VEXO AUDIO VISUALIZATION", "AURALIS STUDIO"), ("About Vexo", "About Auralis"),
    ("VEXO crash report", "Auralis crash report"), ("Movies/Vexo", "Movies/Auralis"),
    ("MOVIES/VEXO", "MOVIES/AURALIS"), ("https://github.com/jhaa2k/Vexo-Audio-Visualization", "https://github.com/jhaa2k/auralis-android"),
])
patch(src + "ui/screens/CreativePresetBrowser.kt", [('"VEXO STUDIO"', '"AURALIS STUDIO"')])
patch(src + "engine/gl/VexoGlRenderer.kt", [('"Vexo Studio"', '"Auralis Studio"')])
patch(src + "export/ExportService.kt", [('"Vexo Video Export"', '"Auralis Video Export"')])
patch(src + "export/ExportFileName.kt", [('"VEXO_"+', '"AURALIS_"+')])
patch(src + "export/VexoVideoExporter.kt", [('/Vexo")', '/Auralis")')])
patch(src + "MainActivity.kt", [
    ('TaskDescription("Vexo"', 'TaskDescription("Auralis"'),
    ('                            NavDestination.entries.filter', '''                            DropdownMenuItem(text = { Text("Classic Auralis player") }, onClick = {
                                showAppMenu = false
                                vm.playbackController.player.pause()
                                context.startActivity(android.content.Intent(context, com.auralis.app.MainActivity::class.java))
                            })
                            NavDestination.entries.filter'''),
])
patch("app/src/main/java/com/auralis/app/visualizer/Template.kt", [('val dir = "templates"', 'val dir = "classic-templates"')])
legacy = "app/src/main/java/com/auralis/app/MainActivity.kt"
patch(legacy, [
    ("    BackHandler(enabled = fullscreen) { fullscreen = false }", """    BackHandler(enabled = !fullscreen && !showQueue) {
        controller?.pause()
        (context as? ComponentActivity)?.finish()
    }
    BackHandler(enabled = fullscreen) { fullscreen = false }"""),
])
# Project and preset wire formats, relative IDs and serialized enums remain unchanged.
patch(src+"model/ModernDefaultPresets.kt", [
    ('            design("zero-line"', '''            design("auralis-sea-glass", "Sea Glass", 0xFF0B1519, 0xFF1C343D,
                signal("Sea glass orbit", Path.CIRCLE, Style.CAPSULE, 0xFF50ADAE, 0xFFA1E9D5,
                    y = .47f, radius = .29f, gain = .66f, count = 72),
                signal("Warm inner echo", Path.ARC, Style.TICKS, 0xFFBC735F, 0xFFFFB398,
                    y = .47f, radius = .20f, gain = .41f, count = 48, provider = 2, gap = .30f),
                caption(.80f, 0xFFF3F7F0)),
            design("zero-line"'''),
])
# The featured preset changed; keep the original navigation and codec regression coverage.
for f in (
    "app/src/androidTest/java/com/vexo/studio/StudioNavigationDeviceTest.kt",
    "app/src/test/java/com/vexo/studio/ModernDefaultPresetsTest.kt",
):
    patch(f, [('caption("Zero Line")','caption("Sea Glass")'), ('assertEquals(10,', 'assertEquals(11,')], check=False)
    patch(f, [('VEXO_', 'AURALIS_'),
        ('all[0], "ivory bass"', 'all.single { it.name == "Zero Line" }, "ivory bass"'),
        ('all[1], "orbit"', 'all.single { it.name == "Quiet Orbit" }, "orbit"')], check=False)
patch("app/src/test/java/com/vexo/studio/ExportFileNameTest.kt", [("VEXO_", "AURALIS_")], check=False)
license_path = root / "LICENSE"
license_path.write_text("Scope: this MIT grant records the license of the original Auralis player in commit a1d017e. It does not grant new licensing rights over the imported Vexo Studio baseline. See STUDIO_PORT.md.\n\n" + license_path.read_text())
(root / "STUDIO_PORT.md").write_text(f"""# Auralis Studio integration

The editor uses working controls and the render/playback/export engines from the verified [Vexo Android 3.0.0 source](https://github.com/jhaa2k/Vexo-Audio-Visualization/commit/{kiss}). Application ID remains `com.auralis.app`. This branch does not publish an APK to Releases.

| Workspace | Included |
| --- | --- |
| Layers & compositions | Original stack tools, blend/mask controls, batch edit, 3D perspective, keyframes and creative FX |
| Properties & assets | Searchable grid, exact numeric steps and entry, transforms, spectrum/wave settings, images, media, text, particles, and effects |
| Audio/FX | Queue and transport, routing, audio providers, analysis, reverb and device-dependent EQ |
| Presets & Projects | Defaults, Legacy, separate My Presets; compatible .vex and .vexo import/export |
| Preview & export | Landscape auto-hide, fit/rotation, preview controls, and supported MP4 encoder options |

The Sea Glass identity uses deep teal, mint, and coral. The original Auralis player, library, templates, and remembered photo remain available in **Studio menu → Classic Auralis player**. The two modes have separate queues; the studio pauses before opening Classic, and Classic pauses when using Back to return. Classic JSON settings are not converted into layer projects.

The existing MIT notice applies to the original Auralis player source. This integration does not declare a new license over Vexo's source, fonts, or third-party dependencies.
""")
readme = root / "README.md"
readme.write_text("""# Auralis Android

Auralis Studio pairs a Sea Glass interface with a layer-based audio visualizer, presets, projects, and MP4 export. Its original lightweight player is still available from the Studio menu.

- [Control coverage and source provenance](STUDIO_PORT.md)
- Build debug: `./gradlew :app:assembleDebug` (JDK 21 for these Gradle tasks; Android SDK 36).
- Supported OS baseline: Android 8.0+ (API 26). Device codec and effects support varies.

""" + readme.read_text().replace("# Auralis", "## Classic Auralis player", 1))
