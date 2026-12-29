![VelaStream Android edition](docs/screenshots/velastream.svg)

**Developed by Shanmukh Sharma** · Custom Android edition

Stream authorized torrents while they download, play local transfers in the built-in player and organize your library on an ARM64 Android phone or TV.

**[Download APK · v1.0.0](https://github.com/0xSHSH/velastream/releases/download/v1.0.0/VelaStream-v1.0.0-release.apk)** · [Release notes and checksum](https://github.com/0xSHSH/velastream/releases/tag/v1.0.0) · [Debug builds](https://github.com/0xSHSH/velastream/actions/workflows/android.yml) · [Privacy](PRIVACY.md) · [License](LICENSE) · [Notices and source history](NOTICE.md)

## Screenshots

| Library | Ready filter | Settings | Appearance |
| :---: | :---: | :---: | :---: |
| [![Library with download progress and four sample videos](docs/screenshots/library.png)](docs/screenshots/library.png) | [![Ready filter showing two completed downloads](docs/screenshots/ready.png)](docs/screenshots/ready.png) | [![Playback, storage and network settings](docs/screenshots/settings.png)](docs/screenshots/settings.png) | [![Dark mode, color palettes and motion controls](docs/screenshots/appearance.png)](docs/screenshots/appearance.png) |

Select a screenshot to view it at full size. These Android UI tests use sample downloads with video thumbnails disabled.

## Install the signed APK

1. Sign in with GitHub access to this private repository. Download [VelaStream-v1.0.0-release.apk](https://github.com/0xSHSH/velastream/releases/download/v1.0.0/VelaStream-v1.0.0-release.apk) on an ARM64 Android 8.0+ phone or TV.
2. To verify the file, download the [SHA-256 checksum](https://github.com/0xSHSH/velastream/releases/download/v1.0.0/VelaStream-v1.0.0-release.apk.sha256) into the same folder. On Linux run `sha256sum -c VelaStream-v1.0.0-release.apk.sha256`.
3. Open the APK to install. Saving to shared Downloads requires Android 10 or newer. The default destination is `Downloads/VelaStream`.
4. Try an official Linux distribution torrent or a video you have permission to share. Select Direct Play to stream video. The feed depends on available peers and may start empty.

**Switching from a debug build?** Android requires matching signing keys for an in-place upgrade. Back up important data before uninstalling an older debug build. Updates are manual through [GitHub Releases](https://github.com/0xSHSH/velastream/releases).

## Inside the library

| Tool | What it does |
| --- | --- |
| My library | On phones, shows item count and combined progress for selected downloads with known sizes. Direct Play is excluded from the byte total. |
| Local search | Type `film chapter` to match a title containing “Film” and a filename containing “chapter”, in either order. |
| Video files | Finds entries containing a recognized video file, including multi-file torrents. |
| Paused | Finds unfinished paused transfers. Choose Clear filters on mobile to reset the query and view. |

The Android edition uses a mint and violet launcher mark, an updated AMOLED palette and a separate application ID, `com.shanmukhsharma.velastream`. It can coexist with the original app. The Kotlin namespace stays unchanged for native compatibility.

## Privacy before playback

BitTorrent exposes your IP address to peers. Search queries and media metadata can travel to other devices and web providers. Removing a library row may leave cached metadata available for relay. Review [network behavior and seeding](PRIVACY.md) before opening the app. Use only content you have permission to download and share.

## Build and test

Use Linux, JDK 17, Android SDK 36, Build Tools 35.0.0, NDK 28.2.13676358, the GitHub CLI, unzip and GNU coreutils. Set `ANDROID_HOME` and start in a clean checkout. Sign in with `gh auth login` for private release access or set `VELASTREAM_BASE_APK` to a local copy of the signed VelaStream v1.0.0 APK.

```bash
bash scripts/vela-debug.sh
```

The script verifies the pinned VelaStream v1.0.0 APK digest, extracts only the required ARM64 native libraries, compiles the Android client and runs the VelaStream library tests. It writes `VelaStream-debug.apk` at the repository root. Run this in a separate checkout from native development as it replaces generated JNI libraries.

For native source changes, install the toolchains described in [the player build](android/mpv/build.sh) and [the engine build](engine-rs/build-android.sh), then run `cd android && ./gradlew :app:assembleDebug` in a clean checkout. The quick build bypasses both native build tasks.

CI verifies the APK signature and packages a SHA-256 checksum and matching `update.json`. The manifest is for reference. Automatic updates are disabled. No production signing key is stored in this repository.

## Device smoke test

- Confirm the VelaStream icon and Settings → About credit.
- Pause and resume a test transfer. Check the Paused filter and the progress total.
- Open a permitted video, seek, rotate and resume playback. Check TV focus navigation separately.


---

If you found this repository useful, you can support [Shanmukh Sharma’s open-source work](https://buymeacoffee.com/shanmukhsharma).

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=flat-square&logo=buymeacoffee&logoColor=000000)](https://buymeacoffee.com/shanmukhsharma)
