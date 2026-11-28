#!/usr/bin/env python3
"""Validate and optionally collect exact-target distribution archives."""
from __future__ import annotations
import argparse
import hashlib
import json
import shutil
import sys
import zipfile
from pathlib import Path

from importlib.util import spec_from_file_location, module_from_spec
ROOT = Path(__file__).resolve().parents[1]
spec = spec_from_file_location('release_validator', ROOT / 'scripts/validate-release.py')
release_validator = module_from_spec(spec)
spec.loader.exec_module(release_validator)


def validate(target):
    project = ROOT / target['project']
    version = json.loads((ROOT / 'versions/targets.json').read_text(encoding='utf8'))['modVersion']
    base = f"ultramarine-recast-fabric-{target['minecraft']}-{version}"
    binary = project / 'build/libs' / (base + '.jar')
    sources = project / 'build/libs' / (base + '-sources.jar')
    notices = ['NOTICE.md', 'CREDITS.md', 'THIRD_PARTY_NOTICES.md']
    for path in [binary, sources]:
        if not path.is_file():
            raise ValueError(f'Missing exact-target output: {path}')
        with zipfile.ZipFile(path) as archive:
            names = archive.namelist()
            if len(names) != len(set(names)) or len(names) != len({n.casefold() for n in names}):
                raise ValueError(f'Duplicate/case-colliding archive entries: {path.name}')
            if not all(release_validator.safe_name(n) for n in names) or archive.testzip() is not None:
                raise ValueError(f'Unsafe path or CRC failure: {path.name}')
            for source in ['LICENSE', 'LICENSE-UPSTREAM']:
                if archive.read(source + '_ultramarine') != (ROOT / source).read_bytes():
                    raise ValueError(f'License mismatch: {path.name} / {source}')
            for notice in notices:
                if archive.read(notice) != (ROOT / notice).read_bytes():
                    raise ValueError(f'Notice mismatch: {path.name} / {notice}')
            for license_file in (ROOT / 'licenses').glob('*'):
                if archive.read('licenses/' + license_file.name) != license_file.read_bytes():
                    raise ValueError(f'Third-party license mismatch: {path.name}')
            if path == sources:
                if not any(n.endswith('/Ultramarine.java') for n in names):
                    raise ValueError('Sources archive lacks application source')
                continue
            release_validator.validate_archive(archive, path.name)
            metadata = json.loads(archive.read('fabric.mod.json'))
            if metadata['id'] != 'ultramarine' or metadata['version'] != version:
                raise ValueError('Application id/version mismatch')
            if metadata['depends']['minecraft'] != target['minecraft']:
                raise ValueError('Target metadata mismatch')
            for kind, entries in metadata.get('entrypoints', {}).items():
                for entry in entries:
                    name = entry if isinstance(entry, str) else entry['value']
                    cls = name.split('::')[0].replace('.', '/') + '.class'
                    if not archive.read(cls).startswith(b'\xca\xfe\xba\xbe'):
                        raise ValueError(f'Bad entrypoint: {cls}')
            for mixin in metadata.get('mixins', []):
                config = json.loads(archive.read(mixin if isinstance(mixin, str) else mixin['config']))
                for kind in ['mixins', 'client', 'server']:
                    for name in config.get(kind, []):
                        cls = (config['package'] + '.' + name).replace('.', '/') + '.class'
                        if not archive.read(cls).startswith(b'\xca\xfe\xba\xbe'):
                            raise ValueError(f'Bad mixin class: {cls}')
                if config.get('refmap'):
                    json.loads(archive.read(config['refmap']))
            aw = archive.read(metadata['accessWidener']).decode().splitlines()[0].split()
            expected_namespace = 'official' if target['minecraft'].startswith('26.') else 'intermediary'
            if aw != ['accessWidener', 'v2', expected_namespace]:
                raise ValueError('Incorrect production Access Widener namespace')
            if any('RuntimeChecks' in n or n.endswith('/RegressionChecks.class') or n.endswith('/ModernRegressionChecks.class') for n in names):
                raise ValueError('Test harness found in distribution binary')
    if target['minecraft'] == '1.20.1':
        release_validator.validate_release(binary, ROOT, require_receipt=True)
    return [binary, sources]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--target', action='append', help='Exact target; default validates the entire matrix')
    parser.add_argument('--collect', type=Path, help='Copy validated main and source JARs after every selected target passes')
    args = parser.parse_args()
    matrix = json.loads((ROOT / 'versions/targets.json').read_text(encoding='utf8'))
    targets = matrix['targets']
    if args.target:
        unknown = set(args.target) - {t['minecraft'] for t in targets}
        if unknown:
            parser.error('Unknown targets: ' + ', '.join(sorted(unknown)))
        targets = [t for t in targets if t['minecraft'] in args.target]
    artifacts = []
    errors = []
    for target in targets:
        try:
            paths = validate(target)
            artifacts.extend(paths)
            print(f"PASS: {target['minecraft']} exact main/source archives, classes, resources, licenses and ZIP integrity")
        except (OSError, ValueError, KeyError, TypeError, zipfile.BadZipFile, release_validator.ReleaseError) as exc:
            errors.append(f"{target['minecraft']}: {exc}")
    if errors:
        print('\n'.join('FAIL: ' + e for e in errors), file=sys.stderr)
        return 1
    if args.collect:
        destination = args.collect.resolve()
        destination.mkdir(parents=True, exist_ok=True)
        rows = []
        for path in artifacts:
            copied = destination / path.name
            temporary = destination / ('.' + path.name + '.tmp')
            shutil.copyfile(path, temporary)
            digest = hashlib.sha256(path.read_bytes()).hexdigest()
            if hashlib.sha256(temporary.read_bytes()).hexdigest() != digest:
                temporary.unlink()
                raise ValueError('Copy verification failed')
            temporary.replace(copied)
            rows.append(digest + '  ' + path.name)
        (destination / 'SHA256SUMS.txt').write_text('\n'.join(rows) + '\n', encoding='utf8')
    print('This check does not establish game, multiplayer or platform approval.')
    return 0

if __name__ == '__main__':
    raise SystemExit(main())
