#!/usr/bin/env bash
# The emulator runner executes individual script lines in separate shells.
# Preserve the actual test result while collecting live diagnostics.
set -uo pipefail
# Pre-acknowledge Android's one-time system fullscreen tutorial on this disposable
# emulator so it cannot take input focus from playback and intercept test taps.
adb shell settings put secure immersive_mode_confirmations confirmed || exit 1
adb shell settings get secure immersive_mode_confirmations | tr -d '\r' | grep -qx confirmed || exit 1
result=0
timeout --kill-after=30s 18m ./gradlew connectedDebugAndroidTest --stacktrace 2>&1 | tee instrumentation-output.txt || result=$?
timeout --kill-after=5s 30s adb logcat -d -t 5000 > emulator-logcat.txt 2>&1 || true
adb exec-out run-as com.auralis.app cat files/auralis-canvas-preview.png > auralis-canvas-preview.png 2>/dev/null || rm -f auralis-canvas-preview.png
exit "$result"
