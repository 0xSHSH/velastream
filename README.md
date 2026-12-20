![VelaStream Android edition](docs/screenshots/velastream.svg)

**Developed by Shanmukh Sharma** · Custom Android edition

Stream authorized torrents while they download, play local transfers in the built-in player and organize your library on an ARM64 Android phone or TV.

[Android builds](https://github.com/0xSHSH/velastream/actions/workflows/android.yml) · [Privacy](PRIVACY.md) · [License](LICENSE) · [Notices and source history](NOTICE.md)

## Screenshots

| Library | Ready filter | Settings | Appearance |
| :---: | :---: | :---: | :---: |
| [![Library with download progress and four sample videos](docs/screenshots/library.png)](docs/screenshots/library.png) | [![Ready filter showing two completed downloads](docs/screenshots/ready.png)](docs/screenshots/ready.png) | [![Playback, storage and network settings](docs/screenshots/settings.png)](docs/screenshots/settings.png) | [![Dark mode, color palettes and motion controls](docs/screenshots/appearance.png)](docs/screenshots/appearance.png) |

Select a screenshot to view it at full size. These Android UI tests use sample downloads with video thumbnails disabled.

## Try the app

1. Sign in to GitHub with access to this repository. Open **Android builds** and choose a successful run on `main`.
2. Download **VelaStream-arm64-debug** under **Artifacts** and extract it. On Linux, run `sha256sum -c VelaStream-debug.apk.sha256` in that directory.
3. Install `VelaStream-debug.apk` on Android 8.0 or newer (ARM64). Saving to shared Downloads requires Android 10 or newer. The default destination is `Downloads/VelaStream`.
4. Open a legal test torrent, such as an official Linux distribution torrent. For streaming, choose a video you have permission to share and select Direct Play. The feed depends on available peers and may start empty.

This is a debug build. Each fresh CI runner may generate a different signing key. Android can reject an in-place upgrade. Back up your data before uninstalling. A stable release needs a private signing key and a higher version code.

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

Use Linux, JDK 17, Android SDK 36, Build Tools 35.0.0, NDK 28.2.13676358, curl, unzip and GNU coreutils. Set `ANDROID_HOME` and start in a clean checkout.

```bash
bash scripts/vela-debug.sh
```

The script verifies the pinned v1.0.0 APK digest, extracts only the required ARM64 native libraries, compiles the Android client and runs the VelaStream library tests. It writes `VelaStream-debug.apk` at the repository root. Run this in a separate checkout from native development as it replaces generated JNI libraries.

For native source changes, install the toolchains described in [the player build](android/mpv/build.sh) and [the engine build](engine-rs/build-android.sh), then run `cd android && ./gradlew :app:assembleDebug` in a clean checkout. The quick build bypasses both native build tasks.

CI verifies the APK signature and packages a SHA-256 checksum and matching `update.json`. The manifest is for reference. Automatic updates are disabled. No production signing key is stored in this repository.

## Device smoke test

- Confirm the VelaStream icon and Settings → About credit.
- Pause and resume a test transfer. Check the Paused filter and the progress total.
- Open a permitted video, seek, rotate and resume playback. Check TV focus navigation separately.
