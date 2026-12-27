#!/bin/sh
# Builds translit.apk without Gradle. aapt2 is x86_64 only, hence qemu.
set -eu
cd "$(dirname "$0")"
SDK=$HOME/.local/share/android-sdk
JAR=$SDK/platform/android-35/android.jar
BT=$SDK/build-tools/android-15
J=/usr/lib/jvm/java-17-openjdk/bin
rm -rf out && mkdir -p out/classes
qemu-x86_64 -L $SDK/x86root $SDK/aapt2/aapt2 link -I $JAR --manifest AndroidManifest.xml -o out/unsigned.apk
$J/javac -nowarn --release 11 -classpath $JAR -d out/classes src/dev/translit/*.java
$J/java -cp $BT/lib/d8.jar com.android.tools.r8.D8 --min-api 29 --lib $JAR --output out $(find out/classes -name '*.class')
python3 -c "import zipfile; zipfile.ZipFile('out/unsigned.apk','a',zipfile.ZIP_DEFLATED).write('out/classes.dex','classes.dex')"
[ -f debug.keystore ] || $J/keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname CN=translit
$J/java -jar $BT/lib/apksigner.jar sign --ks debug.keystore --ks-pass pass:android --out translit.apk out/unsigned.apk
$J/java -jar $BT/lib/apksigner.jar verify translit.apk
