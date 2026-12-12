#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
java_home_default=/opt/homebrew/opt/openjdk@17
if [[ -z "${JAVA_HOME:-}" || ! -x "$JAVA_HOME/bin/jlink" ]]; then
  JAVA_HOME=$java_home_default
fi
: "${ANDROID_HOME:=$HOME/Library/Android/sdk}"
export JAVA_HOME ANDROID_HOME PATH="$JAVA_HOME/bin:$PATH"
gradle_bin=${READER_GRADLE_BIN:-$(command -v gradle)}
version=$("$gradle_bin" --version | awk '/^Gradle / { print $2; exit }')
case "$version" in
  8.13|9.5.1) ;;
  *) echo "Gradle 8.13 or the verified 9.5.1 toolchain is required (observed ${version:-unknown})" >&2; exit 2 ;;
esac
exec "$gradle_bin" --no-daemon "$@"
