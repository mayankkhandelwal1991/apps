#!/usr/bin/env bash
# Generates EN/HI store screenshots with fictional demo data into play/screenshots/.
# Needs the Firebase emulators running and a booted Android emulator.
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/env.sh
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter >/dev/null
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 1030 >/dev/null
adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false >/dev/null
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false >/dev/null
adb shell rm -rf /sdcard/udhaaros_screens
./gradlew connectedDebugAndroidTest -PuseFirebaseEmulator=true \
  -Pandroid.testInstrumentationRunnerArguments.class=com.mayank.udhaaros.ScreenshotTest \
  -Pandroid.testInstrumentationRunnerArguments.screenshots=true
mkdir -p play/screenshots
adb pull /sdcard/udhaaros_screens/. play/screenshots/
adb shell am broadcast -a com.android.systemui.demo -e command exit >/dev/null
