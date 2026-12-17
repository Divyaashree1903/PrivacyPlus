#!/usr/bin/env bash
# Dependency-free APK build for Linux/macOS with an Android SDK and JDK (or ECJ).
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?Path to SDK platforms/android-36/android.jar}"
: "${BUILD_TOOLS:?Path to Android SDK build-tools/36.0.0}"
: "${ZXING_JAR:?Path to ZXing core 3.5.3 jar}"
mkdir -p build/{generated,classes,dex,output}
rm -rf build/generated/* build/classes/* build/dex/*
"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o build/resources.zip
sed '1s/<manifest /<manifest package="com.mobileshield.audit" /' app/src/main/AndroidManifest.xml > build/AndroidManifest.xml
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest build/AndroidManifest.xml --java build/generated --min-sdk-version 29 --target-sdk-version 36 --version-code 3 --version-name 1.2 -o build/base.apk build/resources.zip
find app/src/main/java build/generated -name '*.java' > build/sources.txt
if [[ -n "${ECJ_JAR:-}" ]]; then
  java -jar "$ECJ_JAR" -proc:none -8 -nowarn -classpath "$ANDROID_JAR:$ZXING_JAR" -d build/classes @build/sources.txt
else
  javac --release 8 -classpath "$ANDROID_JAR:$ZXING_JAR" -d build/classes @build/sources.txt
fi
find build/classes -name '*.class' > build/classes.txt
"$BUILD_TOOLS/d8" --min-api 29 --lib "$ANDROID_JAR" --output build/dex @build/classes.txt "$ZXING_JAR"
cp build/base.apk build/unsigned.apk
(cd build/dex && zip -q -j ../unsigned.apk classes*.dex)
"$BUILD_TOOLS/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk
# Local debug key (not committed). Supply your own key for distribution.
KEY="${KEYSTORE:-build/debug.keystore}"
if [[ ! -f "$KEY" ]]; then
  keytool -genkeypair -keystore "$KEY" -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=MobileShield Debug,O=Demo,C=US' >/dev/null 2>&1
fi
"$BUILD_TOOLS/apksigner" sign --ks "$KEY" --ks-key-alias "${KEY_ALIAS:-androiddebugkey}" --ks-pass "pass:${KEY_PASS:-android}" --out build/output/MobileShield.apk build/aligned.apk
"$BUILD_TOOLS/apksigner" verify --verbose build/output/MobileShield.apk
"$BUILD_TOOLS/zipalign" -c -p 4 build/output/MobileShield.apk
