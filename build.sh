#!/bin/sh
set -eu
cd /storage/emulated/0/Android/data/com.androidharness.app/files/workspace/jarvis

MIN_SDK=26
TARGET_SDK=35
VERSION_CODE=1
VERSION_NAME=1.0
ANDROID_JAR=/data/user/0/com.androidharness.app/files/linux/home/android-sdk/platforms/android-35/android.jar

echo "=== JARVIS Ultimate Build ==="
echo "Android SDK: $ANDROID_JAR"
echo "Min SDK: $MIN_SDK, Target SDK: $TARGET_SDK"

# Clean
rm -rf build
mkdir -p build/classes build/dex build/gen

# Step 1: Compile resources with aapt2
echo "Compiling resources..."
aapt2 compile --dir res -o build/res.zip

# Step 2: Link resources into base APK
echo "Linking resources..."
aapt2 link -I "$ANDROID_JAR" \
    --manifest AndroidManifest.xml \
    --java build/gen \
    --min-sdk-version "$MIN_SDK" \
    --target-sdk-version "$TARGET_SDK" \
    --version-code "$VERSION_CODE" \
    --version-name "$VERSION_NAME" \
    -o build/base.apk \
    build/res.zip

# Step 3: Collect all Java sources (including subdirectories)
echo "Collecting Java sources..."
find src build/gen -name '*.java' > build/sources.txt
SRC_COUNT=$(wc -l < build/sources.txt)
echo "Found $SRC_COUNT source files"

# Step 4: Compile Java with javac
echo "Compiling Java..."
javac -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -Xlint:-options \
    -d build/classes @build/sources.txt

# Step 5: Create JAR
echo "Creating JAR..."
jar cf build/classes.jar -C build/classes .

# Step 6: Convert to DEX with d8
echo "Converting to DEX..."
d8 --min-api "$MIN_SDK" --lib "$ANDROID_JAR" --output build/dex build/classes.jar

# Step 7: Package DEX into APK
echo "Packaging APK..."
cp build/base.apk build/unsigned.apk
for dex in build/dex/classes*.dex; do
    jar --update --file build/unsigned.apk -C build/dex "$(basename "$dex")"
done

# Step 8: Sign APK
KEYSTORE=/data/user/0/com.androidharness.app/files/linux/home/.android/debug.keystore
mkdir -p "$(dirname "$KEYSTORE")"
if [ ! -f "$KEYSTORE" ]; then
    echo "Generating debug keystore..."
    keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
        -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"
fi

PACKAGE=$(sed -n 's/.*package="\([^"]*\)".*/\1/p' AndroidManifest.xml | head -n 1)
OUT="build/$PACKAGE.apk"

apksigner sign --ks "$KEYSTORE" --ks-key-alias androiddebugkey \
    --ks-pass pass:android --key-pass pass:android --out "$OUT" build/unsigned.apk

# Step 9: Verify
apksigner verify "$OUT"

echo ""
echo "=== BUILD SUCCESSFUL ==="
echo "APK: $(pwd)/$OUT"
echo "Package: $PACKAGE"
ls -la "$OUT"
