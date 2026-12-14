#!/usr/bin/env python3
"""Unit tests for app/src/androidTest/host/run-m2.sh evidence guards."""

import json
import os
from pathlib import Path
import stat
import subprocess
import tempfile
import time
import unittest

REPO_ROOT = Path(__file__).resolve().parents[1]
RUN_M2_SH = REPO_ROOT / "app/src/androidTest/host/run-m2.sh"
SERIAL = "emulator-5554"
RUN_ID = "m2-guard-run-01"
PACKAGE = "io.reader.minliny.rebuild.android.dev"
WRITER_PID = 4102
READER_PID = 5209
FOREIGN_PID = 9991

MOCK_ADB_SCRIPT = """#!/usr/bin/env python3
import json
import os
from pathlib import Path
import subprocess
import sys
import time

def maybe_hang(behavior):
    spawn_pid_file = behavior.get("spawn_sleep_pid_file")
    if spawn_pid_file:
        child = subprocess.Popen(["sleep", str(behavior.get("sleep_sec", 30))])
        Path(spawn_pid_file).write_text(str(child.pid), encoding="utf-8")
        child.wait()
    elif behavior.get("sleep_sec"):
        time.sleep(behavior["sleep_sec"])

args = sys.argv[1:]
log_path = Path(os.environ["MOCK_ADB_LOG"])
with log_path.open("a", encoding="utf-8") as handle:
    handle.write(json.dumps(args) + "\\n")

scenario = json.loads(Path(os.environ["MOCK_ADB_SCENARIO"]).read_text(encoding="utf-8"))

if len(args) >= 2 and args[0] == "-s":
    args = args[2:]

if not args:
    sys.exit(1)

if args[0] == "reverse":
    sys.exit(0)

if args[0] != "shell":
    sys.exit(1)

shell_args = args[1:]
if shell_args == ["getconf", "PAGE_SIZE"]:
    sys.stdout.write(f"{scenario.get('page_size', '16384')}\\r\\n")
elif shell_args == ["pm", "path", PACKAGE_NAME := "io.reader.minliny.rebuild.android.dev"]:
    sys.stdout.write(f"package:/data/app/{PACKAGE_NAME}/base.apk\\n")
elif shell_args == ["pm", "path", f"{PACKAGE_NAME}.test"]:
    sys.stdout.write(f"package:/data/app/{PACKAGE_NAME}.test/base.apk\\n")
elif shell_args == ["date", "+%m-%d %H:%M:%S.000"] or (
    len(shell_args) == 1 and shell_args[0].startswith("date ")
):
    sys.stdout.write("12-14 13:30:00.000\\r\\n")
elif shell_args[:2] == ["am", "force-stop"]:
    sys.exit(0)
elif shell_args[:1] == ["logcat"] or (
    len(shell_args) == 1 and shell_args[0].startswith("logcat ")
):
    phase = scenario.setdefault("_last_phase", "write")
    for line in scenario.get("logcat", {}).get(phase, []):
        sys.stdout.write(line + "\\n")
    sys.stdout.flush()
    logcat_behavior = scenario.get("logcat_behavior", {}).get(phase, {})
    maybe_hang(logcat_behavior)
    sys.exit(logcat_behavior.get("exit_code", 0))
elif shell_args[:3] == ["am", "instrument", "-w"]:
    phase = "write"
    for index, token in enumerate(shell_args):
        if token == "readerM2Phase" and index + 1 < len(shell_args):
            phase = shell_args[index + 1]
    scenario["_last_phase"] = phase
    Path(os.environ["MOCK_ADB_SCENARIO"]).write_text(json.dumps(scenario), encoding="utf-8")
    phase_data = scenario["phases"][phase]
    for marker in phase_data.get("status_markers", []):
        sys.stdout.write(f"INSTRUMENTATION_STATUS: readerM2Marker={marker}\\r\\n")
    for line in phase_data.get("extra_stdout", []):
        sys.stdout.write(line + "\\n")
    if phase_data.get("ok_line", True):
        sys.stdout.write("\\nOK (1 test)\\n")
    sys.stdout.flush()
    maybe_hang(phase_data)
    sys.exit(phase_data.get("exit_code", 0))
else:
    sys.stderr.write(f"Unexpected mock adb shell command: {shell_args}\\n")
    sys.exit(1)
"""


def build_valid_markers(writer_pid=WRITER_PID, reader_pid=READER_PID, run_id=RUN_ID):
    """Build valid status markers for write and cold phases."""
    write_markers = [
        f"M2_NATIVE_PHASE pid={writer_pid} run={run_id} phase=write",
        (
            f"M2_NATIVE_TARGET pid={writer_pid} run={run_id} api=35 "
            "pageSize=16384 webView=131.0 layout=reader-sqlite-50-remote"
        ),
        (
            f"M2_NATIVE_HTTP pid={writer_pid} run={run_id} "
            "gbk=d6d0cec4 http503=true partial=131080 cancelled=true"
        ),
        (
            f"M2_NATIVE_HOST pid={writer_pid} run={run_id} "
            "gbk=d6d0cec4 http503=true partial=131080 webEval=true cancelled=true"
        ),
        (
            f"M2_NATIVE_LOGIN pid={writer_pid} run={run_id} platformWebView=true "
            "hostToWeb=true webToOkHttp=true sourceIsolation=true "
            "backgroundProfileIsolated=true history=true reload=true browserFinished=true"
        ),
        (
            f"M2_NATIVE_SOURCE pid={writer_pid} run={run_id} import=2 group=derived "
            "conditionalConflict=true levels=L1-L5 scopedClear=true subscription=2"
        ),
        (
            f"M2_NATIVE_ONLINE pid={writer_pid} run={run_id} search=true "
            "searchReferenceDetail=true toc=4 onlineBody=true "
            "failedRefreshRetains=true offlineCache=true switchedScalar=14"
        ),
        (
            f"M2_NATIVE_DOWNLOAD pid={writer_pid} run={run_id} request=req-1 "
            "panelRetiredOwner=true lifecycle=paused,resumed,cancelled "
            "completed=1 exactPayload=sha256:abc"
        ),
    ]
    cold_markers = [
        f"M2_NATIVE_PHASE pid={reader_pid} run={run_id} phase=cold",
        (
            f"M2_NATIVE_TARGET pid={reader_pid} run={run_id} api=35 "
            "pageSize=16384 webView=131.0 layout=reader-sqlite-50-remote"
        ),
        (
            f"M2_NATIVE_COLD pid={reader_pid} run={run_id} writer={writer_pid} "
            "source=beta scalar=14 cache=true action=op-2 exactPayload=true"
        ),
    ]
    return {"write": write_markers, "cold": cold_markers}


def build_base_scenario():
    """Return a valid scenario dict before test-specific mutations."""
    markers = build_valid_markers()
    return {
        "page_size": "16384",
        "phases": {
            "write": {"status_markers": list(markers["write"]), "ok_line": True, "exit_code": 0},
            "cold": {"status_markers": list(markers["cold"]), "ok_line": True, "exit_code": 0},
        },
        "logcat": {"write": [], "cold": []},
    }


class RunM2GuardTests(unittest.TestCase):
    """Exercise run-m2.sh against loopback_fixture.py and a mock adb binary."""

    def execute_run_m2(self, scenario, run_id=RUN_ID, evidence_name="evidence", extra_env=None):
        with tempfile.TemporaryDirectory() as tmp:
            tmp_path = Path(tmp)
            mock_adb = tmp_path / "adb"
            mock_adb.write_text(MOCK_ADB_SCRIPT, encoding="utf-8")
            mock_adb.chmod(mock_adb.stat().st_mode | stat.S_IXUSR)

            scenario_file = tmp_path / "scenario.json"
            scenario_file.write_text(json.dumps(scenario), encoding="utf-8")
            adb_log = tmp_path / "adb-calls.jsonl"
            evidence_dir = tmp_path / evidence_name

            env = os.environ.copy()
            env["READER_ADB"] = str(mock_adb)
            env["MOCK_ADB_SCENARIO"] = str(scenario_file)
            env["MOCK_ADB_LOG"] = str(adb_log)
            if extra_env:
                env.update(extra_env)

            result = subprocess.run(
                ["bash", str(RUN_M2_SH), SERIAL, run_id, str(evidence_dir)],
                cwd=REPO_ROOT,
                env=env,
                capture_output=True,
                text=True,
                encoding="utf-8",
                timeout=30,
                check=False,
            )
            adb_calls = (
                [json.loads(line) for line in adb_log.read_text(encoding="utf-8").splitlines() if line]
                if adb_log.is_file()
                else []
            )
            files = {}
            if evidence_dir.is_dir():
                for item in sorted(evidence_dir.iterdir()):
                    if item.is_file():
                        files[item.name] = item.read_text(encoding="utf-8", errors="replace")
            return result, adb_calls, files

    def test_accepts_strict_status_stream_and_ignores_noisy_logcat(self):
        scenario = build_base_scenario()
        # Inject foreign-PID and wrong-run status markers; awk must filter them out.
        scenario["phases"]["write"]["status_markers"].extend([
            f"M2_NATIVE_HOST pid={FOREIGN_PID} run={RUN_ID} gbk=deadbeef",
            f"M2_NATIVE_DOWNLOAD pid={WRITER_PID} run=stale-run-99 panelRetiredOwner=false",
        ])
        # Inject forged logcat noise; run-m2.sh must treat logcat as diagnostic only.
        scenario["logcat"]["write"] = [
            f"12-14 13:30:01.000  1000  1000 I System.out: M2_NATIVE_PHASE pid={FOREIGN_PID} run={RUN_ID} phase=write",
            f"12-14 13:30:01.001  1000  1000 I System.out: M2_NATIVE_DOWNLOAD pid={WRITER_PID} run={RUN_ID} forged=true",
        ]
        scenario["logcat"]["cold"] = [
            f"12-14 13:30:02.000  1000  1000 I System.out: M2_NATIVE_COLD pid={WRITER_PID} run={RUN_ID} forged=true",
        ]

        result, adb_calls, files = self.execute_run_m2(scenario)

        self.assertEqual(result.returncode, 0, msg=f"stderr={result.stderr}\nstdout={result.stdout}")
        self.assertIn("PASS Android M2 production-host loopback and independent-process readback", result.stdout)
        self.assertIn("live", result.stdout)
        self.assertIn("fixture ready on loopback port", files["http.log"])
        self.assertIn('"GET /ready HTTP/1.1" 200', files["http.log"])
        self.assertIn("M2_HOST_PREFLIGHT pageSize=16384", files["preflight.log"])
        self.assertIn("forged=true", files["write-logcat.log"])
        self.assertNotIn("forged=true", files["write-markers.log"])
        self.assertNotIn(str(FOREIGN_PID), files["write-markers.log"])
        self.assertNotIn("stale-run-99", files["write-markers.log"])
        self.assertIn(f"M2_NATIVE_COLD pid={READER_PID} run={RUN_ID} writer={WRITER_PID}", files["cold-markers.log"])

        reverse_removes = [call for call in adb_calls if "reverse" in call and "--remove" in call]
        force_stops = [call for call in adb_calls if "force-stop" in call and PACKAGE in call]
        self.assertEqual(len(reverse_removes), 1)
        self.assertEqual(len(force_stops), 1)

    def test_rejects_logcat_only_markers_without_status_stream(self):
        scenario = build_base_scenario()
        valid_write = scenario["phases"]["write"]["status_markers"]
        scenario["phases"]["write"]["status_markers"] = []
        scenario["logcat"]["write"] = [
            f"12-14 13:30:01.000  1000  1000 I System.out: {line}" for line in valid_write
        ]

        result, _, _ = self.execute_run_m2(scenario)

        self.assertNotEqual(result.returncode, 0)
        self.assertIn("M2 write phase missing a unique run/PID marker", result.stderr)

    def test_rejects_wrong_run_id_in_status_stream(self):
        scenario = build_base_scenario()
        wrong_markers = build_valid_markers(run_id="other-run-999")
        scenario["phases"]["write"]["status_markers"] = wrong_markers["write"]
        scenario["logcat"]["write"] = [
            f"12-14 13:30:01.000  1000  1000 I System.out: M2_NATIVE_PHASE pid={WRITER_PID} run={RUN_ID} phase=write"
        ]

        result, _, _ = self.execute_run_m2(scenario)

        self.assertNotEqual(result.returncode, 0)
        self.assertIn(f"M2 write phase missing a unique run/PID marker for {RUN_ID}", result.stderr)

    def test_rejects_cold_phase_reusing_writer_pid(self):
        scenario = build_base_scenario()
        reused_markers = build_valid_markers(writer_pid=WRITER_PID, reader_pid=WRITER_PID)
        scenario["phases"]["cold"]["status_markers"] = reused_markers["cold"]

        result, _, _ = self.execute_run_m2(scenario)

        self.assertNotEqual(result.returncode, 0)
        self.assertIn(f"M2 cold phase reused the writer PID: {WRITER_PID}", result.stderr)

    def test_rejects_cross_pid_download_marker_injection(self):
        scenario = build_base_scenario()
        mutated_write = []
        for marker in scenario["phases"]["write"]["status_markers"]:
            if marker.startswith("M2_NATIVE_DOWNLOAD "):
                mutated_write.append(marker.replace(f"pid={WRITER_PID}", f"pid={FOREIGN_PID}", 1))
            else:
                mutated_write.append(marker)
        scenario["phases"]["write"]["status_markers"] = mutated_write
        scenario["logcat"]["write"] = [
            (
                "12-14 13:30:01.000  1000  1000 I System.out: "
                f"M2_NATIVE_DOWNLOAD pid={WRITER_PID} run={RUN_ID} request=req-1 "
                "panelRetiredOwner=true lifecycle=paused,resumed,cancelled completed=1 exactPayload=sha256:abc"
            )
        ]

        result, _, _ = self.execute_run_m2(scenario)

        self.assertNotEqual(result.returncode, 0)
        self.assertIn("M2 write phase missing assertion marker: DOWNLOAD", result.stderr)

    def test_rejects_invalid_run_arguments(self):
        scenario = build_base_scenario()
        for invalid_run in ("../escape", "-leading-dash", "bad$run", "a" * 65):
            with self.subTest(run_id=invalid_run):
                result, adb_calls, _ = self.execute_run_m2(scenario, run_id=invalid_run)
                self.assertEqual(result.returncode, 2)
                self.assertIn(
                    "Expected a 1-64 character run key starting with a letter or digit and an absolute evidence directory",
                    result.stderr,
                )
                self.assertEqual(adb_calls, [])

    def test_preserves_nonzero_instrumentation_exit_code(self):
        scenario = build_base_scenario()
        scenario["phases"]["write"]["exit_code"] = 17

        result, _, _ = self.execute_run_m2(scenario)

        self.assertEqual(result.returncode, 17, msg=f"stderr={result.stderr}")
        self.assertIn("M2 write phase instrumentation failed (exit 17)", result.stderr)

    def test_instrumentation_timeout_kills_process_group(self):
        scenario = build_base_scenario()
        with tempfile.TemporaryDirectory() as pid_tmp:
            pid_file = Path(pid_tmp) / "child.pid"
            scenario["phases"]["write"]["spawn_sleep_pid_file"] = str(pid_file)
            scenario["phases"]["write"]["sleep_sec"] = 30

            started = time.monotonic()
            result, _, _ = self.execute_run_m2(
                scenario,
                extra_env={"READER_M2_INSTRUMENT_TIMEOUT_SEC": "1"},
            )
            elapsed = time.monotonic() - started

            self.assertEqual(result.returncode, 124, msg=f"stderr={result.stderr}")
            self.assertLess(elapsed, 10.0)
            self.assertIn("M2 write phase instrumentation timed out", result.stderr)
            self.assertTrue(pid_file.is_file())
            child_pid = int(pid_file.read_text(encoding="utf-8").strip())
            with self.assertRaises(ProcessLookupError):
                os.kill(child_pid, 0)

    def test_rejects_logcat_collection_failure(self):
        scenario = build_base_scenario()
        scenario["logcat_behavior"] = {"write": {"exit_code": 9}}

        result, _, _ = self.execute_run_m2(scenario)

        self.assertEqual(result.returncode, 9, msg=f"stderr={result.stderr}")
        self.assertIn("M2 write phase logcat collection failed (exit 9)", result.stderr)

    def test_logcat_timeout_exits_124(self):
        scenario = build_base_scenario()
        scenario["logcat_behavior"] = {"write": {"sleep_sec": 30}}

        started = time.monotonic()
        result, _, _ = self.execute_run_m2(
            scenario,
            extra_env={"READER_M2_LOGCAT_TIMEOUT_SEC": "1"},
        )
        elapsed = time.monotonic() - started

        self.assertEqual(result.returncode, 124, msg=f"stderr={result.stderr}")
        self.assertLess(elapsed, 10.0)
        self.assertIn("M2 write phase logcat timed out", result.stderr)

    def test_preserves_instrumentation_exit_code_when_logcat_also_fails(self):
        scenario = build_base_scenario()
        scenario["phases"]["write"]["exit_code"] = 23
        scenario["logcat_behavior"] = {"write": {"exit_code": 9}}

        result, _, _ = self.execute_run_m2(scenario)

        self.assertEqual(result.returncode, 23, msg=f"stderr={result.stderr}")
        self.assertIn("M2 write phase instrumentation failed (exit 23)", result.stderr)
        self.assertIn("M2 write phase logcat collection failed (exit 9)", result.stderr)


if __name__ == "__main__":
    unittest.main()
