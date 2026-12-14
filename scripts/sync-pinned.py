#!/usr/bin/env python3
"""Project exact files from pinned Git objects and verify every byte."""

import argparse
import hashlib
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]
WORKSPACE = next(
    (
        parent
        for parent in ROOT.parents
        if all((parent / name).is_dir() for name in ('Reader-Core', 'Reader-UI'))
    ),
    ROOT.parents[0],
)
MAIN = Path('app/src/main')
KOTLIN = MAIN / 'kotlin/io/reader/rebuild'


def git(repo, *args):
    return subprocess.check_output(['git', '-C', str(WORKSPACE / repo), *args])


def sha(data):
    return hashlib.sha256(data).hexdigest()


def is_ancestor(repo, ancestor, descendant):
    result = subprocess.run(
        ['git', '-C', str(WORKSPACE / repo), 'merge-base', '--is-ancestor', ancestor, descendant],
        check=False,
    )
    return result.returncode == 0


def verify_asset_completeness(output_paths):
    for folder in ('reader_ebook_runtime', 'reader_design'):
        asset_path = MAIN / 'assets' / folder
        actual_resources = {str(path.relative_to(ROOT)) for path in (ROOT / asset_path).glob('**/*') if path.is_file()}
        expected_resources = {p for p in output_paths if p.startswith(str(asset_path) + '/')}
        if actual_resources != expected_resources:
            raise SystemExit(f'Asset inventory drift under {asset_path}: actual={sorted(actual_resources)} expected={sorted(expected_resources)}')


def check_manifest(pins):
    manifest_path = ROOT / 'pinned-inputs.sha256.json'
    metadata = json.loads(manifest_path.read_bytes())
    if metadata.get('pins') != pins:
        raise SystemExit(f'pins.json {pins} does not match pinned-inputs.sha256.json {metadata.get("pins")}')
    for key in ('core', 'ui', 'harmony'):
        value = pins.get(key)
        if not isinstance(value, str) or len(value) != 40 or any(ch not in '0123456789abcdef' for ch in value):
            raise SystemExit(f'Invalid 40-char pin for {key}: {value!r}')
    if metadata.get('manifestDrift') != []:
        raise SystemExit(f'Recorded manifestDrift is non-empty: {metadata.get("manifestDrift")}')
    outputs = metadata.get('outputs')
    if not isinstance(outputs, dict) or not outputs:
        raise SystemExit('Missing outputs table in pinned-inputs.sha256.json')
    mismatches = []
    for target, entry in outputs.items():
        absolute = ROOT / target
        expected_sha = entry.get('sha256') if isinstance(entry, dict) else None
        if not absolute.is_file() or not expected_sha or sha(absolute.read_bytes()) != expected_sha:
            mismatches.append(target)
    if mismatches:
        raise SystemExit('Pinned output drift: ' + ', '.join(mismatches))
    verify_asset_completeness(outputs.keys())
    print(f'{len(outputs)} pinned output hashes verified against local manifest (cross-repo Git object check NOT_RUN)')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument('--write', action='store_true')
    mode.add_argument('--check', action='store_true')
    mode.add_argument('--check-manifest', action='store_true')
    args = parser.parse_args()
    pins = json.loads((ROOT / 'pins.json').read_bytes())
    if args.check_manifest:
        check_manifest(pins)
        return
    sources = dict(core='Reader-Core', ui='Reader-UI', harmony='Reader-for-HarmonyOS')

    def blob(which, path):
        return git(sources[which], 'show', f'{pins[which]}:{path}')

    manifest_path = 'reader_ebook_runtime/manifest.json'
    manifest_bytes = blob('ui', manifest_path)
    manifest = json.loads(manifest_bytes)
    if 'harmonyCommit' in manifest:
        assert is_ancestor('Reader-for-HarmonyOS', manifest['harmonyCommit'], pins['harmony']), (
            'UI runtime Harmony binding is not an ancestor of the pinned Harmony commit'
        )
    harmony_dependency_path = 'scripts/core-dependency.json'
    harmony_dependency = blob('harmony', harmony_dependency_path)
    harmony_paired_core = json.loads(harmony_dependency)['coreCommit']
    assert is_ancestor('Reader-Core', harmony_paired_core, pins['core']), (
        'Harmony paired Core is not an ancestor of the pinned Core commit'
    )
    source_paths = dict(core={}, ui={})
    core_map = source_paths['core']
    for name in (
        'ReaderProtocolCommandParams',
        'ReaderProtocolM1',
        'ReaderProtocolM2',
        'ReaderProtocolM2Models',
        'ReaderProtocolM3',
        'ReaderProtocolM4',
        'ReaderProtocolModels',
    ):
        core_map[f'bindings/android/generated/{name}.kt'] = KOTLIN / f'core/generated/{name}.kt'
    for path in git('Reader-Core', 'ls-tree', '-r', '--name-only', pins['core'],
                    'bindings/android/src/main/java', 'bindings/android/src/main/kotlin').decode().splitlines():
        if path.rsplit('/', 1)[-1] == 'ReaderEventListener.kt':
            continue  # Direct callbacks are not the queue ABI used by this client.
        core_map[path] = MAIN / Path(path).relative_to('bindings/android/src/main')
    for name in ('local-reading.txt', 'reading-lifecycle.json', 'scalar-selection.json'):
        core_map[f'protocol/fixtures/m1/{name}'] = Path(f'app/src/test/resources/m1/{name}')
    ui_map = source_paths['ui']
    for name in ('ReaderThemeTokens', 'ReaderDesignMetrics', 'ReaderIconRegistry'):
        ui_map[f'theme/generated/android/{name}.kt'] = KOTLIN / f'design/generated/{name}.kt'
    icon_paths = sorted(path for path in manifest['designInputs'] if path.startswith('theme/icons/'))
    assert len(icon_paths) == 26
    for path in icon_paths:
        ui_map[path] = MAIN / 'assets/reader_design/icons' / Path(path).name
    for name in ('NotoSansSC-VF.otf', 'NotoSerifSC-Regular.ttf', 'OFL.txt'):
        ui_map[f'fonts/{name}'] = MAIN / 'assets/reader_design/fonts' / name
    for path in manifest['productionResources']:
        ui_map[path] = MAIN / 'assets' / path
    for path in manifest['testResources']:
        ui_map[path] = Path('app/src/androidTest/assets/fixtures') / Path(path).name
    assert len(manifest['productionResources']) == 3

    inputs = {harmony_dependency_path: sha(harmony_dependency), manifest_path: sha(manifest_bytes)}
    for path in ('reader-command', 'reader-event', 'reader-runtime-config'):
        name = f'protocol/{path}.schema.json'
        inputs[name] = sha(blob('core', name))
    manifest_drift = []
    for path, expected in {**manifest['designInputs'], **manifest['toolInputs']}.items():
        actual = sha(blob('ui', path))
        if actual != expected:
            manifest_drift.append({'path': path, 'declared': expected, 'actual': actual})
        inputs[path] = actual
    for path, expected in {**manifest['productionResources'], **manifest['testResources'],
                           **manifest['generatedDesign']}.items():
        actual = sha(blob('ui', path))
        if actual != expected:
            manifest_drift.append({'path': path, 'declared': expected, 'actual': actual})
    outputs = {}
    mismatches = []

    def update(target, data):
        absolute = ROOT / target
        if args.write:
            absolute.parent.mkdir(exist_ok=True, parents=True)
            absolute.write_bytes(data)
        if not absolute.is_file() or absolute.read_bytes() != data:
            mismatches.append(str(target))

    for source, entries in source_paths.items():
        for path, target in entries.items():
            data = blob(source, path)
            digest = sha(data)
            outputs[str(target)] = {'source': f'{source}:{path}', 'sha256': digest}
            update(target, data)
    storage_fixture = 'crates/reader-storage/tests/fixtures/library47-schema.sql'
    storage_bytes = blob('core', storage_fixture)
    lines = storage_bytes.splitlines(keepends=True)
    assert 800 < len(lines) <= 1600
    inputs[storage_fixture] = sha(storage_bytes)
    for number, start in enumerate(range(0, len(lines), 800), 1):
        target = Path(f'app/src/test/resources/m1/library47-schema.{number}.sql')
        data = b''.join(lines[start:start + 800])
        outputs[str(target)] = {'source': f'core:{storage_fixture}[part {number}]', 'sha256': sha(data)}
        update(target, data)
    verify_asset_completeness(outputs.keys())
    metadata = {'pins': pins, 'harmonyPairedCore': harmony_paired_core,
                'uiRuntimeHarmonyCommit': manifest.get('harmonyCommit'),
                'manifestDrift': manifest_drift,
                'inputs': inputs, 'outputs': outputs}
    update(Path('pinned-inputs.sha256.json'), (json.dumps(metadata, sort_keys=True, indent=2) + '\n').encode())
    if mismatches:
        raise SystemExit('Pinned output drift: ' + ', '.join(mismatches))
    print(f'{len(inputs)} input hashes and {len(outputs)} pinned output hashes verified, 0 drift')


if __name__ == '__main__':
    main()
