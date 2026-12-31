#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

QUDS_HOME="${QUDS_HOME:-/home/antigravity/MohammedAsaadAsaad/quds}"
QUDS_BIN="${QUDS_BIN:-$QUDS_HOME/build/quds}"
export QUDS_HOME

ANDROID_SDK="${ANDROID_SDK:-/opt/android-sdk}"
BUILD_TOOLS="${BUILD_TOOLS:-$ANDROID_SDK/build-tools/35.0.0}"
ANDROID_JAR="${ANDROID_JAR:-$ANDROID_SDK/platforms/android-35/android.jar}"

mkdir -p dist platforms/web build_apk/lib/arm64-v8a build_apk/lib/x86_64 build_apk/classes build_apk/dex

echo "==> [1/4] Building Linux x86_64 native binary..."
"$QUDS_BIN" build src/main.quds --release --no-cache -o dist/buraq_pulse

echo "==> [2/4] Building Windows x86_64 native executable..."
"$QUDS_BIN" build src/main.quds --release --no-cache --target windows-x86_64 -o dist/buraq_pulse.exe

echo "==> [3/4] Building WebAssembly (wasm32) browser module..."
"$QUDS_BIN" build src/main.quds --release --no-cache --no-main --target wasm32 -o platforms/web/buraq_pulse.wasm
cp platforms/web/buraq_pulse.wasm dist/buraq_pulse.wasm

echo "==> [4/4] Building Android Triple-Activity (Main + Overlay + MiniOverlay) 16 KB-Aligned APK..."
"$QUDS_BIN" build src/main.quds --release --no-cache --shared --target android-aarch64 -o build_apk/lib/arm64-v8a/libburaq_pulse.so
"$QUDS_BIN" build src/main.quds --release --no-cache --shared --target android-x86_64  -o build_apk/lib/x86_64/libburaq_pulse.so

rm -rf build_apk/classes/* build_apk/dex/* build_apk/unaligned.apk build_apk/aligned.apk

# Compile thin NativeActivity manifest bindings (Main + Overlay + MiniOverlay) -> classes.dex
javac --release 8 -cp "$ANDROID_JAR" -d build_apk/classes \
  platforms/android/java/org/quds/buraq/pulse/MainActivity.java \
  platforms/android/java/org/quds/buraq/pulse/OverlayActivity.java \
  platforms/android/java/org/quds/buraq/pulse/MiniOverlayActivity.java

"$BUILD_TOOLS/d8" --min-api 24 --lib "$ANDROID_JAR" --output build_apk/dex \
  build_apk/classes/org/quds/buraq/pulse/*.class

"$BUILD_TOOLS/aapt2" compile --dir platforms/android/res -o build_apk/res.zip
"$BUILD_TOOLS/aapt2" link \
  -o build_apk/unaligned.apk \
  -I "$ANDROID_JAR" \
  --manifest platforms/android/AndroidManifest.xml \
  --min-sdk-version 24 \
  --target-sdk-version 35 \
  build_apk/res.zip

cp build_apk/dex/classes.dex build_apk/classes.dex
(cd build_apk && zip -q unaligned.apk classes.dex && zip -0 -q -r unaligned.apk lib/arm64-v8a/libburaq_pulse.so lib/x86_64/libburaq_pulse.so)

"$BUILD_TOOLS/zipalign" -f -P 16 4 build_apk/unaligned.apk build_apk/aligned.apk

KEYSTORE="build_apk/buraq_pulse_debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -v -keystore "$KEYSTORE" -storepass android -keypass android \
    -alias buraqpulse -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Buraq Pulse,O=Quds,C=PS" >/dev/null 2>&1
fi

"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-pass pass:android \
  --key-pass pass:android \
  --ks-key-alias buraqpulse \
  --out dist/buraq_pulse.apk \
  build_apk/aligned.apk

echo ""
echo "=== Buraq Pulse 4-Platform Artifacts ==="
ls -lh dist/buraq_pulse dist/buraq_pulse.exe dist/buraq_pulse.wasm dist/buraq_pulse.apk
