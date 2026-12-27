<p align="center"><img src="docs/icon.png" width="96" alt=""></p>

# WristTranslit

Read phone notifications on watches that can't draw your language.

<p align="center">
  <img src="docs/demo.gif" width="720" alt="A Georgian message shows as boxes on a watch; with WristTranslit it reads gamarjoba! rogor khar?">
  <br><sub>Illustration, not a photo of a real watch.</sub>
</p>

WristTranslit watches the notifications of the apps you tick and posts a copy
written in Latin letters. Your watch's companion app forwards that copy.

## Screenshots

| Main screen | Settings | Tutorial |
|:---:|:---:|:---:|
| <img src="docs/main.png" width="240" alt="Main screen with a live preview and watch presets"> | <img src="docs/settings.png" width="240" alt="Emoji and phone settings"> | <img src="docs/tour.gif" width="240" alt="The tutorial, page by page"> |

## Features

- Non-Latin scripts become Latin letters; mixed messages are handled piece by piece.
- Presets for COROS, Garmin and Suunto keep the scripts those watches list as
  supported, and a test shows what any other watch can draw.
- Web addresses shrink to `[link]`.
- Emoji other than faces (and a list you choose) become words, like `[fire]`.
- Apps grouped into messaging, email, banking and browsers, with search.
- Per app, you can send only the title and hide the message text.
- Copies clear from the phone after 10 seconds.
- Interface in English, Russian, Georgian, Armenian, Arabic, Persian and Azerbaijani.

## Download

APKs are on the [releases page](https://github.com/0x49D1/WristTranslit/releases).

## Setup

1. Install the APK and follow the tutorial.
2. Allow notifications, then allow reading them. For an app installed from a
   file, Android may first need App info → ⋮ → **Allow restricted settings**.
3. Choose your apps.
4. In your watch's app, turn notifications on for WristTranslit and off for the
   chosen apps.

Needs Android 10 or newer.

## Status

Early. Basic Georgian conversion has worked on a COROS PACE 4. Later features
and the watch presets still need testing on real watches; reports are welcome.
The presets come from the makers' menu language lists, which may not match what
notifications can show. Unofficial: not affiliated with or endorsed by any watch
maker.

## Privacy

The app has no internet permission. Android's notification access lets it see
all notifications; it copies only those of the apps you tick, and remembers
which apps send messages so it can list them first. The copies are ordinary
Android notifications, which your watch's app handles under its own privacy
terms.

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
