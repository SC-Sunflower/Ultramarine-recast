#!/usr/bin/env python3
"""Patch extracted Porting Lib module jars for a chosen Minecraft dependency.

This compatibility patch is intentionally opt-in and should only be used after
validating those modules against the target game version.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import tempfile
import zipfile
from pathlib import Path


def patch_jar(jar: Path, target_minecraft: str, dry_run: bool) -> bool:
    temporary: Path | None = None
    original_hash = hashlib.sha256(jar.read_bytes()).hexdigest()
    try:
        # Fully close the input archive before replacing it (required on Windows).
        with zipfile.ZipFile(jar, "r") as source:
            names = source.namelist()
            if "fabric.mod.json" not in names:
                return False
            metadata = json.loads(source.read("fabric.mod.json").decode("utf-8"))
            dependencies = metadata.setdefault("depends", {})
            if dependencies.get("minecraft") == target_minecraft:
                return False
            dependencies["minecraft"] = target_minecraft
            entries = [(name, source.read(name)) for name in names if not name.endswith("/")]

        if dry_run:
            print(f"would patch {jar.name} -> minecraft={target_minecraft}")
            return True

        fd, temp_name = tempfile.mkstemp(prefix=f".{jar.name}.", suffix=".tmp", dir=jar.parent)
        os.close(fd)
        temporary = Path(temp_name)
        with zipfile.ZipFile(temporary, "w", compression=zipfile.ZIP_DEFLATED) as output:
            for name, payload in entries:
                if name == "fabric.mod.json":
                    payload = (json.dumps(metadata, indent=2, ensure_ascii=False) + "\n").encode("utf-8")
                output.writestr(name, payload)

        with zipfile.ZipFile(temporary, "r") as check:
            json.loads(check.read("fabric.mod.json").decode("utf-8"))
            bad_entry = check.testzip()
            if bad_entry:
                raise zipfile.BadZipFile(f"corrupt entry: {bad_entry}")

        # Guard against changing an archive that another process modified meanwhile.
        if hashlib.sha256(jar.read_bytes()).hexdigest() != original_hash:
            raise RuntimeError(f"{jar} changed during patching; refusing to replace it")
        os.replace(temporary, jar)
        temporary = None
        print(f"patched {jar.name}")
        return True
    finally:
        if temporary is not None:
            temporary.unlink(missing_ok=True)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--libs-dir",
        type=Path,
        default=Path(__file__).resolve().parents[1] / "libs" / "porting-lib",
        help="directory containing extracted module jars",
    )
    parser.add_argument("--minecraft", required=True, help="validated Minecraft dependency value to write (for example 1.20.1)")
    parser.add_argument("--dry-run", action="store_true", help="list changes without writing files")
    args = parser.parse_args()
    if not args.libs_dir.is_dir():
        parser.error(f"module jar directory does not exist: {args.libs_dir}")
    changed = sum(patch_jar(jar, args.minecraft, args.dry_run) for jar in sorted(args.libs_dir.glob("*.jar")))
    print(f"total {'would patch' if args.dry_run else 'patched'}: {changed}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
