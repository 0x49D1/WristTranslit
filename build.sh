#!/bin/sh
# Builds translit.apk on aarch64 without Gradle. aapt2 is x86_64 only, hence qemu.
# Elsewhere use ./gradlew assembleDebug.
# For a release: KEYSTORE=file KS_PASS_FILE=file ./build.sh (key alias "release")
set -eu
cd "$(dirname "$0")"
SDK=$HOME/.local/share/android-sdk
JAR=$SDK/platform/android-35/android.jar
BT=$SDK/build-tools/android-15
J=/usr/lib/jvm/java-17-openjdk/bin
# app ID and versions come from app/build.gradle
get() { sed -n "s/^ *$1 '\{0,1\}\([^']*\)'\{0,1\}$/\1/p" app/build.gradle; }
rm -rf out && mkdir -p out/classes out/gen
sed "s/<manifest /<manifest package=\"$(get applicationId)\" /" app/src/main/AndroidManifest.xml > out/AndroidManifest.xml
X="qemu-x86_64 -L $SDK/x86root"
$X $SDK/aapt2/aapt2 compile --dir app/src/main/res -o out/res.zip
$X $SDK/aapt2/aapt2 link out/res.zip --java out/gen -I $JAR --manifest out/AndroidManifest.xml \
    --min-sdk-version "$(get minSdk)" --target-sdk-version "$(get targetSdk)" \
    --version-code "$(get versionCode)" --version-name "$(get versionName)" -o out/unsigned.apk
$J/javac -nowarn --release 11 -classpath $JAR -d out/classes $(find app/src/main/java out/gen -name '*.java')
$J/java -cp $BT/lib/d8.jar com.android.tools.r8.D8 --min-api "$(get minSdk)" --lib $JAR --output out $(find out/classes -name '*.class')
python3 -c "import zipfile; zipfile.ZipFile('out/unsigned.apk','a',zipfile.ZIP_DEFLATED).write('out/classes.dex','classes.dex')"
# resources.arsc must sit on a 4-byte boundary
$X -E LD_LIBRARY_PATH=$BT/lib64 $BT/zipalign -f 4 out/unsigned.apk out/aligned.apk
if [ -n "${KEYSTORE:-}" ]; then
    set -- --ks "$KEYSTORE" --ks-key-alias release --ks-pass "file:$KS_PASS_FILE"
else
    [ -f debug.keystore ] || $J/keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname CN=debug
    set -- --ks debug.keystore --ks-pass pass:android
fi
$J/java -jar $BT/lib/apksigner.jar sign "$@" --out translit.apk out/aligned.apk
$J/java -jar $BT/lib/apksigner.jar verify translit.apk
