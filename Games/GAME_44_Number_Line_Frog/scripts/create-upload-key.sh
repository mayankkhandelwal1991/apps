#!/usr/bin/env bash
# Creates the NumberLineFrog Play *upload* key outside the repository with random passwords.
# Never prints the passwords. Back up the whole ~/keystores/numberfrog directory securely.
set -euo pipefail
. "$(dirname "$0")/env.sh"
DIR="$HOME/keystores/numberfrog"
KS="$DIR/numberfrog-upload.jks"
PROPS="$DIR/keystore.properties"
[ -e "$KS" ] && { echo "Refusing to overwrite existing $KS"; exit 1; }
umask 077; mkdir -p "$DIR"; chmod 700 "$DIR"
PASS=$(python3 -c 'import secrets; print(secrets.token_urlsafe(24))')
keytool -genkeypair -keystore "$KS" -storetype PKCS12 -alias numberfrog-upload \
  -keyalg RSA -keysize 4096 -validity 10000 -storepass "$PASS" -keypass "$PASS" \
  -dname "CN=NumberLineFrog Upload, O=NumberLineFrog, C=IN" >/dev/null 2>&1
cat > "$PROPS" <<P
storeFile=$KS
storePassword=$PASS
keyAlias=numberfrog-upload
keyPassword=$PASS
P
chmod 600 "$KS" "$PROPS"
echo "Upload key created: $KS"
keytool -list -v -keystore "$KS" -storepass "$PASS" 2>/dev/null | grep -E "SHA1:|SHA256:"
