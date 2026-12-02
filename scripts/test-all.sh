#!/usr/bin/env bash
# Runs every automated check. Needs a booted Android emulator or device (adb).
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/env.sh
./gradlew testDebugUnitTest lintDebug
LOG=$(mktemp)
firebase emulators:start --only firestore,auth --project demo-udhaaros >"$LOG" 2>&1 &
EMU=$!
trap 'kill $EMU 2>/dev/null || true' EXIT
for _ in $(seq 1 60); do grep -q "All emulators ready" "$LOG" && break; sleep 2; done
python3 firebase/tests/test_rules.py
./gradlew connectedDebugAndroidTest -PuseFirebaseEmulator=true
echo "ALL CHECKS PASSED"
