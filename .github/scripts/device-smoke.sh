#!/usr/bin/env bash
# The emulator runner executes individual script lines in separate shells.
# Preserve the actual test result while collecting live diagnostics.
set -uo pipefail
# Pre-acknowledge Android's one-time system fullscreen tutorial on this disposable
# emulator so it cannot take input focus from playback and intercept test taps.
adb shell settings put secure immersive_mode_confirmations confirmed || exit 1
adb shell settings get secure immersive_mode_confirmations | tr -d '\r' | grep -qx confirmed || exit 1
# Keep the Pixel 2 logical viewport while lowering pixel fill on software GL.
# On the default 1080p surface slow CI guests skipped hundreds of input/UI frames.
adb shell wm size 720x1280 || exit 1
adb shell wm density 280 || exit 1
adb shell wm size
adb shell wm density
result=0
timeout --kill-after=30s 18m ./gradlew connectedDebugAndroidTest --stacktrace 2>&1 | tee instrumentation-output.txt || result=$?
timeout --kill-after=5s 30s adb logcat -d -t 5000 > emulator-logcat.txt 2>&1 || true
# The test task uninstalls its APKs. Relaunch a fresh debug install for a real preview.
if (( result == 0 )) &&
   timeout 30s adb install -r -g app/build/outputs/apk/debug/app-debug.apk &&
   timeout 20s adb shell am start -W -n com.auralis.app/com.vexo.studio.MainActivity; then
    for attempt in 1 2 3 4; do
        if timeout 12s adb shell uiautomator dump /sdcard/auralis-preview.xml >/dev/null 2>&1 &&
           timeout 8s adb shell cat /sdcard/auralis-preview.xml | grep -F 'content-desc="Add layer"' >/dev/null; then
            timeout 10s adb exec-out screencap -p > auralis-canvas-preview.png || true
            break
        fi
        sleep 1
    done
    if [[ -f auralis-canvas-preview.png ]] &&
       [[ "$(od -An -N8 -tx1 auralis-canvas-preview.png | tr -d ' \n')" != 89504e470d0a1a0a ]]; then
        rm -f auralis-canvas-preview.png
    fi
fi
if (( result == 0 )); then
    timeout 18s adb pull /sdcard/auralis-classic-preview.png auralis-classic-preview.png >/dev/null 2>&1 || true
    if [[ -f auralis-classic-preview.png ]] &&
       [[ "$(od -An -N8 -tx1 auralis-classic-preview.png | tr -d ' \n')" != 89504e470d0a1a0a ]]; then
        rm -f auralis-classic-preview.png
    fi
fi
exit "$result"
