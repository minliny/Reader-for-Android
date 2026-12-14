#!/usr/bin/env bash
set -euo pipefail

serial="${1:?Exact approved Android target required}"
run="${2:?Provide a unique instrumentation run key}"
evidence="${3:?Provide a new absolute evidence directory}"
if [[ ! "$run" =~ ^[a-zA-Z0-9][a-zA-Z0-9_-]{0,63}$ || "$evidence" != /* ]]; then
    echo 'Expected a 1-64 character run key starting with a letter or digit and an absolute evidence directory' >&2
    exit 2
fi

validate_positive_timeout() {
    local name="$1" value="$2"
    if [[ ! "$value" =~ ^[0-9]+([.][0-9]+)?$ || ! "$value" =~ [1-9] ]]; then
        printf '%s must be a positive number of seconds (got: %s)\n' "$name" "$value" >&2
        exit 2
    fi
}

instrument_timeout="${READER_M2_INSTRUMENT_TIMEOUT_SEC:-300}"
logcat_timeout="${READER_M2_LOGCAT_TIMEOUT_SEC:-30}"
validate_positive_timeout "READER_M2_INSTRUMENT_TIMEOUT_SEC" "$instrument_timeout"
validate_positive_timeout "READER_M2_LOGCAT_TIMEOUT_SEC" "$logcat_timeout"

mkdir "$evidence"

adb="${READER_ADB:-$HOME/Library/Android/sdk/platform-tools/adb}"
fixture="$(cd "$(dirname "$0")" && pwd)/loopback_fixture.py"
target="io.reader.minliny.rebuild.android.dev"
runner="$target.test/androidx.test.runner.AndroidJUnitRunner"
class="io.reader.rebuild.NativeM2JourneyTest"
page_size="$("$adb" -s "$serial" shell getconf PAGE_SIZE | tr -d '\r')"
[[ "$page_size" = 16384 ]]
printf 'M2_HOST_PREFLIGHT pageSize=%s\n' "$page_size" | tee "$evidence/preflight.log"
"$adb" -s "$serial" shell pm path "$target"
"$adb" -s "$serial" shell pm path "$target.test"

python3 "$fixture" --port-file "$evidence/loopback-port.txt" >"$evidence/http.log" 2>&1 &
fixture_pid=$!
port=
cleanup() {
    if [[ -n "$port" ]]; then "$adb" -s "$serial" reverse --remove "tcp:$port" || true; fi
    kill "$fixture_pid" 2>/dev/null || true
    wait "$fixture_pid" 2>/dev/null || true
}
trap cleanup EXIT

for _ in {1..80}; do
    if [[ -s "$evidence/loopback-port.txt" ]]; then break; fi
    kill -0 "$fixture_pid"
    sleep .1
done
port="$(cat "$evidence/loopback-port.txt")"
[[ "$port" =~ ^[0-9]+$ ]]
curl --fail --silent "http://127.0.0.1:$port/ready"
"$adb" -s "$serial" reverse "tcp:$port" "tcp:$port"

writer_pid=
reader_pid=

run_bounded() {
    local timeout_sec="$1" log_file="$2" mode="$3"
    shift 3
    python3 -c '
import os
import signal
import subprocess
import sys
import threading

timeout_sec = float(sys.argv[1])
log_file = sys.argv[2]
mode = sys.argv[3]
cmd = sys.argv[4:]
if mode not in ("tee", "capture") or not cmd:
    sys.stderr.write("run_bounded: invalid arguments\n")
    sys.exit(2)

stderr_target = subprocess.STDOUT if mode == "tee" else None
proc = subprocess.Popen(
    cmd,
    stdout=subprocess.PIPE,
    stderr=stderr_target,
    start_new_session=True,
    bufsize=0,
)

def stream_output():
    with open(log_file, "wb") as log_handle:
        try:
            while True:
                chunk = proc.stdout.read(8192)
                if not chunk:
                    break
                log_handle.write(chunk)
                log_handle.flush()
                if mode == "tee":
                    sys.stdout.buffer.write(chunk)
                    sys.stdout.buffer.flush()
        finally:
            proc.stdout.close()

reader = threading.Thread(target=stream_output)
reader.start()

try:
    rc = proc.wait(timeout=timeout_sec)
except subprocess.TimeoutExpired:
    try:
        os.killpg(proc.pid, signal.SIGTERM)
    except ProcessLookupError:
        pass
    try:
        proc.wait(timeout=0.5)
    except subprocess.TimeoutExpired:
        try:
            os.killpg(proc.pid, signal.SIGKILL)
        except ProcessLookupError:
            pass
        proc.wait()
    reader.join(timeout=0.5)
    if reader.is_alive():
        try:
            os.killpg(proc.pid, signal.SIGKILL)
        except ProcessLookupError:
            pass
        reader.join()
    sys.exit(124)

reader.join()
sys.exit(128 + (-rc) if rc < 0 else rc)
' "$timeout_sec" "$log_file" "$mode" "$@"
}

phase() {
    local name="$1" test_class="$2" method="$3" since status=0 logcat_status=0 pid
    since="$("$adb" -s "$serial" shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r')"
    if [[ ! "$since" =~ ^[0-9]{2}-[0-9]{2}\ [0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}$ ]]; then
        printf 'M2 %s phase received an invalid Logcat timestamp: %s\n' "$name" "$since" >&2
        return 1
    fi
    run_bounded "$instrument_timeout" "$evidence/$name.log" tee \
        /usr/bin/time -p "$adb" -s "$serial" shell am instrument -w -r \
        -e readerM2Port "$port" \
        -e readerM2Run "$run" \
        -e readerM2Phase "$name" \
        -e class "$test_class#$method" \
        "$runner" || status=$?

    # Logcat is diagnostic. Only status messages from this invocation can prove the run.
    sed -n 's/^INSTRUMENTATION_STATUS: readerM2Marker=\(M2_NATIVE_.*\)$/\1/p' "$evidence/$name.log" \
        | tr -d '\r' > "$evidence/$name-status.log"
    if pid="$(awk -v run="$run" -v phase="$name" '
        $1 == "M2_NATIVE_PHASE" && $2 ~ /^pid=[1-9][0-9]*$/ &&
            $3 == "run=" run && $4 == "phase=" phase && NF == 4 {
            count++
            pid = substr($2, 5)
        }
        END {
            if (count != 1) exit 1
            print pid
        }
        ' "$evidence/$name-status.log")"; then
        if [[ "$name" = write ]]; then writer_pid="$pid"; else reader_pid="$pid"; fi
    fi

    run_bounded "$logcat_timeout" "$evidence/$name-logcat.log" capture \
        "$adb" -s "$serial" shell "logcat -d -T '$since' -v threadtime -s System.out:I AndroidRuntime:E" \
        || logcat_status=$?
    if (( logcat_status == 124 )); then
        printf 'M2 %s phase logcat timed out after %ss\n' "$name" "$logcat_timeout" >&2
    elif (( logcat_status != 0 )); then
        printf 'M2 %s phase logcat collection failed (exit %s)\n' "$name" "$logcat_status" >&2
    fi

    if (( status != 0 )); then
        if (( status == 124 )); then
            printf 'M2 %s phase instrumentation timed out after %ss\n' "$name" "$instrument_timeout" >&2
        else
            printf 'M2 %s phase instrumentation failed (exit %s)\n' "$name" "$status" >&2
        fi
        return "$status"
    fi
    if (( logcat_status != 0 )); then
        return "$logcat_status"
    fi
    if ! grep -Fxq 'OK (1 test)' "$evidence/$name.log"; then
        printf 'M2 %s phase did not report exactly one passing test (%s)\n' "$name" "$method" >&2
        return 1
    fi
    if [[ -z "${pid:-}" ]]; then
        printf 'M2 %s phase missing a unique run/PID marker for %s\n' "$name" "$run" >&2
        return 1
    fi
    awk -v pid="$pid" -v run="$run" '$2 == "pid=" pid && $3 == "run=" run' \
        "$evidence/$name-status.log" | tee "$evidence/$name-markers.log"
    if ! grep -Eq "^M2_NATIVE_TARGET pid=$pid run=$run .*pageSize=16384 .*layout=reader-sqlite-50-remote$" \
        "$evidence/$name-markers.log"; then
        printf 'M2 %s phase target marker mismatch for run=%s pid=%s\n' "$name" "$run" "$pid" >&2
        return 1
    fi
}

require_marker() {
    local name="$1" label="$2" pattern="$3"
    if ! grep -Eq "$pattern" "$evidence/$name-markers.log"; then
        printf 'M2 %s phase missing assertion marker: %s\n' "$name" "$label" >&2
        return 1
    fi
}

phase write "$class" writeThroughRealAndroidHostAndCore
"$adb" -s "$serial" shell am force-stop "$target"
phase cold "$class" coldProcessRestoresExactSourceScalarAndOriginalDownload
if [[ "$writer_pid" = "$reader_pid" ]]; then
    printf 'M2 cold phase reused the writer PID: %s\n' "$writer_pid" >&2
    exit 1
fi

require_marker write HTTP "^M2_NATIVE_HTTP pid=$writer_pid run=$run .*gbk=d6d0cec4 http503=true partial=131080 cancelled=true$"
require_marker write HOST "^M2_NATIVE_HOST pid=$writer_pid run=$run .*gbk=d6d0cec4 http503=true partial=131080 webEval=true cancelled=true$"
require_marker write LOGIN "^M2_NATIVE_LOGIN pid=$writer_pid run=$run .*hostToWeb=true webToOkHttp=true sourceIsolation=true"
require_marker write SOURCE "^M2_NATIVE_SOURCE pid=$writer_pid run=$run .*conditionalConflict=true levels=L1-L5 scopedClear=true subscription=2$"
require_marker write ONLINE "^M2_NATIVE_ONLINE pid=$writer_pid run=$run .*searchReferenceDetail=true .*offlineCache=true switchedScalar=14$"
require_marker write DOWNLOAD "^M2_NATIVE_DOWNLOAD pid=$writer_pid run=$run .*panelRetiredOwner=true lifecycle=paused,resumed,cancelled "
require_marker cold COLD "^M2_NATIVE_COLD pid=$reader_pid run=$run writer=$writer_pid .*scalar=14 cache=true .*exactPayload=true$"
echo 'PASS Android M2 production-host loopback and independent-process readback'
