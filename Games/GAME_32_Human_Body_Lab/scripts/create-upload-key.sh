#!/usr/bin/env bash
# Creates the HumanBodyLab Play *upload* key outside the repository with random passwords.
# Never prints the passwords. Back up the whole ~/keystores/humanbodylab directory securely.
set -euo pipefail
. "$(dirname "$0")/env.sh"
DIR="$HOME/keystores/humanbodylab"
KS="$DIR/humanbodylab-upload.jks"
PROPS="$DIR/keystore.properties"
[ -e "$KS" ] && { echo "Refusing to overwrite existing $KS"; exit 1; }
umask 077; mkdir -p "$DIR"; chmod 700 "$DIR"
PASS=$(python3 -c 'import secrets; print(secrets.token_urlsafe(24))')
keytool -genkeypair -keystore "$KS" -storetype PKCS12 -alias humanbodylab-upload \
  -keyalg RSA -keysize 4096 -validity 10000 -storepass "$PASS" -keypass "$PASS" \
  -dname "CN=HumanBodyLab Upload, O=HumanBodyLab, C=IN" >/dev/null 2>&1
cat > "$PROPS" <<P
storeFile=$KS
storePassword=$PASS
keyAlias=humanbodylab-upload
keyPassword=$PASS
P
chmod 600 "$KS" "$PROPS"
echo "Upload key created: $KS"
keytool -list -v -keystore "$KS" -storepass "$PASS" 2>/dev/null | grep -E "SHA1:|SHA256:"
