#!/usr/bin/env python3
"""Validate the release contract for the Fabric 1.20.6 artifact."""

from __future__ import annotations

import argparse
import json
import re
import sys
import zipfile
from pathlib import Path
from typing import Any

EXPECTED_MOD_ID = "ultramarine"
EXPECTED_MOD_VERSION = "0.7.0.2fixed"
EXPECTED_MINECRAFT_VERSION = "1.20.6"
OPTIONAL_INTEGRATION_IDS = {"jade", "jei", "rei", "roughlyenoughitems", "roughly_enough_items"}
OPTIONAL_JAR_PARTS = ("jade", "jei", "rei", "roughlyenoughitems", "roughly_enough_items")
REQUIRED_NOTICES = {
    "license": {"license", "license_ultramarine"},
    "upstream license": {"license-upstream", "license-upstream_ultramarine"},
    "notice.md": {"notice.md"},
    "third_party_notices.md": {"third_party_notices.md"},
    "mixinextras license": {"mixinextras-license.txt"},
}
ALLOWED_LICENSE_FILES = {"licenses/MIXINEXTRAS-LICENSE.txt"}


def _read_metadata(archive: zipfile.ZipFile) -> dict[str, Any] | None:
    try:
        metadata = json.loads(archive.read("fabric.mod.json"))
    except (KeyError, OSError, RuntimeError, UnicodeDecodeError, json.JSONDecodeError):
        return None
    return metadata if isinstance(metadata, dict) else None


def _check_metadata(metadata: dict[str, Any], errors: list[str]) -> None:
    if metadata.get("id") != EXPECTED_MOD_ID:
        errors.append(f"fabric.mod.json id must be {EXPECTED_MOD_ID!r}")
    if metadata.get("version") != EXPECTED_MOD_VERSION:
        errors.append(f"fabric.mod.json version must be {EXPECTED_MOD_VERSION!r}")

    dependencies = metadata.get("depends", {})
    if not isinstance(dependencies, dict):
        errors.append("fabric.mod.json 'depends' must be an object")
        return

    minecraft = str(dependencies.get("minecraft", "")).strip()
    if minecraft not in {EXPECTED_MINECRAFT_VERSION, f"={EXPECTED_MINECRAFT_VERSION}"}:
        errors.append(f"fabric.mod.json must require Minecraft {EXPECTED_MINECRAFT_VERSION}")
    if re.fullmatch(r">=\s*21(?:\.0+)?", str(dependencies.get("java", "")).strip()) is None:
        errors.append("fabric.mod.json must require Java >=21")

    required = {str(key).lower() for key in dependencies}
    for integration in OPTIONAL_INTEGRATION_IDS & required:
        errors.append(f"optional integration {integration!r} must not be a required dependency")


def _check_class_versions(archive: zipfile.ZipFile, errors: list[str]) -> None:
    for name in archive.namelist():
        if not name.endswith(".class"):
            continue
        try:
            header = archive.read(name)[:8]
        except (OSError, RuntimeError, zipfile.BadZipFile) as exc:
            errors.append(f"could not read class file {name}: {exc}")
            continue
        if len(header) < 8 or header[:4] != b"\xca\xfe\xba\xbe":
            errors.append(f"invalid Java class file: {name}")
        elif int.from_bytes(header[6:8], "big") > 65:
            errors.append(f"class file exceeds Java 21 bytecode: {name}")


def _check_notices(archive: zipfile.ZipFile, errors: list[str]) -> None:
    names = archive.namelist()
    basenames = {Path(name).name.lower() for name in names}
    for label, accepted in REQUIRED_NOTICES.items():
        if not basenames & accepted:
            errors.append(f"release jar is missing required {label} file")
    for name in names:
        if name.lower().startswith("licenses/") and not name.endswith("/"):
            if name not in ALLOWED_LICENSE_FILES:
                errors.append(f"release jar contains unexpected license file {name}")


def _check_mixin_refmaps(archive: zipfile.ZipFile, metadata: dict[str, Any], errors: list[str]) -> None:
    declarations = metadata.get("mixins", [])
    if not isinstance(declarations, list):
        return

    names = set(archive.namelist())
    for declaration in declarations:
        config_name = declaration if isinstance(declaration, str) else (
            declaration.get("config") if isinstance(declaration, dict) else None
        )
        if not isinstance(config_name, str) or config_name not in names:
            continue
        try:
            config = json.loads(archive.read(config_name))
        except (OSError, RuntimeError, UnicodeDecodeError, json.JSONDecodeError, zipfile.BadZipFile) as exc:
            errors.append(f"could not read mixin config {config_name}: {exc}")
            continue
        refmap = config.get("refmap") if isinstance(config, dict) else None
        if isinstance(refmap, str) and refmap not in names:
            errors.append(f"mixin config {config_name} references missing refmap {refmap}")


def validate_jar(jar_path: str | Path) -> list[str]:
    path = Path(jar_path)
    if not path.is_file():
        return [f"jar does not exist or is not a file: {path}"]
    try:
        with zipfile.ZipFile(path) as archive:
            corrupt = archive.testzip()
            if corrupt is not None:
                return [f"outer jar has a corrupt archive entry: {corrupt}"]
            metadata = _read_metadata(archive)
            if metadata is None:
                return ["outer jar is missing a valid fabric.mod.json"]
            errors: list[str] = []
            for entry in ("data/minecraft/recipes/white_candle.json",
                          "data/minecraft/advancements/recipes/decorations/white_candle.json"):
                if entry in archive.namelist():
                    errors.append(f"JAR overrides vanilla minecraft:white_candle: {entry}")
            _check_metadata(metadata, errors)
            _check_notices(archive, errors)
            _check_mixin_refmaps(archive, metadata, errors)
            _check_class_versions(archive, errors)
            entries = archive.namelist()
            for entry in entries:
                lower = entry.lower()
                if lower.startswith("meta-inf/jars/") and lower.endswith(".jar") and "porting_lib" in lower:
                    errors.append(f"Porting Lib is not supported for the 1.20.6 project: {entry}")
                if lower.endswith(".jar") and any(part in Path(entry).name.lower() for part in OPTIONAL_JAR_PARTS):
                    errors.append(f"optional integration jar must not be embedded: {entry}")
            return errors
    except (OSError, RuntimeError, zipfile.BadZipFile) as exc:
        return [f"jar is not a readable zip archive: {exc}"]


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--jar", required=True, type=Path, help="Fabric release jar to validate")
    args = parser.parse_args(argv)
    errors = validate_jar(args.jar)
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(f"Validated {args.jar}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
