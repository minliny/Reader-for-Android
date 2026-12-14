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
  case "$(uname -s)" in
    Darwin) host_os=darwin; host_suffix=dylib ;;
    Linux) host_os=linux; host_suffix=so ;;
    *) echo 'Host JNI requires macOS or Linux' >&2; exit 2 ;;
  esac
  bash "$root/scripts/build-host-jni.sh" "$core" "$output/host-jni" "$CARGO_TARGET_DIR"
  lib="$output/host-jni/lib/libreader_core_jni.$host_suffix"
  [[ -f "$lib" ]] || { echo "Missing host JNI library: $lib" >&2; exit 2; }
  cp "$output/host-jni/jni-exports.txt" "$output/jni-exports-host.txt"
  lib_rel="host-jni/lib/libreader_core_jni.$host_suffix"
  exports_rel="jni-exports-host.txt"
  platform_os="$host_os"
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
  cp "$output/jni-exports.txt" "$output/jni-exports-android.txt"
  python3 "$root/scripts/check-native-jni.py" --print-expected > "$output/jni-exports.expected.txt"
  diff -u "$output/jni-exports.expected.txt" "$output/jni-exports-android.txt"
  lib_rel="android-jni/libs/arm64-v8a/libreader_core_jni.so"
  exports_rel="jni-exports-android.txt"
  platform_os="android"
fi
node scripts/build-input-snapshot.mjs verify "$READER_CORE_BUILD_INPUT_SNAPSHOT"
python3 - "$READER_CORE_BUILD_IDENTITY_OUTPUT" "$core_pin" <<'PY'
import json,sys
identity=json.load(open(sys.argv[1]))
assert identity['gitCommit']==sys.argv[2] and identity['gitDirty'] is False, identity
print(identity)
PY
python3 - "$output" "$mode" "$platform_os" "$core_pin" "$lib_rel" "$exports_rel" <<'PY'
import hashlib, json, sys
from pathlib import Path

output = Path(sys.argv[1])
mode, platform_os, core_pin, lib_rel, exports_rel = sys.argv[2:7]
identity_rel = f"core-identity-{mode}.json"
inputs_rel = f"core-inputs-{mode}.json"

def sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()

receipt = {
    "schemaVersion": 1,
    "mode": mode,
    "platformOs": platform_os,
    "coreCommit": core_pin,
    "libraryRelativePath": lib_rel,
    "librarySha256": sha(output / lib_rel),
    "exportsFile": exports_rel,
    "exportsSha256": sha(output / exports_rel),
    "identityFile": identity_rel,
    "identitySha256": sha(output / identity_rel),
    "inputSnapshotFile": inputs_rel,
    "inputSnapshotSha256": sha(output / inputs_rel),
}
(output / f"jni-receipt-{mode}.json").write_text(json.dumps(receipt, indent=2) + "\n", encoding="utf-8")
print(receipt["librarySha256"], str(output / lib_rel))
PY
python3 "$root/scripts/check-native-jni.py" --mode "$mode" --output "$output" --pins "$root/pins.json"
