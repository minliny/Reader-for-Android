#!/usr/bin/env bash
set -euo pipefail

serial="${1:?Exact approved Android AVD serial required}"
run="${2:?Provide a unique M1 instrumentation run key}"
evidence="${3:?Provide a new absolute evidence directory}"

if [[ ! "$run" =~ ^[A-Za-z0-9][A-Za-z0-9_-]{0,63}$ ]]; then
    printf 'Invalid M1 run key: %s\n' "$run" >&2
    exit 1
fi
if [[ "$evidence" != /* ]]; then
    printf 'Evidence directory must be absolute: %s\n' "$evidence" >&2
    exit 1
fi
mkdir "$evidence"

adb="${READER_ADB:-$HOME/Library/Android/sdk/platform-tools/adb}"
target="io.reader.minliny.rebuild.android.dev"
runner="$target.test/androidx.test.runner.AndroidJUnitRunner"
webview_class="io.reader.rebuild.EbookWebViewTest"
picker_class="io.reader.rebuild.SystemDocumentPickerTest"

expected_avd="${READER_AVD_NAME:-reader16k_api36_arm64}"
actual_avd="$("$adb" -s "$serial" emu avd name | sed -n '1{s/\r$//;p;}')"
if [[ "$actual_avd" != "$expected_avd" ]]; then
    printf 'Refusing AVD %s; expected %s\n' "$actual_avd" "$expected_avd" >&2
    exit 1
fi

page_size="$("$adb" -s "$serial" shell getconf PAGE_SIZE | tr -d '\r')"
if [[ "$page_size" != 16384 ]]; then
    printf 'Refusing page size %s; expected 16384\n' "$page_size" >&2
    exit 1
fi
printf 'M1_HOST_PREFLIGHT serial=%s avd=%s pageSize=%s\n' \
    "$serial" "$actual_avd" "$page_size" | tee "$evidence/preflight.log"

assert_installed() {
    local package="$1" paths
    paths="$("$adb" -s "$serial" shell pm path "$package" | tr -d '\r')"
    if ! grep -q '^package:' <<<"$paths"; then
        printf 'Required APK is not installed: %s\n' "$package" >&2
        exit 1
    fi
    printf 'M1_HOST_PACKAGE package=%s paths=%s\n' \
        "$package" "${paths//$'\n'/,}" | tee -a "$evidence/preflight.log"
}
assert_installed "$target"
assert_installed "$target.test"

saf_run="${run}-saf"
if ((${#saf_run} > 64)); then
    checksum="$(printf '%s' "$run" | cksum | cut -d' ' -f1 | cut -c1-10)"
    saf_run="${run:0:49}-saf-$checksum"
fi
[[ "$saf_run" =~ ^[A-Za-z0-9][A-Za-z0-9_-]{0,63}$ ]]
[[ "$saf_run" != "$run" ]]

instrument() {
    local name="$1" phase_run="$2" test_class="$3" method="$4" marker="$5"
    shift 5
    local since status=0
    local instrumentation="$evidence/$name-instrumentation.log"
    local logcat="$evidence/$name-logcat.log"
    local markers="$evidence/$name-markers.log"

    since="$("$adb" -s "$serial" shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r')"
    [[ "$since" =~ ^[0-9]{2}-[0-9]{2}\ [0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}$ ]]
    (
        set -x
        /usr/bin/time -p "$adb" -s "$serial" shell am instrument -w -r \
            -e readerM1Run "$phase_run" "$@" \
            -e class "$test_class#$method" "$runner"
    ) 2>&1 | tee "$instrumentation" || status=$?
    "$adb" -s "$serial" shell \
        "logcat -d -T '$since' -v threadtime -s System.out:I AndroidRuntime:E" >"$logcat"
    awk -v marker="$marker" 'index($0, marker " ") { print }' \
        "$instrumentation" "$logcat" | tee "$markers"
    [[ "$status" -eq 0 ]]
    grep -Fxq 'OK (1 test)' "$instrumentation"
    [[ -s "$markers" ]]
}

instrument_with_host_tap() {
    local name="$1" phase_run="$2" test_class="$3" method="$4" marker="$5"
    shift 5
    local since status=0 instrument_pid request x y
    local instrumentation="$evidence/$name-instrumentation.log"
    local logcat="$evidence/$name-logcat.log"
    local markers="$evidence/$name-markers.log"
    local host_tap="$evidence/$name-host-tap.log"

    since="$("$adb" -s "$serial" shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r')"
    [[ "$since" =~ ^[0-9]{2}-[0-9]{2}\ [0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}$ ]]
    (
        set -x
        /usr/bin/time -p "$adb" -s "$serial" shell am instrument -w -r \
            -e readerM1Run "$phase_run" -e readerM1HostTap 1 "$@" \
            -e class "$test_class#$method" "$runner"
    ) >"$instrumentation" 2>&1 &
    instrument_pid=$!

    for attempt in {1..300}; do
        request="$("$adb" -s "$serial" shell "logcat -d -T '$since' -s System.out:I" 2>/dev/null |
            awk '/M1_WEBVIEW_TAP_REQUEST / { line=$0 } END { print line }')"
        [[ -n "$request" ]] && break
        kill -0 "$instrument_pid" 2>/dev/null || break
        sleep .1
    done
    if [[ -z "$request" ]]; then
        wait "$instrument_pid" || status=$?
        printf 'M1 host tap request missing (status=%s)\n' "$status" >&2
        return 1
    fi
    for field in $request; do
        case "$field" in
            x=*) x="${field#x=}" ;;
            y=*) y="${field#y=}" ;;
        esac
    done
    [[ "${x:-}" =~ ^[0-9]+$ && "${y:-}" =~ ^[0-9]+$ ]]
    printf 'M1_HOST_TAP request="%s" x=%s y=%s\n' "$request" "$x" "$y" | tee "$host_tap"
    sleep 1
    "$adb" -s "$serial" shell input tap "$x" "$y" | tee -a "$host_tap"

    wait "$instrument_pid" || status=$?
    "$adb" -s "$serial" shell \
        "logcat -d -T '$since' -v threadtime -s System.out:I AndroidRuntime:E" >"$logcat"
    awk -v marker="$marker" \
        'index($0, marker " ") || index($0, "M1_WEBVIEW_TAP_REQUEST ") || index($0, "M1_WEBVIEW_HOST_TAP ")' \
        "$instrumentation" "$logcat" | tee "$markers"
    [[ "$status" -eq 0 ]]
    grep -Fxq 'OK (1 test)' "$instrumentation"
    grep -Eq "M1_WEBVIEW_HOST_TAP .*x=$x y=$y accepted=true" "$markers"
}

instrument_with_host_tap write "$run" "$webview_class" \
    writeChaptersSelectionReflowAndRetiredSave M1_WEBVIEW_WRITE

printf 'M1_HOST_FORCE_STOP package=%s\n' "$target" | tee -a "$evidence/preflight.log"
"$adb" -s "$serial" shell am force-stop "$target"

instrument cold "$run" "$webview_class" \
    independentlyColdReopenAndRejectMismatchedWindow M1_COLD

instrument saf "$saf_run" "$picker_class" \
    authorizedPickerImportRetainsOriginal M1_SAF -e readerM1KeepSeed 0

grep -q 'M1_WEBVIEW_WRITE .*pagesize=16384 .*staleDocument=rejected staleGeneration=rejected' \
    "$evidence/write-markers.log"
grep -q 'M1_COLD .*mismatch=CORE_PROCESSED_MAPPING_UNPROVEN persistedAnchorUnchanged=true' \
    "$evidence/cold-markers.log"
grep -q 'M1_SAF .*readGrant=true retainedPrivateSource=[0-9a-f]\{64\} seedRemoved=true' \
    "$evidence/saf-markers.log"
grep -Fq "M1_SAF pid=" "$evidence/saf-markers.log"
grep -Fq " route=$saf_run " "$evidence/saf-markers.log"

printf 'PASS\n' | tee "$evidence/PASS"
