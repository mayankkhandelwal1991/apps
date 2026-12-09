#!/usr/bin/env bash
# Store screenshots from real gameplay into play/screenshots/ (USB phone or emulator). Uses the debug app.
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/env.sh
adb shell input keyevent KEYCODE_WAKEUP; adb shell input keyevent 82
( while true; do adb shell 'input keyevent KEYCODE_WAKEUP; wm dismiss-keyguard' >/dev/null 2>&1; sleep 5; done ) & AWAKE=$!
trap 'kill $AWAKE 2>/dev/null || true' EXIT
adb shell rm -rf /sdcard/solarsystemexplorer_screens
./gradlew connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.mayank.solarsystemexplorer.ScreenshotTest \
  -Pandroid.testInstrumentationRunnerArguments.screenshots=true
rm -rf play/screenshots; mkdir -p play/screenshots
adb pull /sdcard/solarsystemexplorer_screens/. play/screenshots/
python3 ../../tools/clean_statusbar.py play/screenshots/*.png
