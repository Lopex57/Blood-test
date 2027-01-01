#!/bin/sh
# Standalone development build with Android SDK Build Tools 35, without Gradle.
set -eu
cd "$(dirname "$0")/.."
root=$PWD
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
b="$ANDROID_HOME/build-tools/35.0.0"
sdk="$ANDROID_HOME/platforms/android-35/android.jar"
src="$root/app/src/main"
sh blood/build.sh android
dest="$root/blood/build"
apk="$dest/Tylo-Blood-2.15.apk"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
cd "$out"
mkdir -p classes gen lib/arm64-v8a
cp "$dest/jniLibs/arm64-v8a/libtylo.so" lib/arm64-v8a/
cp -r "$root/blood/assets" .
sed 's/<manifest /<manifest package="br.dita" android:versionCode="37" android:versionName="2.15-blood" /;s/${applicationId}/br.dita.blood/g;s/${tyloLabel}/Tylo Blood/g' "$src/AndroidManifest.xml" > AndroidManifest.xml
"$b/aapt2" compile --dir "$src/res" -o res.zip
"$b/aapt2" link --java gen -I "$sdk" --manifest AndroidManifest.xml \
    --min-sdk-version 28 --target-sdk-version 35 --rename-manifest-package br.dita.blood -o raw.apk res.zip
cat > gen/br/dita/BuildConfig.java <<'JAVA'
package br.dita;
public final class BuildConfig {
 public static final boolean TYLO_BLOOD=true;
 public static final String APPLICATION_ID="br.dita.blood";
}
JAVA
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$sdk:$b/core-lambda-stubs.jar" \
    -d classes gen/br/dita/*.java "$src"/java/br/dita/*.java
"$b/d8" --min-api 28 --lib "$sdk" classes/br/dita/*.class
zip -q raw.apk classes.dex assets/*.txt
zip -q -0 raw.apk lib/arm64-v8a/libtylo.so
"$b/zipalign" -P 16 -f 4 raw.apk aligned.apk

# Use a local development key only. Never request the original Tylo signing key.
key="$dest/tylo-blood.keystore"
if [ ! -e "$key" ]; then
 keytool -genkeypair -keystore "$key" -storepass android -keypass android -alias androiddebugkey \
     -keyalg RSA -keysize 3072 -validity 5000 -dname "CN=Tylo Blood Development"
fi
"$b/apksigner" sign --ks "$key" --ks-pass pass:android --out "$apk" aligned.apk
"$b/apksigner" verify --verbose "$apk"
"$b/zipalign" -P 16 -c 4 "$apk"
"$b/aapt" dump badging "$apk" > package.txt
grep -F "package: name='br.dita.blood'" package.txt
grep -F "native-code: 'arm64-v8a'" package.txt
echo "$apk"
