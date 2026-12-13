#!/usr/bin/env bash
# Build with an owner-controlled signing key. Never uploads an APK or a key.
set -euo pipefail
umask 077
cd "$(dirname -- "${BASH_SOURCE[0]}")/../.."
for name in CALEPIN_KEYSTORE CALEPIN_STORE_PASSWORD CALEPIN_KEY_ALIAS CALEPIN_KEY_PASSWORD CALEPIN_CERT_SHA256 ANDROID_HOME; do
    if [[ -z "${!name:-}" ]]; then
        printf 'Configuration manquante : %s\n' "$name" >&2
        exit 2
    fi
done
[[ "$CALEPIN_KEYSTORE" = /* && -r "$CALEPIN_KEYSTORE" ]] || { echo 'Keystore : chemin absolu lisible requis.' >&2; exit 2; }
expected=$(printf '%s' "$CALEPIN_CERT_SHA256" | tr -d ':' | tr '[:upper:]' '[:lower:]')
[[ "$expected" =~ ^[a-f0-9]{64}$ ]] || { echo 'Empreinte SHA-256 attendue invalide.' >&2; exit 2; }
signer="$ANDROID_HOME/build-tools/35.0.0/apksigner"
test -x "$signer"
# Gradle may run in a subprocess; never pass secrets as command-line arguments.
gradle -p android --no-daemon :app:assembleRelease
apk=android/app/build/outputs/apk/release/app-release.apk
report=$(LC_ALL=C "$signer" verify --verbose --print-certs "$apk")
actual=$(awk '/^Signer #1 certificate SHA-256 digest: / { print tolower($NF) }' <<< "$report")
count=$(grep -c '^Signer #[0-9][0-9]* certificate SHA-256 digest: ' <<< "$report")
if [[ "$count" != 1 || "$actual" != "$expected" ]]; then
    echo 'Empreinte du certificat inattendue : APK à ne pas distribuer.' >&2
    exit 3
fi
printf 'Signature confirmée : %s\nAPK : %s\n' "$actual" "$apk"
