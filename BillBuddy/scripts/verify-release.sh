#!/usr/bin/env bash
# Checks a release bundle before it is uploaded to Google Play.
#   scripts/verify-release.sh app/build/outputs/bundle/release/app-release.aab
# Fails unless: the bundle is signed with OUR upload key, it is not debuggable, it is the release
# package, it has no AD_ID permission, it carries the real AdMob IDs and it asks for
# POST_NOTIFICATIONS for reminders.
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/env.sh
AAB="${1:?usage: $0 <app-release.aab>}"
PROPS="${BILLBUDDY_SIGNING_PROPS:-$HOME/keystores/billbuddy/keystore.properties}"
fail() { echo "FAIL: $*" >&2; exit 1; }
ok()   { echo "ok:   $*"; }

[ -f "$AAB" ] || fail "$AAB not found"
[ -f "$PROPS" ] || fail "signing properties not found: $PROPS"
prop() { grep -E "^$1=" "$PROPS" | head -1 | cut -d= -f2-; }

jarsigner -verify "$AAB" 2>&1 | grep -q "^jar verified" || fail "jarsigner verification failed (unsigned or tampered bundle)"
ok "signature verifies"
want=$(keytool -list -v -keystore "$(prop storeFile)" -alias "$(prop keyAlias)" \
         -storepass:file <(prop storePassword) 2>/dev/null | awk '/SHA256:/{print $2; exit}')
got=$(keytool -printcert -jarfile "$AAB" 2>/dev/null | awk '/SHA256:/{print $2; exit}')
[ -n "$want" ] || fail "could not read the upload key certificate"
[ "$want" = "$got" ] || fail "bundle is signed with $got, expected upload key $want"
ok "signed with the BillBuddy upload key"

TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
unzip -q "$AAB" -d "$TMP"
MAN="$TMP/base/manifest/AndroidManifest.xml"
[ -f "$MAN" ] || fail "base manifest missing"
grep -aq "com.mayank.billbuddy" "$MAN" || fail "applicationId com.mayank.billbuddy not found"
grep -aq "com.mayank.billbuddy.debug" "$MAN" && fail "debug applicationId in release bundle"
grep -aq "debuggable" "$MAN" && fail "manifest declares debuggable"
ok "manifest: release package, not debuggable"
grep -aq "permission.AD_ID" "$MAN" && fail "AD_ID permission present"
ok "no advertising-ID permission"
grep -aq "ca-app-pub-6850862418034067~7540103618" "$MAN" || fail "AdMob app ID missing"
grep -aqE "ca-app-pub-3940256099942544[~/]" "$MAN" && fail "test AdMob app ID in release bundle"
grep -aqF "ca-app-pub-6850862418034067/7279928365" "$TMP"/base/dex/*.dex || fail "banner ad unit missing"
ok "real AdMob IDs"
grep -aq "android.permission.POST_NOTIFICATIONS" "$MAN" || fail "POST_NOTIFICATIONS missing (reminders need it on Android 13+)"
grep -aq "androidx.work.impl.background.systemjob.SystemJobService" "$MAN" || fail "WorkManager service missing"
grep -aq "android.permission.RECEIVE_BOOT_COMPLETED" "$MAN" || fail "RECEIVE_BOOT_COMPLETED missing (reminders would stop after a restart)"
ok "reminders: notification permission + WorkManager present"
grep -aq "बिल जोड़ें" "$TMP/base/resources.pb" || fail "Hindi strings missing from the base module"
ok "Hindi resources in base (language split disabled)"

echo "RELEASE BUNDLE OK: $AAB ($(du -h "$AAB" | cut -f1))"
