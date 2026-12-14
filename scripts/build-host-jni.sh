#!/usr/bin/env bash
set -euo pipefail
core=$(cd "$1" && pwd)
mkdir -p "$2"
out=$(cd "$2" && pwd)
target_dir=${3:-${CARGO_TARGET_DIR:?}}
java_root=${JAVA_HOME:-$(java -XshowSettings:properties -version 2>&1 | sed -n 's/^ *java.home = //p')}
case "$(uname -s)" in
  Darwin) jni_os=darwin; link_mode=(-dynamiclib); suffix=dylib; nm_cmd=(nm -gU) ;;
  Linux) jni_os=linux; link_mode=(-shared); suffix=so; nm_cmd=(nm -gD --defined-only) ;;
  *) echo 'Host JNI requires macOS or Linux' >&2; exit 2 ;;
esac

mkdir -p "$out/classes" "$out/lib" "$out/test-classes"
(
  cd "$core"
  cargo rustc --locked -p reader-ffi --lib --crate-type staticlib
)
ffi="$target_dir/debug/libreader_core.a"
[[ -f "$ffi" ]] || { echo "Missing static Core library: $ffi" >&2; exit 2; }

jni_lib="$out/lib/libreader_core_jni.$suffix"
extra_libs=(-lz -ldl -lm)
if [[ "$jni_os" == darwin ]]; then
  extra_libs=(-framework CoreFoundation -lz -liconv -lSystem -lc -lm)
fi
"${CXX:-clang++}" -std=c++17 -fPIC "${link_mode[@]}" -pthread \
  -I "$core/include" -I "$java_root/include" -I "$java_root/include/$jni_os" \
  "$core/bindings/android/jni/reader_jni.cpp" "$ffi" \
  "${extra_libs[@]}" \
  -o "$jni_lib"

actual_symbols=$("${nm_cmd[@]}" "$jni_lib" | awk '{ s = $NF; sub(/^_/, "", s); if (s ~ /^Java_com_reader_core_NativeCoreBridge_/) print s }' | LC_ALL=C sort -u)
expected_symbols=(
  Java_com_reader_core_NativeCoreBridge_nativeAbiVersion
  Java_com_reader_core_NativeCoreBridge_nativeAckEvent
  Java_com_reader_core_NativeCoreBridge_nativeAssetBegin
  Java_com_reader_core_NativeCoreBridge_nativeAssetCommit
  Java_com_reader_core_NativeCoreBridge_nativeAssetReadChunk
  Java_com_reader_core_NativeCoreBridge_nativeAssetRelease
  Java_com_reader_core_NativeCoreBridge_nativeAssetWrite
  Java_com_reader_core_NativeCoreBridge_nativeCancel
  Java_com_reader_core_NativeCoreBridge_nativeCompleteHostRequestBytes
  Java_com_reader_core_NativeCoreBridge_nativeCreate
  Java_com_reader_core_NativeCoreBridge_nativeDeliveryCapabilities
  Java_com_reader_core_NativeCoreBridge_nativeDestroy
  Java_com_reader_core_NativeCoreBridge_nativeEnableEventAck
  Java_com_reader_core_NativeCoreBridge_nativeLastError
  Java_com_reader_core_NativeCoreBridge_nativeLibraryBackupIdentity
  Java_com_reader_core_NativeCoreBridge_nativeLibraryExportReadOnly
  Java_com_reader_core_NativeCoreBridge_nativeLibraryLiveDatabaseProof
  Java_com_reader_core_NativeCoreBridge_nativePollEvent
  Java_com_reader_core_NativeCoreBridge_nativeReadEpubEntry
  Java_com_reader_core_NativeCoreBridge_nativeReadPreparedEntry
  Java_com_reader_core_NativeCoreBridge_nativeSend
  Java_com_reader_core_NativeCoreBridge_nativeStorageProbe
  Java_com_reader_core_NativeCoreBridge_nativeTextEncode
  Java_com_reader_core_NativeCoreBridge_pingSmoke
  Java_com_reader_core_NativeCoreBridge_runtimeCancel
  Java_com_reader_core_NativeCoreBridge_runtimeCreate
  Java_com_reader_core_NativeCoreBridge_runtimeDestroy
  Java_com_reader_core_NativeCoreBridge_runtimeSend
)
missing_symbols=()
for sym in "${expected_symbols[@]}"; do
  if ! printf '%s\n' "$actual_symbols" | grep -Fxq "$sym"; then
    missing_symbols+=("$sym")
  fi
done
if [[ ${#missing_symbols[@]} -gt 0 ]]; then
  echo "Missing expected NativeCoreBridge JNI symbols (${#missing_symbols[@]}):" >&2
  printf '  %s\n' "${missing_symbols[@]}" >&2
  exit 1
fi
echo "Verified all ${#expected_symbols[@]} expected NativeCoreBridge JNI symbols"

"$java_root/bin/javac" --release 8 -d "$out/classes" \
  "$core"/bindings/android/src/main/java/com/reader/core/*.java
"$java_root/bin/javac" --release 8 -cp "$out/classes" -d "$out/test-classes" \
  "$core/bindings/android/tests/QueuedJniConcurrencyTest.java"
"$java_root/bin/java" -Xcheck:jni -Djava.library.path="$out/lib" \
  -cp "$out/classes:$out/test-classes" com.reader.core.QueuedJniConcurrencyTest
echo "Host JNI static link: $jni_lib"
