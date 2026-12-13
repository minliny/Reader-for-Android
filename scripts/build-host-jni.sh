#!/usr/bin/env bash
set -euo pipefail
core=$(cd "$1" && pwd)
mkdir -p "$2"
out=$(cd "$2" && pwd)
target_dir=${3:-${CARGO_TARGET_DIR:?}}
java_root=${JAVA_HOME:-$(java -XshowSettings:properties -version 2>&1 | sed -n 's/^ *java.home = //p')}
case "$(uname -s)" in
  Darwin) link_mode=(-dynamiclib); suffix=dylib ;;
  Linux) link_mode=(-shared); suffix=so ;;
  *) echo 'Host JNI requires macOS or Linux' >&2; exit 2 ;;
esac

mkdir -p "$out/classes" "$out/lib" "$out/test-classes"
(
  cd "$core"
  cargo rustc --locked -p reader-ffi --lib --crate-type staticlib
)
ffi="$target_dir/debug/libreader_core.a"
[[ -f "$ffi" ]] || { echo "Missing static Core library: $ffi" >&2; exit 2; }

"${CXX:-clang++}" -std=c++17 -fPIC "${link_mode[@]}" -pthread \
  -I "$core/include" -I "$java_root/include" -I "$java_root/include/$(uname | tr '[:upper:]' '[:lower:]')" \
  "$core/bindings/android/jni/reader_jni.cpp" "$ffi" \
  -framework CoreFoundation -lz -liconv -lSystem -lc -lm \
  -o "$out/lib/libreader_core_jni.$suffix"
"$java_root/bin/javac" --release 8 -d "$out/classes" \
  "$core"/bindings/android/src/main/java/com/reader/core/*.java
"$java_root/bin/javac" --release 8 -cp "$out/classes" -d "$out/test-classes" \
  "$core/bindings/android/tests/QueuedJniConcurrencyTest.java"
"$java_root/bin/java" -Xcheck:jni -Djava.library.path="$out/lib" \
  -cp "$out/classes:$out/test-classes" com.reader.core.QueuedJniConcurrencyTest
echo "Host JNI static link: $out/lib/libreader_core_jni.$suffix"
