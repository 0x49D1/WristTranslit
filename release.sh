#!/bin/sh
# Builds a signed APK of the current commit and publishes it as a GitHub release.
# Bump versionCode and versionName in app/build.gradle, add a "## <version>: ..."
# section to CHANGELOG.md (it becomes the release notes), commit, then run this.
set -eu
cd "$(dirname "$0")"
[ -z "$(git status --porcelain)" ] || { echo "commit your changes first" >&2; exit 1; }
K=$HOME/.config/wristtranslit
V=$(sed -n "s/^ *versionName '\(.*\)'$/\1/p" app/build.gradle)
# this version's section of the changelog
NOTES=$(awk -v v="$V" '/^## /{on = index($0, "## " v ":") == 1; next} on' CHANGELOG.md)
[ -n "$NOTES" ] || { echo "CHANGELOG.md has no section for $V" >&2; exit 1; }
git push -q
KEYSTORE=$K/release.keystore KS_PASS_FILE=$K/password ./build.sh
mkdir -p out/release
cp translit.apk "out/release/wristtranslit-$V.apk"
(cd out/release && sha256sum "wristtranslit-$V.apk" > "wristtranslit-$V.apk.sha256")
gh release create "v$V" "out/release/wristtranslit-$V.apk" "out/release/wristtranslit-$V.apk.sha256" \
    --target "$(git rev-parse HEAD)" --title "WristTranslit $V" --prerelease --notes "$NOTES" "$@"
