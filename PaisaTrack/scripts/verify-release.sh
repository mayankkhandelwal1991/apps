#!/usr/bin/env bash
# Checks a release bundle before it is uploaded to Google Play.
#   scripts/verify-release.sh app/build/outputs/bundle/release/app-release.aab
# Fails unless: the bundle is signed with OUR upload key, it is not debuggable, it is the release
# package, it has INTERNET only for AppKit ads and no AD_ID permission.
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/env.sh
AAB="${1:?usage: $0 <app-release.aab>}"
PROPS="${PAISATRACK_SIGNING_PROPS:-$HOME/keystores/paisatrack/keystore.properties}"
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
ok "signed with the PaisaTrack upload key"

TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
unzip -q "$AAB" -d "$TMP"
MAN="$TMP/base/manifest/AndroidManifest.xml"
[ -f "$MAN" ] || fail "base manifest missing"
grep -aq "com.mayank.paisatrack" "$MAN" || fail "applicationId com.mayank.paisatrack not found"
grep -aq "com.mayank.paisatrack.debug" "$MAN" && fail "debug applicationId in release bundle"
grep -aq "debuggable" "$MAN" && fail "manifest declares debuggable"
ok "manifest: release package, not debuggable"
grep -aq "android.permission.INTERNET" "$MAN" || fail "INTERNET permission missing (AppKit ads need it)"
grep -aq "com.google.android.gms.ads.APPLICATION_ID" "$MAN" || fail "AdMob APPLICATION_ID meta-data missing"
grep -aq "permission.AD_ID" "$MAN" && fail "AD_ID permission present"
ok "ads: INTERNET + AdMob app id, no advertising-ID permission"

echo "RELEASE BUNDLE OK: $AAB ($(du -h "$AAB" | cut -f1))"
