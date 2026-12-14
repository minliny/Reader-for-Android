#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
core_pin=$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["core"])' "$root/pins.json")
core=${READER_CORE_SOURCE:-$root/.build/core-source/$core_pin}
mode=${2:-android}
default_output="$root/.build/native-m3"
[[ "$mode" != host ]] || default_output="$root/.build/native-m3-host"
output=${1:-$default_output}
if [[ -z ${READER_CORE_SOURCE:-} && ! -e "$core/.git" ]]; then
  workspace=$root
  while [[ "$workspace" != / && ! -d "$workspace/Reader-Core" ]]; do
    workspace=$(dirname "$workspace")
  done
  [[ -d "$workspace/Reader-Core" ]] || { echo "Missing Reader-Core workspace root from $root" >&2; exit 2; }
  mkdir -p "$(dirname "$core")"
  git clone --quiet --shared --no-checkout "$workspace/Reader-Core" "$core"
  git -C "$core" checkout --quiet --detach "$core_pin"
  git -C "$core" remote remove origin
fi
[[ $(git -C "$core" rev-parse HEAD) == "$core_pin" ]]
[[ -z $(git -C "$core" status --porcelain) ]]
mkdir -p "$output"
output=$(cd "$output" && pwd)
[[ "$mode" == android || "$mode" == host ]]
if [[ "$mode" == android ]]; then
  target="$core/third_party/rquickjs-sys-0.8.1/src/bindings/aarch64-linux-android.rs"
  [[ -f "$target" ]]
fi
set -x
cd "$core"
: "${JAVA_HOME:=/opt/homebrew/opt/openjdk@17}"
export JAVA_HOME PATH="$JAVA_HOME/bin:$PATH"
cargo_target_dir=${READER_CARGO_TARGET_DIR:-${CARGO_TARGET_DIR:-$(node "$core/scripts/lib/cargo-target-dir.mjs" --json "$core" "$root/.build/cargo" | python3 -c 'import json,sys; print(json.load(sys.stdin)["targetDir"])')}}
mkdir -p "$cargo_target_dir"
export CARGO_TARGET_DIR="$cargo_target_dir" CARGO_NET_OFFLINE=true CARGO_BUILD_JOBS="${READER_CARGO_BUILD_JOBS:-3}"
export READER_CORE_BUILD_INPUT_SNAPSHOT="$output/core-inputs-$mode.json"
export READER_CORE_BUILD_IDENTITY_OUTPUT="$output/core-identity-$mode.json"
node scripts/build-input-snapshot.mjs capture "$READER_CORE_BUILD_INPUT_SNAPSHOT"
if [[ "$mode" == host ]]; then
  bash "$root/scripts/build-host-jni.sh" "$core" "$output/host-jni" "$CARGO_TARGET_DIR"
  shasum -a 256 "$output/host-jni/lib/libreader_core_jni.dylib"
else
  : "${ANDROID_HOME:=$HOME/Library/Android/sdk}"
  export ANDROID_HOME ANDROID_NDK_HOME="$ANDROID_HOME/ndk/26.3.11579264"
  export ANDROID_ABIS=arm64-v8a ANDROID_API=26
  export ANDROID_JNI_BUILD_ROOT="$output/android-jni"
  export CMAKE="$ANDROID_HOME/cmake/3.22.1/bin/cmake" CMAKE_BUILD_PARALLEL_LEVEL=3
  LIBCLANG_PATH="$(xcode-select -p)/Toolchains/XcodeDefault.xctoolchain/usr/lib"
  export LIBCLANG_PATH
  export CC_SHELL_ESCAPED_FLAGS=1
  bash build-android-jni.sh
  lib="$output/android-jni/libs/arm64-v8a/libreader_core_jni.so"
  readelf=$(find "$ANDROID_NDK_HOME/toolchains/llvm/prebuilt" -path '*/bin/llvm-readelf' | head -1)
  strip=$(find "$ANDROID_NDK_HOME/toolchains/llvm/prebuilt" -path '*/bin/llvm-strip' | head -1)
  # Ship the release payload without local symbol/debug sections. Dynamic JNI
  # exports and the complete ELF evidence remain available below.
  "$strip" --strip-unneeded "$lib"
  "$readelf" -lW "$lib" | tee "$output/elf-load.txt"
  awk '$1=="LOAD"{found++; if ($NF != "0x4000") bad++} END {exit (found != 3 || bad)}' "$output/elf-load.txt"
  "$readelf" --dyn-syms -W "$lib" | awk '/flock@LIBC/ {print; found=1} END {exit !found}' \
    | tee "$output/elf-flock.txt"
  "$readelf" --dyn-syms -W "$lib" \
    | awk '/Java_com_reader_core_NativeCoreBridge_/ {print $NF}' \
    | LC_ALL=C sort -u > "$output/jni-exports.txt"
  printf '%s\n' \
    Java_com_reader_core_NativeCoreBridge_nativeAbiVersion \
    Java_com_reader_core_NativeCoreBridge_nativeAckEvent \
    Java_com_reader_core_NativeCoreBridge_nativeAssetBegin \
    Java_com_reader_core_NativeCoreBridge_nativeAssetCommit \
    Java_com_reader_core_NativeCoreBridge_nativeAssetReadChunk \
    Java_com_reader_core_NativeCoreBridge_nativeAssetRelease \
    Java_com_reader_core_NativeCoreBridge_nativeAssetWrite \
    Java_com_reader_core_NativeCoreBridge_nativeCancel \
    Java_com_reader_core_NativeCoreBridge_nativeCompleteHostRequestBytes \
    Java_com_reader_core_NativeCoreBridge_nativeCreate \
    Java_com_reader_core_NativeCoreBridge_nativeDeliveryCapabilities \
    Java_com_reader_core_NativeCoreBridge_nativeDestroy \
    Java_com_reader_core_NativeCoreBridge_nativeEnableEventAck \
    Java_com_reader_core_NativeCoreBridge_nativeLastError \
    Java_com_reader_core_NativeCoreBridge_nativeLibraryBackupIdentity \
    Java_com_reader_core_NativeCoreBridge_nativeLibraryExportReadOnly \
    Java_com_reader_core_NativeCoreBridge_nativeLibraryLiveDatabaseProof \
    Java_com_reader_core_NativeCoreBridge_nativePollEvent \
    Java_com_reader_core_NativeCoreBridge_nativeReadEpubEntry \
    Java_com_reader_core_NativeCoreBridge_nativeReadPreparedEntry \
    Java_com_reader_core_NativeCoreBridge_nativeSend \
    Java_com_reader_core_NativeCoreBridge_nativeStorageProbe \
    Java_com_reader_core_NativeCoreBridge_nativeTextEncode \
    Java_com_reader_core_NativeCoreBridge_pingSmoke \
    Java_com_reader_core_NativeCoreBridge_runtimeCancel \
    Java_com_reader_core_NativeCoreBridge_runtimeCreate \
    Java_com_reader_core_NativeCoreBridge_runtimeDestroy \
    Java_com_reader_core_NativeCoreBridge_runtimeSend \
    | LC_ALL=C sort -u > "$output/jni-exports.expected.txt"
  diff -u "$output/jni-exports.expected.txt" "$output/jni-exports.txt"
  shasum -a 256 "$lib"
fi
node scripts/build-input-snapshot.mjs verify "$READER_CORE_BUILD_INPUT_SNAPSHOT"
python3 - "$READER_CORE_BUILD_IDENTITY_OUTPUT" "$core_pin" <<'PY'
import json,sys
identity=json.load(open(sys.argv[1]))
assert identity['gitCommit']==sys.argv[2] and identity['gitDirty'] is False, identity
print(identity)
PY
