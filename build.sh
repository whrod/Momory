#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="${SDK_CACHE:-/tmp/photoflow-sdk}"
PLATFORM="$SDK/android-36/android.jar"
TOOLS="$SDK/android-15"
OUT="$PWD/build"
rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/package/lib/arm64-v8a"
"$TOOLS/aapt2" compile --dir res -o "$OUT/res.zip"
"$TOOLS/aapt2" link -I "$PLATFORM" --manifest AndroidManifest.xml --java "$OUT" -A assets -o "$OUT/base.apk" "$OUT/res.zip"
java -jar "$SDK/ecj.jar" -source 8 -target 8 -cp "$PLATFORM:$SDK/ort/classes.jar" -d "$OUT/classes" $(find src noads -name '*.java')
(cd "$OUT/classes" && zip -q -r "$OUT/app.jar" .)
"$TOOLS/d8" --min-api 30 --lib "$PLATFORM" --output "$OUT/dex" "$OUT/app.jar" "$SDK/ort/classes.jar"
cp "$OUT/dex/classes.dex" "$OUT/package/"
cp "$SDK/ort/jni/arm64-v8a/"*.so "$OUT/package/lib/arm64-v8a/"
mkdir -p "$OUT/package/META-INF"
cp THIRD_PARTY_LICENSE.txt "$OUT/package/META-INF/THIRD_PARTY_LICENSE.txt"
(cd "$OUT/package" && zip -q -r "$OUT/base.apk" classes.dex lib META-INF)
"$TOOLS/zipalign" -f -P 16 4 "$OUT/base.apk" "$OUT/aligned.apk"
KEY="${PHOTO_FLOW_KEYSTORE:-$HOME/.photoflow-dev.jks}"
if [[ ! -f "$KEY" ]]; then
 keytool -genkeypair -keystore "$KEY" -storepass android -keypass android -alias photoflow -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=PhotoFlow AI Development" -noprompt
fi
"$TOOLS/apksigner" sign --ks "$KEY" --ks-pass pass:android --key-pass pass:android --ks-key-alias photoflow --out "$OUT/PhotoFlowAI-v0.5.0.apk" "$OUT/aligned.apk"
"$TOOLS/apksigner" verify --verbose "$OUT/PhotoFlowAI-v0.5.0.apk"
