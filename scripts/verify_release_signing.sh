#!/usr/bin/env bash
set -euo pipefail

EXPECTED_CERT_SHA256="a68f1e9db827fe48c0699f3ff7c88b29c2219174b5da8b8b8bb1f5590b213584"
APK_PATH="${1:-app/build/outputs/apk/release/app-release.apk}"

if [[ ! -f "$APK_PATH" ]]; then
  printf 'Release APK not found: %s\n' "$APK_PATH" >&2
  exit 1
fi

ANDROID_SDK_ROOT_VALUE="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -z "$ANDROID_SDK_ROOT_VALUE" ]] && [[ -f "local.properties" ]]; then
  ANDROID_SDK_ROOT_VALUE="$(sed -n 's/^sdk\.dir=//p' local.properties | head -n 1)"
fi

if [[ -z "$ANDROID_SDK_ROOT_VALUE" ]]; then
  printf 'ANDROID_SDK_ROOT/ANDROID_HOME is not set and local.properties has no sdk.dir.\n' >&2
  exit 1
fi

APKSIGNER_PATH="$(find "$ANDROID_SDK_ROOT_VALUE/build-tools" -type f -name apksigner -perm -111 2>/dev/null | sort -V | tail -n 1)"
if [[ -z "$APKSIGNER_PATH" ]]; then
  printf 'apksigner was not found under %s/build-tools.\n' "$ANDROID_SDK_ROOT_VALUE" >&2
  exit 1
fi

VERIFY_OUTPUT="$("$APKSIGNER_PATH" verify --verbose --print-certs "$APK_PATH")"
ACTUAL_CERT_SHA256="$(
  printf '%s\n' "$VERIFY_OUTPUT" |
    sed -n 's/^.*Signer.*certificate SHA-256 digest: //p' |
    tr '[:upper:]' '[:lower:]' |
    head -n 1
)"

if [[ -z "$ACTUAL_CERT_SHA256" ]]; then
  printf '%s\n' "$VERIFY_OUTPUT" >&2
  printf 'Unable to read the APK signer certificate digest.\n' >&2
  exit 1
fi

if [[ "$ACTUAL_CERT_SHA256" != "$EXPECTED_CERT_SHA256" ]]; then
  printf 'Signing certificate mismatch.\nExpected: %s\nActual:   %s\n' \
    "$EXPECTED_CERT_SHA256" "$ACTUAL_CERT_SHA256" >&2
  exit 1
fi

printf 'APK signature verified: %s\n' "$ACTUAL_CERT_SHA256"
