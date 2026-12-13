#!/usr/bin/env bash
set -euo pipefail

serial="${1:?Exact approved Android target required}"
run="${2:?Provide a unique instrumentation run key}"
evidence="${3:?Provide a new absolute evidence directory}"
if [[ ! "$run" =~ ^[a-zA-Z0-9][a-zA-Z0-9_-]{0,63}$ || "$evidence" != /* ]]; then
    echo 'Expected a 1–64 character run key starting with a letter or digit and an absolute evidence directory' >&2
    exit 2
fi
mkdir "$evidence"

adb="${READER_ADB:-$HOME/Library/Android/sdk/platform-tools/adb}"
target="${READER_TARGET_PACKAGE:-io.reader.minliny.rebuild.android.dev}"
if [[ ! "$target" =~ ^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$ ]]; then
    printf 'Invalid Android target package: %s\n' "$target" >&2
    exit 2
fi
runner="$target.test/androidx.test.runner.AndroidJUnitRunner"
class="io.reader.rebuild.NativeM4JniTest"
worktree_root="$(cd "$(dirname "$0")/../../../.." && pwd)"
expected_core="$("${READER_PYTHON:-python3}" - "$worktree_root/pins.json" <<'PY'
import json
import re
import sys
from pathlib import Path

path = Path(sys.argv[1])
try:
    pins = json.loads(path.read_text(encoding="utf-8"))
except (OSError, ValueError) as error:
    raise SystemExit(f"Cannot read {path}: {error}")
core = pins.get("core") if isinstance(pins, dict) else None
if not isinstance(core, str) or not re.fullmatch(r"[0-9a-f]{40}", core):
    raise SystemExit(f"Missing 40-char core pin in {path}")
print(core)
PY
)"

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

writer_pid=
reader_pid=
cleanup() {
    # The write phase claims this directory only after its mkdir succeeds.
    if [[ -n "$writer_pid" && "${READER_M4_KEEP_DATA:-0}" != 1 ]]; then
        "$adb" -s "$serial" shell run-as "$target" \
            rm -rf "files/instrumentation-m4/$run" || true
    fi
}
trap cleanup EXIT

phase() {
    local name="$1" method="$2" since status=0 pid
    since="$("$adb" -s "$serial" shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r')"
    if [[ ! "$since" =~ ^[0-9]{2}-[0-9]{2}\ [0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}$ ]]; then
        printf 'M4 %s phase received an invalid Logcat timestamp: %s\n' "$name" "$since" >&2
        return 1
    fi
    (
        set -x
        /usr/bin/time -p "$adb" -s "$serial" shell am instrument -w -r \
            -e readerM4Run "$run" \
            -e readerM4Phase "$name" \
            -e readerTargetPackage "$target" \
            -e class "$class#$method" \
            "$runner"
    ) 2>&1 | tee "$evidence/$name.log" || status=$?

    # Logcat is diagnostic. Only status messages from this invocation can prove the run.
    sed -n 's/^INSTRUMENTATION_STATUS: readerM4Marker=\(M4_NATIVE_.*\)$/\1/p' "$evidence/$name.log" \
        | tr -d '\r' > "$evidence/$name-status.log"
    if pid="$(awk -v run="$run" -v phase="$name" '
        $1 == "M4_NATIVE_PHASE" && $2 ~ /^pid=[1-9][0-9]*$/ &&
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

    "$adb" -s "$serial" shell "logcat -d -T '$since' -v threadtime -s System.out:I AndroidRuntime:E" \
        >"$evidence/$name-logcat.log"
    if (( status != 0 )); then
        printf 'M4 %s phase instrumentation failed (exit %s)\n' "$name" "$status" >&2
        return "$status"
    fi
    if ! grep -Fxq 'OK (1 test)' "$evidence/$name.log"; then
        printf 'M4 %s phase did not report exactly one passing test (%s)\n' "$name" "$method" >&2
        return 1
    fi
    if [[ -z "$pid" ]]; then
        printf 'M4 %s phase missing a unique run/PID marker for %s\n' "$name" "$run" >&2
        return 1
    fi
    awk -v pid="$pid" '$2 == "pid=" pid' "$evidence/$name-status.log" | tee "$evidence/$name-markers.log"
    if ! awk -v target="$target" -v core="$expected_core" '
        $1 == "M4_NATIVE_TARGET" {
            seen = 1
            if ($4 != "package=" target || $5 != "abi64=true" || $6 != "abi=1" ||
                $7 != "core=" core || $8 != "dirty=false" || $9 != "storage=library50" ||
                $10 != "physicalBackup=true" || $11 != "physicalRestore=true") mismatch = 1
        }
        END { exit (!seen || mismatch) }
        ' "$evidence/$name-markers.log"; then
        printf 'M4 %s phase target marker mismatch: expected package %s and clean Core %s, pid=%s\n' \
            "$name" "$target" "$expected_core" "$pid" >&2
        return 1
    fi
}

require_marker() {
    local name="$1" label="$2" pattern="$3"
    if ! grep -Eq "$pattern" "$evidence/$name-markers.log"; then
        printf 'M4 %s phase missing assertion marker: %s\n' "$name" "$label" >&2
        return 1
    fi
}

phase write realJniExportInspectRollbackAndFourStageRestore
require_marker write IDENTITY '^M4_NATIVE_IDENTITY .*libraryChars=32 writerChars=64 writerLowerHex=true$'
require_marker write EXPORT '^M4_NATIVE_EXPORT .*books=1 .*originals=1 .*sha=[0-9a-f]{64}$'
require_marker write REJECT '^M4_NATIVE_REJECT .*wrongPassword=REJECTED corruptPackage=REJECTED shelfSame=true originalSame=true progressSame=true$'
require_marker write ROLLBACK '^M4_NATIVE_ROLLBACK .*physicalCreate=true physicalBackupId=[0-9a-f]{32} physicalBackupSha=[0-9a-f]{64} physicalReceipt=0600 backupDir=0700 preparePhase=failed postWriteBlocked=true pending=false backupCreate=1 backupRestore=1 storageExport=0 storageApply=0 restoreApply=1 restoreApplyDelegated=0 phase=rolledBack rollbackKind=physical recovery=notRequired shelfSame=true originalSame=true progressSame=true$'
require_marker write 'RESTORE (resources)' '^M4_NATIVE_RESTORE .*target=resources .*statusBeforeApply=true apply=committedCurrent quarantine=true resourceStatus=true parse=true persist=true finalize=true outcome=finalized recovery=complete$'
require_marker write 'RESTORE (metadata-only)' '^M4_NATIVE_RESTORE .*target=metadata-only .*statusBeforeApply=true apply=committedCurrent quarantine=true resourceStatus=true metadataOnly=true missingBookState=metadataOnly$'
require_marker write SOURCE_GROUPS '^M4_NATIVE_SOURCE_GROUPS .*code=INTERNAL category=STORAGE_FAILURE reason=SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47 phase=failed failure=SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47 backupCreate=1 backupRestore=0 shelfSame=true originalSame=true progressSame=true incomingVisible=false$'
require_marker write LOST_ACK '^M4_NATIVE_LOST_ACK .*journal=prepared core=committedCurrent applyCalls=1 statusFaulted=true originalPending=true progressPending=true checkpoint=m4-cold-checkpoint[.]properties$'

checkpoint="files/instrumentation-m4/$run/m4-cold-checkpoint.properties"
"$adb" -s "$serial" shell run-as "$target" test -f "$checkpoint"
printf 'M4_HOST_CHECKPOINT path=%s run=%s\n' "$checkpoint" "$run" | tee -a "$evidence/preflight.log"
"$adb" -s "$serial" shell am force-stop "$target"
printf 'M4_HOST_FORCE_STOP package=%s\n' "$target" | tee -a "$evidence/preflight.log"
phase cold coldResumeAfterLostApplyAckInIndependentProcess
if [[ "$writer_pid" = "$reader_pid" ]]; then
    printf 'M4 cold phase reused the writer PID: %s\n' "$writer_pid" >&2
    exit 1
fi
require_marker cold COLD "^M4_NATIVE_COLD pid=$reader_pid writerPid=$writer_pid readerPid=$reader_pid resume=committedCurrent applyCalls=0 statusCalls=[1-9][0-9]* resources=finalized duplicate=false shelfSame=true originalSame=true progressSame=true$"

printf '%s\n' 'PHYSICAL_ROLLBACK status=PASS receipt=0600 backupDir=0700 pending=false' \
    | tee -a "$evidence/preflight.log"
printf '%s\n' 'FORWARD_RESTORE status=PASS class=committedCurrent quarantineRestoredRules=true' \
    | tee -a "$evidence/preflight.log"
printf '%s\n' 'SOURCE_GROUPS_EXACT47 status=PASS code=INTERNAL category=STORAGE_FAILURE reason=SOURCE_GROUPS_UNSUPPORTED_BY_EXACT_LIBRARY47 phase=failed backupRestore=0' \
    | tee -a "$evidence/preflight.log"
echo 'PASS Android M4 real JNI export, physical rollback, exact47 forward restore, four-stage restore and independent-process resume'
