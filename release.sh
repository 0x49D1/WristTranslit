#!/bin/sh
# Builds a signed APK of the current commit and publishes it as a GitHub release.
# Bump versionCode and versionName in app/build.gradle, commit, then run this.
set -eu
cd "$(dirname "$0")"
[ -z "$(git status --porcelain)" ] || { echo "commit your changes first" >&2; exit 1; }
K=$HOME/.config/wristtranslit
V=$(sed -n "s/^ *versionName '\(.*\)'$/\1/p" app/build.gradle)
git push -q
KEYSTORE=$K/release.keystore KS_PASS_FILE=$K/password ./build.sh
mkdir -p out/release
cp translit.apk "out/release/wristtranslit-$V.apk"
(cd out/release && sha256sum "wristtranslit-$V.apk" > "wristtranslit-$V.apk.sha256")
gh release create "v$V" "out/release/wristtranslit-$V.apk" "out/release/wristtranslit-$V.apk.sha256" \
    --target "$(git rev-parse HEAD)" --title "WristTranslit $V" --prerelease "$@"
