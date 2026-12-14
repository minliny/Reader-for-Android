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

script_dir=$(cd "$(dirname "$0")" && pwd)
actual_symbols=$("${nm_cmd[@]}" "$jni_lib" | awk '{ s = $NF; sub(/^_/, "", s); if (s ~ /^Java_com_reader_core_NativeCoreBridge_/) print s }' | LC_ALL=C sort -u)
expected_symbols=()
while IFS= read -r sym; do
  [[ -n "$sym" ]] && expected_symbols+=("$sym")
done < <(python3 "$script_dir/check-native-jni.py" --print-expected)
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
printf '%s\n' "$actual_symbols" > "$out/jni-exports.txt"

"$java_root/bin/javac" --release 8 -d "$out/classes" \
  "$core"/bindings/android/src/main/java/com/reader/core/*.java
"$java_root/bin/javac" --release 8 -cp "$out/classes" -d "$out/test-classes" \
  "$core/bindings/android/tests/QueuedJniConcurrencyTest.java"
"$java_root/bin/java" -Xcheck:jni -Djava.library.path="$out/lib" \
  -cp "$out/classes:$out/test-classes" com.reader.core.QueuedJniConcurrencyTest
echo "Host JNI static link: $jni_lib"
