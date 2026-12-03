#!/usr/bin/env bash
set -euo pipefail

serial="${1:?Exact approved Android target required}"
run="${2:?Provide a unique instrumentation run key}"
evidence="${3:?Provide a new absolute evidence directory}"
[[ "$run" =~ ^[a-zA-Z0-9_-]{1,64}$ && "$evidence" = /* ]]
mkdir "$evidence"

adb="${READER_ADB:-$HOME/Library/Android/sdk/platform-tools/adb}"
target="io.reader.minliny.rebuild.android.dev"
runner="$target.test/androidx.test.runner.AndroidJUnitRunner"
class="io.reader.rebuild.NativeM4JniTest"

page_size="$("$adb" -s "$serial" shell getconf PAGE_SIZE | tr -d '\r')"
[[ "$page_size" = 16384 ]]
printf 'M4_HOST_PREFLIGHT pageSize=%s\n' "$page_size" | tee "$evidence/preflight.log"
"$adb" -s "$serial" shell pm path "$target"
"$adb" -s "$serial" shell pm path "$target.test"

cleanup() {
    if [[ "${READER_M4_KEEP_DATA:-0}" != "1" ]]; then
        "$adb" -s "$serial" shell run-as "$target" \
            rm -rf "files/instrumentation-m4/$run" || true
    fi
}
trap cleanup EXIT

phase() {
    local name="$1" test_phase="$2" method="$3" since status=0
    since="$("$adb" -s "$serial" shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r')"
    [[ "$since" =~ ^[0-9]{2}-[0-9]{2}\ [0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}$ ]]
    (
        set -x
        /usr/bin/time -p "$adb" -s "$serial" shell am instrument -w -r \
            -e readerM4Run "$run" \
            -e readerM4Phase "$test_phase" \
            -e class "$class#$method" \
            "$runner"
    ) 2>&1 | tee "$evidence/$name.log" || status=$?
    "$adb" -s "$serial" shell "logcat -d -T '$since' -v threadtime -s System.out:I AndroidRuntime:E" \
        >"$evidence/$name-logcat.log"
    awk '/M4_NATIVE_(TARGET|IDENTITY|EXPORT|REJECT|ROLLBACK|RESTORE|LOST_ACK|COLD) pid=/' \
        "$evidence/$name.log" "$evidence/$name-logcat.log" | tee "$evidence/$name-markers.log"
    [[ "$status" = 0 ]]
    grep -Fxq 'OK (1 test)' "$evidence/$name.log"
}

phase write write realJniExportInspectRollbackAndFourStageRestore
checkpoint="files/instrumentation-m4/$run/m4-cold-checkpoint.properties"
"$adb" -s "$serial" shell run-as "$target" test -f "$checkpoint"
printf 'M4_HOST_CHECKPOINT path=%s run=%s\n' "$checkpoint" "$run" | tee -a "$evidence/preflight.log"
"$adb" -s "$serial" shell am force-stop "$target"
printf 'M4_HOST_FORCE_STOP package=%s\n' "$target" | tee -a "$evidence/preflight.log"
phase cold cold coldResumeAfterLostApplyAckInIndependentProcess

grep -q 'M4_NATIVE_TARGET .*package=io.reader.minliny.rebuild.android.dev abi64=true abi=1 core=44f45c83[0-9a-f]* dirty=false .*physicalBackup=true physicalRestore=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_IDENTITY .*libraryChars=32 writerChars=64 writerLowerHex=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_EXPORT .*books=1 .*originals=1 .*sha=[0-9a-f]\{64\}' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_REJECT .*wrongPassword=REJECTED corruptPackage=REJECTED shelfSame=true originalSame=true progressSame=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_ROLLBACK .*physicalCreate=rejected code=INVALID_PARAMS reason=physicalBackupInvalid fallback=portable backupCreate=1 backupRestore=0 storageExport=1 storageApply=1 restoreApply=1 restoreApplyDelegated=0 phase=rolledBack recovery=complete shelfSame=true originalSame=true progressSame=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_RESTORE .*target=resources .*statusBeforeApply=true apply=committedCurrent resourceStatus=true parse=true persist=true finalize=true outcome=finalized recovery=complete' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_RESTORE .*target=metadata-only .*statusBeforeApply=true apply=committedCurrent resourceStatus=true metadataOnly=true missingBookState=metadataOnly' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_LOST_ACK .*journal=prepared core=committedCurrent applyCalls=1 statusFaulted=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_COLD .*resume=committedCurrent applyCalls=0 statusCalls=[1-9][0-9]* resources=finalized duplicate=false shelfSame=true originalSame=true' \
    "$evidence/cold-markers.log"

printf '%s\n' 'PHYSICAL_ROLLBACK status=NOT_RUN reason=pinned_core_hard_link_denied_on_android_untrusted_app' \
    | tee -a "$evidence/preflight.log"
printf '%s\n' 'PORTABLE_ROLLBACK status=PASS fallbackReason=physicalBackupInvalid' \
    | tee -a "$evidence/preflight.log"
echo 'PASS Android M4 real JNI export, portable rollback, four-stage restore and independent-process resume; physical rollback NOT_RUN'
