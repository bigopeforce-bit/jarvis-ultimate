#!/bin/sh
set -eu
cd /storage/emulated/0/Android/data/com.androidharness.app/files/workspace/jarvis
MIN_SDK=26 TARGET_SDK=35 VERSION_CODE=1 VERSION_NAME=1.0
ANDROID_JAR=/data/user/0/com.androidharness.app/files/linux/home/android-sdk/platforms/android-35/android.jar
rm -rf build
mkdir -p build/classes build/dex build/gen
aapt2 compile --dir res -o build/res.zip
aapt2 link -I "$ANDROID_JAR" --manifest AndroidManifest.xml --java build/gen --min-sdk-version 26 --target-sdk-version 35 --version-code 1 --version-name 1.0 -o build/base.apk build/res.zip
find src build/gen -name '*.java' > build/sources.txt
javac -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -Xlint:-options -d build/classes @build/sources.txt
jar cf build/classes.jar -C build/classes .
d8 --min-api 26 --lib "$ANDROID_JAR" --output build/dex build/classes.jar
cp build/base.apk build/unsigned.apk
for dex in build/dex/classes*.dex; do jar --update --file build/unsigned.apk -C build/dex "$(basename "$dex")"; done
KEYSTORE=/data/user/0/com.androidharness.app/files/linux/home/.android/debug.keystore
mkdir -p $(dirname $KEYSTORE)
[ -f $KEYSTORE ] || keytool -genkeypair -keystore $KEYSTORE -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
KS_PASS=android apksigner sign --ks $KEYSTORE --ks-key-alias androiddebugkey --ks-pass env:KS_PASS --key-pass env:KS_PASS --out build/com.jarvis.ultimate.apk build/unsigned.apk
apksigner verify build/com.jarvis.ultimate.apk
echo "APK: $(pwd)/build/com.jarvis.ultimate.apk"
