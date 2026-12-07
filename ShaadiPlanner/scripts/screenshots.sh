#!/usr/bin/env bash
# Generates EN/HI store screenshots with fictional demo data into play/screenshots/.
# Runs on the USB-connected phone or an emulator (Android 13+). Uses the separate debug app (.debug) and an
# in-memory database, so the Play-installed app and its data are not touched.
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/env.sh
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter >/dev/null
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 1000 >/dev/null
adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false >/dev/null
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false >/dev/null
adb shell rm -rf /sdcard/shaadiplanner_screens
./gradlew connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.mayank.shaadiplanner.ScreenshotTest \
  -Pandroid.testInstrumentationRunnerArguments.screenshots=true
mkdir -p play/screenshots
adb pull /sdcard/shaadiplanner_screens/. play/screenshots/
adb shell am broadcast -a com.android.systemui.demo -e command exit >/dev/null
