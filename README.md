# WristTranslit

Read phone notifications on watches that can't draw your language.

WristTranslit watches the notifications of the apps you tick and posts a copy
written in Latin letters (`გამარჯობა` → `gamarjoba`). Your watch's companion
app forwards that copy.

- Every non-Latin script is converted; you can exempt those your watch shows.
- Georgian is spelled the way people type it, without apostrophes.
- Emoji other than faces (and a list you choose) become words, like `[fire]`.
- The source app is the heading; the sender starts the message.

## Setup

1. Install the APK and allow notifications.
2. Tap **Allow notification access**. For a sideloaded app Android may first
   need Settings → Apps → WristTranslit → ⋮ → **Allow restricted settings**.
3. Tick your messaging apps.
4. In your watch's app, turn notifications on for WristTranslit and off for the
   ticked apps.

Needs Android 10 or newer.

## Status

Early. An early version worked with a COROS PACE 4; the language and emoji
conversion added since still needs testing. Other watches that forward phone
notifications should work but are untried. Unofficial: not affiliated with or
endorsed by any watch maker.

## Privacy

The app has no internet permission. Notification text is processed on the
phone and not stored in files; the copies are ordinary Android notifications,
which your watch's app then handles under its own privacy terms.

## Building

With JDK 17 and the Android SDK (platform 35):

    ./gradlew assembleDebug

The APK lands in `app/build/outputs/apk/debug/`.

Google ships no aarch64 `aapt2`, so on an ARM Linux machine use `./build.sh`
instead. It is written for Arch Linux ARM and expects `jdk17-openjdk`,
`qemu-user`, `python`, and in `~/.local/share/android-sdk`:
`platform/android-35`, `build-tools/android-15` (from Google's platform 35 and
build-tools 35.0.1 zips), `aapt2/aapt2` (from the `com.android.tools.build:aapt2`
Linux jar) and `x86root/` (x86_64 glibc and libgcc).
