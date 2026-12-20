#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -f "$tmp/base.apk"; rmdir "$tmp"' EXIT
curl -fsSL --retry 3 https://github.com/karmugilen/TorTube/releases/download/v1.0.0/TorTube-v1.0.0-release.apk -o "$tmp/base.apk"
echo "3d74b147cdb71a46675a7b99bc6b19fd072f086226b3c6af04ea208889ce1f12  $tmp/base.apk" | sha256sum -c -
cd android
dest=app/src/main/jniLibs/arm64-v8a
mkdir -p "$dest"
libs=(engine avcodec avdevice avfilter avformat avutil swresample swscale mpv player c++_shared)
for lib in "${libs[@]}"; do
  unzip -jo "$tmp/base.apk" "lib/arm64-v8a/lib$lib.so" -d "$dest"
done
./gradlew --no-daemon --no-configuration-cache --max-workers=2 -Dorg.gradle.jvmargs=-Xmx4g -Pkotlin.compiler.execution.strategy=in-process \
  -x :app:buildRustEngine -x :app:buildPlayerLibs :app:assembleDebug :app:testDebugUnitTest --tests 'kar.tortube.DownloadEntryTest.vela*'
apk=app/build/outputs/apk/debug/app-debug.apk
for lib in "${libs[@]}"; do unzip -tq "$apk" "lib/arm64-v8a/lib$lib.so"; done
cp "$apk" ../VelaStream-debug.apk
