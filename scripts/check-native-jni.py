#!/usr/bin/env python3
"""Verify native Reader-Core JNI artifacts against pins.json, receipts, and exported symbols."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import platform
import re
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
JNI_PREFIX = "Java_com_reader_core_NativeCoreBridge_"
EXPECTED_JNI_SYMBOLS = sorted([
    f"{JNI_PREFIX}nativeAbiVersion",
    f"{JNI_PREFIX}nativeAckEvent",
    f"{JNI_PREFIX}nativeAssetBegin",
    f"{JNI_PREFIX}nativeAssetCommit",
    f"{JNI_PREFIX}nativeAssetReadChunk",
    f"{JNI_PREFIX}nativeAssetRelease",
    f"{JNI_PREFIX}nativeAssetWrite",
    f"{JNI_PREFIX}nativeCancel",
    f"{JNI_PREFIX}nativeCompleteHostRequestBytes",
    f"{JNI_PREFIX}nativeCreate",
    f"{JNI_PREFIX}nativeDeliveryCapabilities",
    f"{JNI_PREFIX}nativeDestroy",
    f"{JNI_PREFIX}nativeEnableEventAck",
    f"{JNI_PREFIX}nativeLastError",
    f"{JNI_PREFIX}nativeLibraryBackupIdentity",
    f"{JNI_PREFIX}nativeLibraryExportReadOnly",
    f"{JNI_PREFIX}nativeLibraryLiveDatabaseProof",
    f"{JNI_PREFIX}nativePollEvent",
    f"{JNI_PREFIX}nativeReadEpubEntry",
    f"{JNI_PREFIX}nativeReadPreparedEntry",
    f"{JNI_PREFIX}nativeSend",
    f"{JNI_PREFIX}nativeStorageProbe",
    f"{JNI_PREFIX}nativeTextEncode",
    f"{JNI_PREFIX}pingSmoke",
    f"{JNI_PREFIX}runtimeCancel",
    f"{JNI_PREFIX}runtimeCreate",
    f"{JNI_PREFIX}runtimeDestroy",
    f"{JNI_PREFIX}runtimeSend",
])
RECEIPT_KEYS = (
    "schemaVersion",
    "mode",
    "platformOs",
    "coreCommit",
    "libraryRelativePath",
    "librarySha256",
    "exportsFile",
    "exportsSha256",
    "identityFile",
    "identitySha256",
    "inputSnapshotFile",
    "inputSnapshotSha256",
)


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def load_json_object(path: Path, label: str) -> dict:
    if not path.is_file():
        raise SystemExit(f"Missing {label}: {path}")
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        raise SystemExit(f"Invalid JSON in {label} ({path}): {exc}") from exc
    if not isinstance(data, dict):
        raise SystemExit(f"Expected JSON object in {label}: {path}")
    return data


def resolve_host_os(explicit_os: str | None) -> str:
    detected = (explicit_os or platform.system()).strip().lower()
    if detected not in ("darwin", "linux"):
        raise SystemExit(f"Unsupported host OS for JNI check: {detected!r}")
    return detected


def find_llvm_readelf() -> str:
    override = os.environ.get("READER_LLVM_READELF")
    if override:
        return override
    default_sdk = Path.home() / ("Library/Android/sdk" if platform.system() == "Darwin" else "Android/Sdk")
    sdk = Path(os.environ.get("ANDROID_HOME", default_sdk))
    candidates = sorted((sdk / "ndk/26.3.11579264/toolchains/llvm/prebuilt").glob("*/bin/llvm-readelf"))
    if candidates:
        return str(candidates[0])
    for binary in ("llvm-readelf", "readelf"):
        found = shutil.which(binary)
        if found:
            return found
    raise SystemExit("Missing llvm-readelf/readelf to inspect Android JNI ELF symbols")


def inspect_binary_symbols(mode: str, host_os: str, lib_path: Path) -> list[str]:
    if mode == "host":
        cmd = ["nm", "-gU", str(lib_path)] if host_os == "darwin" else ["nm", "-gD", "--defined-only", str(lib_path)]
        output = subprocess.check_output(cmd, text=True)
        found = set()
        for line in output.splitlines():
            parts = line.strip().split()
            if not parts:
                continue
            sym = parts[-1].split("@", 1)[0]
            if sym.startswith("_"):
                sym = sym[1:]
            if sym.startswith(JNI_PREFIX):
                found.add(sym)
        return sorted(found)

    readelf = find_llvm_readelf()
    output = subprocess.check_output([readelf, "--dyn-syms", "-W", str(lib_path)], text=True)
    found = set()
    for line in output.splitlines():
        parts = line.strip().split()
        if len(parts) < 8:
            continue
        ndx = parts[-2]
        sym = parts[-1].split("@", 1)[0]
        if ndx != "UND" and sym.startswith(JNI_PREFIX):
            found.add(sym)
    return sorted(found)


def assert_exact_symbols(actual: list[str], source_label: str) -> None:
    expected_set = set(EXPECTED_JNI_SYMBOLS)
    actual_set = set(actual)
    missing = sorted(expected_set - actual_set)
    extra = sorted(actual_set - expected_set)
    if missing or extra:
        parts = [f"JNI symbol mismatch in {source_label} (expected {len(EXPECTED_JNI_SYMBOLS)}, found {len(actual_set)}):"]
        if missing:
            parts.append("  missing: " + ", ".join(missing))
        if extra:
            parts.append("  unexpected: " + ", ".join(extra))
        raise SystemExit("\n".join(parts))


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--mode", choices=("host", "android"))
    parser.add_argument("--print-expected", action="store_true")
    parser.add_argument("--output", type=Path, default=None)
    parser.add_argument("--pins", type=Path, default=ROOT / "pins.json")
    parser.add_argument("--os", dest="host_os", choices=("darwin", "linux"), default=None)
    args = parser.parse_args(argv)

    if args.print_expected:
        print("\n".join(EXPECTED_JNI_SYMBOLS))
        return 0
    if not args.mode:
        parser.error("--mode is required unless --print-expected is set")

    mode = args.mode
    host_os = resolve_host_os(args.host_os) if mode == "host" else "android"
    output = args.output or (ROOT / (".build/native-m3-host" if mode == "host" else ".build/native-m3"))
    if not output.is_dir():
        raise SystemExit(f"Missing native JNI output directory: {output}")

    pins = load_json_object(args.pins, "pins.json")
    core_pin = pins.get("core")
    if not isinstance(core_pin, str) or not re.fullmatch(r"[0-9a-f]{40}", core_pin):
        raise SystemExit(f"Invalid 40-char core pin in {args.pins}: {core_pin!r}")

    identity_name = f"core-identity-{mode}.json"
    identity_path = output / identity_name
    identity = load_json_object(identity_path, identity_name)
    if identity.get("gitCommit") != core_pin:
        raise SystemExit(f"{identity_name} gitCommit {identity.get('gitCommit')!r} != pinned core {core_pin!r}")
    if identity.get("gitDirty") is not False:
        raise SystemExit(f"{identity_name} gitDirty must be false, got {identity.get('gitDirty')!r}")

    inputs_name = f"core-inputs-{mode}.json"
    inputs_path = output / inputs_name
    inputs_doc = load_json_object(inputs_path, inputs_name)
    if inputs_doc.get("schemaVersion") != 1:
        raise SystemExit(f"{inputs_name} schemaVersion must be 1, got {inputs_doc.get('schemaVersion')!r}")
    if not isinstance(inputs_doc.get("inputs"), list) or not inputs_doc["inputs"]:
        raise SystemExit(f"{inputs_name} missing non-empty inputs list")
    git_identity = inputs_doc.get("gitIdentity")
    if not isinstance(git_identity, dict) or git_identity.get("gitCommit") != core_pin or git_identity.get("gitDirty") is not False:
        raise SystemExit(f"{inputs_name} gitIdentity mismatch: {git_identity!r} (expected {core_pin!r}, gitDirty=false)")

    exports_name = f"jni-exports-{mode}.txt"
    exports_path = output / exports_name
    if not exports_path.is_file():
        raise SystemExit(f"Missing {exports_name}: {exports_path}")
    exports_lines = [line.strip() for line in exports_path.read_text(encoding="utf-8").splitlines() if line.strip()]
    assert_exact_symbols(sorted(set(exports_lines)), exports_name)

    expected_lib_rel = (
        f"host-jni/lib/libreader_core_jni.{'dylib' if host_os == 'darwin' else 'so'}"
        if mode == "host"
        else "android-jni/libs/arm64-v8a/libreader_core_jni.so"
    )
    receipt_name = f"jni-receipt-{mode}.json"
    receipt_path = output / receipt_name
    receipt = load_json_object(receipt_path, receipt_name)
    missing_keys = [key for key in RECEIPT_KEYS if key not in receipt]
    if missing_keys:
        raise SystemExit(f"{receipt_name} missing keys: {missing_keys}")
    if receipt.get("schemaVersion") != 1:
        raise SystemExit(f"{receipt_name} schemaVersion must be 1, got {receipt.get('schemaVersion')!r}")
    if receipt.get("mode") != mode:
        raise SystemExit(f"{receipt_name} mode {receipt.get('mode')!r} != {mode!r}")
    if receipt.get("platformOs") != host_os:
        raise SystemExit(f"{receipt_name} platformOs {receipt.get('platformOs')!r} != {host_os!r}")
    if receipt.get("coreCommit") != core_pin:
        raise SystemExit(f"{receipt_name} coreCommit {receipt.get('coreCommit')!r} != {core_pin!r}")
    if receipt.get("libraryRelativePath") != expected_lib_rel:
        raise SystemExit(f"{receipt_name} libraryRelativePath {receipt.get('libraryRelativePath')!r} != {expected_lib_rel!r}")
    if receipt.get("exportsFile") != exports_name:
        raise SystemExit(f"{receipt_name} exportsFile {receipt.get('exportsFile')!r} != {exports_name!r}")
    if receipt.get("identityFile") != identity_name:
        raise SystemExit(f"{receipt_name} identityFile {receipt.get('identityFile')!r} != {identity_name!r}")
    if receipt.get("inputSnapshotFile") != inputs_name:
        raise SystemExit(f"{receipt_name} inputSnapshotFile {receipt.get('inputSnapshotFile')!r} != {inputs_name!r}")

    lib_path = output / expected_lib_rel
    if not lib_path.is_file():
        raise SystemExit(f"Missing JNI shared library: {lib_path}")

    for label, path, sha_key in (
        (expected_lib_rel, lib_path, "librarySha256"),
        (exports_name, exports_path, "exportsSha256"),
        (identity_name, identity_path, "identitySha256"),
        (inputs_name, inputs_path, "inputSnapshotSha256"),
    ):
        actual_sha = sha256_file(path)
        if receipt.get(sha_key) != actual_sha:
            raise SystemExit(f"{receipt_name} {sha_key} mismatch for {label}: receipt={receipt.get(sha_key)!r}, actual={actual_sha!r}")

    binary_symbols = inspect_binary_symbols(mode, host_os, lib_path)
    assert_exact_symbols(binary_symbols, str(lib_path))

    print(
        f"Verified {mode} ({host_os}) JNI artifact: core={core_pin[:12]} "
        f"symbols={len(binary_symbols)} sha256={receipt['librarySha256'][:12]}"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
