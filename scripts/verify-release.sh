#!/usr/bin/env bash
# Checks a release bundle before it is uploaded to Google Play.
#   scripts/verify-release.sh app/build/outputs/bundle/release/app-release.aab
# Fails unless: the bundle is signed with OUR upload key, it is not debuggable,
# it carries the real Firebase config and it contains no emulator wiring.
set -euo pipefail
cd "$(dirname "$0")/.."
. scripts/env.sh
AAB="${1:?usage: $0 <app-release.aab>}"
PROPS="${UDHAAROS_SIGNING_PROPS:-$HOME/keystores/udhaaros/keystore.properties}"
fail() { echo "FAIL: $*" >&2; exit 1; }
ok()   { echo "ok:   $*"; }

[ -f "$AAB" ] || fail "$AAB not found"
[ -f "$PROPS" ] || fail "signing properties not found: $PROPS"
prop() { grep -E "^$1=" "$PROPS" | head -1 | cut -d= -f2-; }

# 1. Signature is valid and made by the upload key (compare SHA-256 of the certificate).
# (not -strict: that rejects every self-signed upload certificate)
jarsigner -verify "$AAB" 2>&1 | grep -q "^jar verified" || fail "jarsigner verification failed (unsigned or tampered bundle)"
ok "signature verifies"
want=$(keytool -list -v -keystore "$(prop storeFile)" -alias "$(prop keyAlias)" \
         -storepass:file <(prop storePassword) 2>/dev/null | awk '/SHA256:/{print $2; exit}')
got=$(keytool -printcert -jarfile "$AAB" 2>/dev/null | awk '/SHA256:/{print $2; exit}')
[ -n "$want" ] || fail "could not read the upload key certificate"
[ "$want" = "$got" ] || fail "bundle is signed with $got, expected upload key $want"
ok "signed with the UdhaarOS upload key"

TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
unzip -q "$AAB" -d "$TMP"

# 2. Manifest (protobuf in a bundle): no debuggable flag, right package.
MAN="$TMP/base/manifest/AndroidManifest.xml"
[ -f "$MAN" ] || fail "base manifest missing"
grep -aq "com.mayank.udhaaros" "$MAN" || fail "applicationId com.mayank.udhaaros not found"
grep -aq "com.mayank.udhaaros.debug" "$MAN" && fail "debug applicationId in release bundle"
grep -aq "debuggable" "$MAN" && fail "manifest declares debuggable"
ok "manifest: release package, not debuggable"

# 3. Real Firebase project, never the emulator demo project.
grep -rqa "demo-udhaaros" "$TMP/base/dex" && fail "dex references the emulator demo project"
grep -rqa "google_app_id" "$TMP/base/resources.pb" || fail "google-services resources missing (no google_app_id)"
ok "real Firebase config, no emulator project"

# 4. No advertising-ID permission slipped back in.
grep -aq "permission.AD_ID" "$MAN" && fail "AD_ID permission present"
ok "no advertising ID permission"

echo "RELEASE BUNDLE OK: $AAB ($(du -h "$AAB" | cut -f1))"
