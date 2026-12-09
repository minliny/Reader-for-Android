#!/usr/bin/env bash
set -euo pipefail

serial="${1:?Exact approved Android target required}"
run="${2:?Provide a unique instrumentation run key}"
evidence="${3:?Provide a new absolute evidence directory}"
[[ "$run" =~ ^[a-zA-Z0-9_-]{1,64}$ && "$evidence" = /* ]]
mkdir "$evidence"

adb="${READER_ADB:-$HOME/Library/Android/sdk/platform-tools/adb}"
target="${READER_TARGET_PACKAGE:-io.reader.minliny.rebuild.android.dev}"
runner="$target.test/androidx.test.runner.AndroidJUnitRunner"
class="io.reader.rebuild.NativeM4JniTest"
worktree_root="$(cd "$(dirname "$0")/../../../.." && pwd)"
expected_core="$("${READER_PYTHON:-python3}" -c 'import json, sys; print(json.load(open(sys.argv[1], encoding="utf-8"))["core"])' "$worktree_root/pins.json")"
[[ "$expected_core" =~ ^[0-9a-f]{40}$ ]]

page_size="$("$adb" -s "$serial" shell getconf PAGE_SIZE | tr -d '\r')"
runtime_16k=false
[[ "$page_size" = 16384 ]] && runtime_16k=true
if [[ "${READER_REQUIRE_16K:-1}" = 1 && "$page_size" != 16384 ]]; then
    printf 'Refusing page size %s; expected 16384 (set READER_REQUIRE_16K=0 for 4 KB functional testing)\n' \
        "$page_size" >&2
    exit 1
fi
printf 'M4_HOST_PREFLIGHT pageSize=%s runtime16KB=%s target=%s\n' \
    "$page_size" "$runtime_16k" "$target" | tee "$evidence/preflight.log"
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
            -e readerTargetPackage "$target" \
            -e class "$class#$method" \
            "$runner"
    ) 2>&1 | tee "$evidence/$name.log" || status=$?
    "$adb" -s "$serial" shell "logcat -d -T '$since' -v threadtime -s System.out:I AndroidRuntime:E" \
        >"$evidence/$name-logcat.log"
    awk '/M4_NATIVE_(TARGET|IDENTITY|EXPORT|REJECT|ROLLBACK|RESTORE|SOURCE_GROUPS|LOST_ACK|COLD) pid=/' \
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

grep -q "M4_NATIVE_TARGET .*package=$target abi64=true abi=1 core=$expected_core dirty=false .*physicalBackup=true physicalRestore=true" \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_IDENTITY .*libraryChars=32 writerChars=64 writerLowerHex=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_EXPORT .*books=1 .*originals=1 .*sha=[0-9a-f]\{64\}' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_REJECT .*wrongPassword=REJECTED corruptPackage=REJECTED shelfSame=true originalSame=true progressSame=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_ROLLBACK .*physicalCreate=true physicalBackupId=[0-9a-f]\{32\} physicalBackupSha=[0-9a-f]\{64\} physicalReceipt=0600 backupDir=0700 preparePhase=failed postWriteBlocked=true pending=false backupCreate=1 backupRestore=1 storageExport=0 storageApply=0 restoreApply=1 restoreApplyDelegated=0 phase=rolledBack rollbackKind=physical recovery=notRequired shelfSame=true originalSame=true progressSame=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_RESTORE .*target=resources .*statusBeforeApply=true apply=committedCurrent quarantine=true resourceStatus=true parse=true persist=true finalize=true outcome=finalized recovery=complete' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_RESTORE .*target=metadata-only .*statusBeforeApply=true apply=committedCurrent quarantine=true resourceStatus=true metadataOnly=true missingBookState=metadataOnly' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_SOURCE_GROUPS .*code=INTERNAL category=STORAGE_FAILURE reason=SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47 phase=failed failure=SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47 backupCreate=1 backupRestore=0 shelfSame=true originalSame=true progressSame=true incomingVisible=false' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_LOST_ACK .*journal=prepared core=committedCurrent applyCalls=1 statusFaulted=true' \
    "$evidence/write-markers.log"
grep -q 'M4_NATIVE_COLD .*resume=committedCurrent applyCalls=0 statusCalls=[1-9][0-9]* resources=finalized duplicate=false shelfSame=true originalSame=true' \
    "$evidence/cold-markers.log"

printf '%s\n' 'PHYSICAL_ROLLBACK status=PASS receipt=0600 backupDir=0700 pending=false' \
    | tee -a "$evidence/preflight.log"
printf '%s\n' 'FORWARD_RESTORE status=PASS class=committedCurrent quarantineRestoredRules=true' \
    | tee -a "$evidence/preflight.log"
printf '%s\n' 'SOURCE_GROUPS_EXACT47 status=PASS code=INTERNAL category=STORAGE_FAILURE reason=SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47 phase=failed backupRestore=0' \
    | tee -a "$evidence/preflight.log"
echo 'PASS Android M4 real JNI export, physical rollback, exact47 forward restore, four-stage restore and independent-process resume'
