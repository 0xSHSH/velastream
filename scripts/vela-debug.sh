#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -f "$tmp/base.apk"; rmdir "$tmp"' EXIT
# The upstream v1.0.0 asset was replaced. Pin our signed copy of the original native libraries.
if [[ -n "${VELASTREAM_BASE_APK:-}" ]]; then
  cp "$VELASTREAM_BASE_APK" "$tmp/base.apk"
else
  gh release download v1.0.0 --repo 0xSHSH/velastream \
    --pattern VelaStream-v1.0.0-release.apk --output "$tmp/base.apk"
fi
echo "328aa95366fb9805322e651154a910baeaccc4143bb21f198b4cc28043b3eb60  $tmp/base.apk" | sha256sum -c -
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
