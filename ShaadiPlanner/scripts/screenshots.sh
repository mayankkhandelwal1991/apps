#!/usr/bin/env bash
# Generates EN/HI store screenshots with fictional demo data into play/screenshots/.
# Runs on the USB-connected phone or an emulator (Android 13+). Uses the separate debug app (.debug) and an
# in-memory database, so the Play-installed app and its data are not touched.
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/env.sh
adb shell input keyevent KEYCODE_WAKEUP; adb shell input keyevent 82; adb shell svc power stayon usb 2>/dev/null || true  # screen on, unlocked (no PIN)
adb shell settings put global sysui_demo_allowed 1 2>/dev/null || true
adb shell am broadcast -a com.android.systemui.demo -e command enter >/dev/null 2>/dev/null || true
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 1000 >/dev/null 2>/dev/null || true
adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false >/dev/null 2>/dev/null || true
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false >/dev/null 2>/dev/null || true
adb shell rm -rf /sdcard/shaadiplanner_screens
# Keep the phone awake and unlocked during build + test (its own settings cannot be changed over adb).
( while true; do adb shell 'input keyevent KEYCODE_WAKEUP; wm dismiss-keyguard' >/dev/null 2>&1; sleep 5; done ) & AWAKE=$!
trap 'kill $AWAKE 2>/dev/null || true' EXIT
./gradlew connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.mayank.shaadiplanner.ScreenshotTest \
  -Pandroid.testInstrumentationRunnerArguments.screenshots=true
mkdir -p play/screenshots
adb pull /sdcard/shaadiplanner_screens/. play/screenshots/
python3 ../tools/clean_statusbar.py play/screenshots/*.png
adb shell am broadcast -a com.android.systemui.demo -e command exit >/dev/null 2>/dev/null || true
