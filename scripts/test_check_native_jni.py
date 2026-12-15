#!/usr/bin/env python3
"""Unit tests for scripts/check-native-jni.py."""

from __future__ import annotations

import hashlib
import importlib.util
import json
import os
from pathlib import Path
import platform
import shutil
import stat
import subprocess
import tempfile
import unittest
from unittest import mock

REPO_ROOT = Path(__file__).resolve().parents[1]
CHECK_SCRIPT = REPO_ROOT / "scripts/check-native-jni.py"
SPEC = importlib.util.spec_from_file_location("check_native_jni", CHECK_SCRIPT)
MODULE = importlib.util.module_from_spec(SPEC)
assert SPEC is not None and SPEC.loader is not None
SPEC.loader.exec_module(MODULE)

APK_CHECK_SCRIPT = REPO_ROOT / "scripts/check-unsigned-apks.py"
APK_SPEC = importlib.util.spec_from_file_location("check_unsigned_apks", APK_CHECK_SCRIPT)
APK_MODULE = importlib.util.module_from_spec(APK_SPEC)
assert APK_SPEC is not None and APK_SPEC.loader is not None
APK_SPEC.loader.exec_module(APK_MODULE)

EXPECTED_SYMBOLS = MODULE.EXPECTED_JNI_SYMBOLS
PIN_A = "05b6e216f93abfccfd045f35f265f330253e3e0d"
PIN_B = "1111111111111111111111111111111111111111"


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def find_c_compiler() -> str:
    for candidate in ("clang", "cc", "gcc", "clang++", "g++"):
        resolved = shutil.which(candidate)
        if resolved:
            return resolved
    raise unittest.SkipTest("No host C/C++ compiler available")


def compile_shared_library(symbols: list[str], output_path: Path) -> None:
    compiler = find_c_compiler()
    output_path.parent.mkdir(parents=True, exist_ok=True)
    src = output_path.with_suffix(".c")
    body = "\n".join(f'void {sym}(void) {{}}' for sym in symbols) + "\n"
    src.write_text(body, encoding="utf-8")
    link_flag = "-dynamiclib" if platform.system() == "Darwin" else "-shared"
    subprocess.run(
        [compiler, link_flag, "-fPIC", str(src), "-o", str(output_path)],
        check=True,
        capture_output=True,
        text=True,
    )


def write_fixture(
    root: Path,
    mode: str,
    platform_os: str,
    core_pin: str = PIN_A,
    identity_commit: str = PIN_A,
    git_dirty: bool = False,
    exported_txt_symbols: list[str] | None = None,
    lib_bytes: bytes | None = None,
) -> tuple[Path, Path]:
    root.mkdir(parents=True, exist_ok=True)
    pins_path = root / "pins.json"
    pins_path.write_text(
        json.dumps({"core": core_pin, "ui": PIN_B, "harmony": PIN_B}, indent=2) + "\n",
        encoding="utf-8",
    )
    out = root / "out"
    out.mkdir(parents=True, exist_ok=True)
    lib_rel = (
        f"host-jni/lib/libreader_core_jni.{'dylib' if platform_os == 'darwin' else 'so'}"
        if mode == "host"
        else "android-jni/libs/arm64-v8a/libreader_core_jni.so"
    )
    lib_path = out / lib_rel
    lib_path.parent.mkdir(parents=True, exist_ok=True)
    if lib_bytes is not None:
        lib_path.write_bytes(lib_bytes)

    exports_rel = f"jni-exports-{mode}.txt"
    txt_syms = EXPECTED_SYMBOLS if exported_txt_symbols is None else exported_txt_symbols
    (out / exports_rel).write_text("\n".join(txt_syms) + "\n", encoding="utf-8")

    identity_rel = f"core-identity-{mode}.json"
    (out / identity_rel).write_text(
        json.dumps({"schemaVersion": 1, "gitCommit": identity_commit, "gitDirty": git_dirty}, indent=2) + "\n",
        encoding="utf-8",
    )

    inputs_rel = f"core-inputs-{mode}.json"
    (out / inputs_rel).write_text(
        json.dumps(
            {
                "schemaVersion": 1,
                "inputs": ["Cargo.lock"],
                "gitIdentity": {"gitCommit": identity_commit, "gitDirty": git_dirty},
            },
            indent=2,
        ) + "\n",
        encoding="utf-8",
    )

    receipt = {
        "schemaVersion": 1,
        "mode": mode,
        "platformOs": platform_os,
        "coreCommit": identity_commit,
        "libraryRelativePath": lib_rel,
        "librarySha256": sha256_bytes(lib_path.read_bytes()),
        "exportsFile": exports_rel,
        "exportsSha256": sha256_bytes((out / exports_rel).read_bytes()),
        "identityFile": identity_rel,
        "identitySha256": sha256_bytes((out / identity_rel).read_bytes()),
        "inputSnapshotFile": inputs_rel,
        "inputSnapshotSha256": sha256_bytes((out / inputs_rel).read_bytes()),
    }
    (out / f"jni-receipt-{mode}.json").write_text(json.dumps(receipt, indent=2) + "\n", encoding="utf-8")
    return out, pins_path


def write_mock_nm_and_readelf(bin_dir: Path, symbols: list[str]) -> tuple[Path, Path]:
    bin_dir.mkdir(parents=True, exist_ok=True)
    mock_nm = bin_dir / "nm"
    nm_lines = "\n".join(f"0000000000001000 T {sym}" for sym in symbols)
    mock_nm.write_text(
        "#!/usr/bin/env python3\n"
        "import sys\n"
        f"print({nm_lines!r})\n",
        encoding="utf-8",
    )
    mock_nm.chmod(mock_nm.stat().st_mode | stat.S_IXUSR)

    mock_readelf = bin_dir / "llvm-readelf"
    elf_lines = "\n".join(
        f"    {idx + 1}: 0000000000001000     4 FUNC    GLOBAL DEFAULT   10 {sym}"
        for idx, sym in enumerate(symbols)
    )
    mock_readelf.write_text(
        "#!/usr/bin/env python3\n"
        "import sys\n"
        f"print({elf_lines!r})\n",
        encoding="utf-8",
    )
    mock_readelf.chmod(mock_readelf.stat().st_mode | stat.S_IXUSR)
    return mock_nm, mock_readelf


class CheckNativeJniTests(unittest.TestCase):
    def run_check(self, args: list[str], extra_env: dict[str, str] | None = None) -> subprocess.CompletedProcess:
        env = os.environ.copy()
        if extra_env:
            env.update(extra_env)
        return subprocess.run(
            ["python3", str(CHECK_SCRIPT), *args],
            cwd=REPO_ROOT,
            env=env,
            capture_output=True,
            text=True,
            check=False,
        )

    def test_accepts_compiled_28_symbol_host_library(self):
        host_os = platform.system().lower()
        suffix = "dylib" if host_os == "darwin" else "so"
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            out = root / "out"
            lib = out / f"host-jni/lib/libreader_core_jni.{suffix}"
            compile_shared_library(EXPECTED_SYMBOLS, lib)
            out, pins = write_fixture(root, "host", host_os)
            result = self.run_check(["--mode", "host", "--output", str(out), "--pins", str(pins)])
            self.assertEqual(result.returncode, 0, msg=result.stderr + result.stdout)
            self.assertIn("symbols=28", result.stdout)

    def test_accepts_linux_host_so_and_android_so_paths(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            _, mock_readelf = write_mock_nm_and_readelf(root / "bin", EXPECTED_SYMBOLS)

            # Linux host .so path check
            linux_root = root / "linux-case"
            out_linux, pins_linux = write_fixture(
                linux_root, "host", "linux", lib_bytes=b"mock-elf-linux-so"
            )
            linux_res = self.run_check(
                ["--mode", "host", "--os", "linux", "--output", str(out_linux), "--pins", str(pins_linux)],
                extra_env={"PATH": f"{root / 'bin'}:{os.environ['PATH']}"},
            )
            self.assertEqual(linux_res.returncode, 0, msg=linux_res.stderr + linux_res.stdout)
            self.assertIn("host (linux)", linux_res.stdout)

            # Android arm64 .so check
            android_root = root / "android-case"
            out_android, pins_android = write_fixture(
                android_root, "android", "android", lib_bytes=b"mock-elf-android-so"
            )
            android_res = self.run_check(
                ["--mode", "android", "--output", str(out_android), "--pins", str(pins_android)],
                extra_env={"READER_LLVM_READELF": str(mock_readelf)},
            )
            self.assertEqual(android_res.returncode, 0, msg=android_res.stderr + android_res.stdout)
            self.assertIn("android (android)", android_res.stdout)

    def test_rejects_old_27_symbol_library_naming_missing_symbol(self):
        host_os = platform.system().lower()
        suffix = "dylib" if host_os == "darwin" else "so"
        old_27 = [s for s in EXPECTED_SYMBOLS if not s.endswith("nativeCompleteHostRequestBytes")]
        self.assertEqual(len(old_27), 27)
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            out = root / "out"
            lib = out / f"host-jni/lib/libreader_core_jni.{suffix}"
            compile_shared_library(old_27, lib)
            # Even if jni-exports-host.txt claims all 28 symbols, binary inspection must catch the 27-symbol library.
            out, pins = write_fixture(root, "host", host_os, exported_txt_symbols=EXPECTED_SYMBOLS)
            result = self.run_check(["--mode", "host", "--output", str(out), "--pins", str(pins)])
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("nativeCompleteHostRequestBytes", result.stderr + result.stdout)

    def test_rejects_stale_pin_dirty_tampered_binary_and_missing_receipt(self):
        host_os = platform.system().lower()
        suffix = "dylib" if host_os == "darwin" else "so"
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            lib = root / "out" / f"host-jni/lib/libreader_core_jni.{suffix}"
            compile_shared_library(EXPECTED_SYMBOLS, lib)
            lib_bytes = lib.read_bytes()

            # Stale gitCommit != pins["core"]
            stale_root = root / "stale"
            out_stale, pins_stale = write_fixture(
                stale_root, "host", host_os, core_pin=PIN_A, identity_commit=PIN_B, lib_bytes=lib_bytes
            )
            res_stale = self.run_check(["--mode", "host", "--output", str(out_stale), "--pins", str(pins_stale)])
            self.assertNotEqual(res_stale.returncode, 0)
            self.assertIn("gitCommit", res_stale.stderr + res_stale.stdout)

            # gitDirty: true
            dirty_root = root / "dirty"
            out_dirty, pins_dirty = write_fixture(
                dirty_root, "host", host_os, git_dirty=True, lib_bytes=lib_bytes
            )
            res_dirty = self.run_check(["--mode", "host", "--output", str(out_dirty), "--pins", str(pins_dirty)])
            self.assertNotEqual(res_dirty.returncode, 0)
            self.assertIn("gitDirty", res_dirty.stderr + res_dirty.stdout)

            # Tampered binary SHA-256
            tamper_root = root / "tamper"
            out_tamper, pins_tamper = write_fixture(tamper_root, "host", host_os, lib_bytes=lib_bytes)
            tamper_lib = out_tamper / f"host-jni/lib/libreader_core_jni.{suffix}"
            tamper_lib.write_bytes(lib_bytes + b"\x00")
            res_tamper = self.run_check(["--mode", "host", "--output", str(out_tamper), "--pins", str(pins_tamper)])
            self.assertNotEqual(res_tamper.returncode, 0)
            self.assertIn("librarySha256", res_tamper.stderr + res_tamper.stdout)

            # Missing jni-receipt-host.json
            missing_root = root / "missing"
            out_missing, pins_missing = write_fixture(missing_root, "host", host_os, lib_bytes=lib_bytes)
            (out_missing / "jni-receipt-host.json").unlink()
            res_missing = self.run_check(["--mode", "host", "--output", str(out_missing), "--pins", str(pins_missing)])
            self.assertNotEqual(res_missing.returncode, 0)
            self.assertIn("jni-receipt-host.json", res_missing.stderr + res_missing.stdout)

    def test_verify_android_native_jni_rejects_27_symbol_and_stale_receipt(self):
        old_27 = [s for s in EXPECTED_SYMBOLS if not s.endswith("nativeCompleteHostRequestBytes")]
        self.assertEqual(len(old_27), 27)
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            _, mock_readelf_28 = write_mock_nm_and_readelf(root / "bin28", EXPECTED_SYMBOLS)
            _, mock_readelf_27 = write_mock_nm_and_readelf(root / "bin27", old_27)

            # Valid 28-symbol Android artifact passes.
            valid_root = root / "valid"
            out_valid, pins_valid = write_fixture(
                valid_root, "android", "android", lib_bytes=b"mock-elf-android-28"
            )
            with mock.patch.dict(os.environ, {"READER_LLVM_READELF": str(mock_readelf_28)}):
                self.assertEqual(
                    APK_MODULE.verify_android_native_jni(out_valid, pins_valid),
                    b"mock-elf-android-28",
                )

            # 27-symbol Android binary is rejected even when exports txt lists 28 symbols.
            bad27_root = root / "bad27"
            out_27, pins_27 = write_fixture(
                bad27_root,
                "android",
                "android",
                exported_txt_symbols=EXPECTED_SYMBOLS,
                lib_bytes=b"mock-elf-android-27",
            )
            with mock.patch.dict(os.environ, {"READER_LLVM_READELF": str(mock_readelf_27)}):
                with self.assertRaises(subprocess.CalledProcessError) as err_27:
                    APK_MODULE.verify_android_native_jni(out_27, pins_27)
            self.assertNotEqual(err_27.exception.returncode, 0)
            self.assertIn(
                "nativeCompleteHostRequestBytes",
                (err_27.exception.stderr or "") + (err_27.exception.output or ""),
            )

            # Stale-receipt Android artifact (identity/receipt commit != pins.json) is rejected.
            stale_root = root / "stale-receipt"
            out_stale, pins_stale = write_fixture(
                stale_root,
                "android",
                "android",
                core_pin=PIN_A,
                identity_commit=PIN_B,
                lib_bytes=b"mock-elf-android-stale",
            )
            with mock.patch.dict(os.environ, {"READER_LLVM_READELF": str(mock_readelf_28)}):
                with self.assertRaises(subprocess.CalledProcessError) as err_stale:
                    APK_MODULE.verify_android_native_jni(out_stale, pins_stale)
            self.assertNotEqual(err_stale.exception.returncode, 0)
            self.assertIn(
                "gitCommit",
                (err_stale.exception.stderr or "") + (err_stale.exception.output or ""),
            )


if __name__ == "__main__":
    unittest.main()
