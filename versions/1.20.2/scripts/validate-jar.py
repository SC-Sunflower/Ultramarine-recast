#!/usr/bin/env python3
"""Validate the release contract for the Fabric 1.20.2 artifact."""

from __future__ import annotations

import argparse
import io
import json
import re
import sys
import zipfile
from pathlib import Path
from typing import Any


EXPECTED_MOD_ID = "ultramarine"
EXPECTED_MOD_VERSION = "0.7.0.2fixed"
EXPECTED_MINECRAFT_VERSION = "1.20.2"
EXPECTED_PORTING_LIB_VERSION = ""
OPTIONAL_INTEGRATION_IDS = {
    "jade",
    "jei",
    "rei",
    "roughlyenoughitems",
    "roughly_enough_items",
}
OPTIONAL_JAR_NAME_PARTS = (
    "roughlyenoughitems",
    "roughly_enough_items",
)
REQUIRED_NOTICES = {
    "license": ("license", "license_ultramarine"),
    "upstream license": ("license-upstream", "license-upstream_ultramarine"),
    "notice.md": ("notice.md",),
    "third_party_notices.md": ("third_party_notices.md",),
    "mixinextras license": ("mixinextras-license.txt",),
}
ALLOWED_LICENSE_FILES = {"licenses/MIXINEXTRAS-LICENSE.txt"}
MAX_NESTED_JAR_DEPTH = 8


def _read_mod_metadata(archive: zipfile.ZipFile, source: str, errors: list[str]) -> dict[str, Any] | None:
    try:
        raw_metadata = archive.read("fabric.mod.json")
    except KeyError:
        return None
    except (OSError, RuntimeError, zipfile.BadZipFile) as exc:
        errors.append(f"{source}: could not read fabric.mod.json: {exc}")
        return None

    try:
        metadata = json.loads(raw_metadata)
    except (UnicodeDecodeError, json.JSONDecodeError) as exc:
        errors.append(f"{source}: fabric.mod.json is invalid JSON: {exc}")
        return None

    if not isinstance(metadata, dict):
        errors.append(f"{source}: fabric.mod.json must contain a JSON object")
        return None
    return metadata


def _validate_nested_jar_references(
    archive: zipfile.ZipFile,
    metadata: dict[str, Any],
    source: str,
    errors: list[str],
) -> None:
    references = metadata.get("jars", [])
    if not isinstance(references, list):
        errors.append(f"{source}: fabric.mod.json 'jars' must be an array")
        return

    names = set(archive.namelist())
    for reference in references:
        if not isinstance(reference, dict) or not isinstance(reference.get("file"), str):
            errors.append(f"{source}: every nested jar reference must contain a string 'file'")
            continue
        nested_path = reference["file"]
        if nested_path not in names:
            errors.append(f"{source}: referenced nested jar is missing: {nested_path}")


def _validate_mixin_refmaps(
    archive: zipfile.ZipFile,
    metadata: dict[str, Any],
    source: str,
    errors: list[str],
) -> None:
    declarations = metadata.get("mixins", [])
    if not isinstance(declarations, list):
        return

    archive_names = set(archive.namelist())
    for declaration in declarations:
        config_path = declaration if isinstance(declaration, str) else (
            declaration.get("config") if isinstance(declaration, dict) else None
        )
        if not isinstance(config_path, str) or config_path not in archive_names:
            continue
        try:
            config = json.loads(archive.read(config_path))
        except (UnicodeDecodeError, json.JSONDecodeError, OSError, RuntimeError, zipfile.BadZipFile) as exc:
            errors.append(f"{source}: could not read mixin config {config_path}: {exc}")
            continue

        refmap = config.get("refmap") if isinstance(config, dict) else None
        if isinstance(refmap, str) and refmap not in archive_names:
            errors.append(f"{source}: mixin config {config_path} references missing refmap {refmap}")


def _walk_archive(
    content: bytes,
    source: str,
    errors: list[str],
    records: list[tuple[str, dict[str, Any]]],
    porting_lib_module_counts: list[int],
    depth: int = 0,
) -> None:
    if depth > MAX_NESTED_JAR_DEPTH:
        errors.append(f"{source}: nested jar depth exceeds {MAX_NESTED_JAR_DEPTH}")
        return

    try:
        archive = zipfile.ZipFile(io.BytesIO(content))
    except (OSError, zipfile.BadZipFile) as exc:
        errors.append(f"{source}: invalid jar/zip archive: {exc}")
        return

    with archive:
        try:
            corrupt_entry = archive.testzip()
        except (OSError, RuntimeError, zipfile.BadZipFile) as exc:
            errors.append(f"{source}: archive integrity check failed: {exc}")
            return
        if corrupt_entry is not None:
            errors.append(f"{source}: corrupt archive entry: {corrupt_entry}")
            return

        metadata = _read_mod_metadata(archive, source, errors)
        if metadata is not None:
            records.append((source, metadata))
            _validate_nested_jar_references(archive, metadata, source, errors)
            _validate_mixin_refmaps(archive, metadata, source, errors)
            mod_id = str(metadata.get("id", "")).lower()
            if depth > 0 and mod_id in OPTIONAL_INTEGRATION_IDS:
                errors.append(f"{source}: optional integration mod must not be embedded: {mod_id}")

        jar_entries = [name for name in archive.namelist() if name.lower().endswith(".jar")]
        for nested_path in jar_entries:
            nested_basename = Path(nested_path).stem.lower()
            if nested_basename in {"jei", "jade", "rei"} or any(
                nested_basename.startswith(f"{prefix}-") or nested_basename.startswith(f"{prefix}_")
                for prefix in ("jei", "jade", "rei")
            ) or any(part in nested_basename for part in OPTIONAL_JAR_NAME_PARTS):
                errors.append(f"{source}: optional integration jar must not be embedded: {nested_path}")
            try:
                nested_content = archive.read(nested_path)
            except (OSError, RuntimeError, zipfile.BadZipFile) as exc:
                errors.append(f"{source}: could not read nested jar {nested_path}: {exc}")
                continue
            _walk_archive(
                nested_content,
                f"{source}!/{nested_path}",
                errors,
                records,
                porting_lib_module_counts,
                depth + 1,
            )


def _check_metadata(metadata: dict[str, Any], errors: list[str]) -> None:
    if metadata.get("id") != EXPECTED_MOD_ID:
        errors.append(f"fabric.mod.json id must be {EXPECTED_MOD_ID!r}")
    if metadata.get("version") != EXPECTED_MOD_VERSION:
        errors.append(f"fabric.mod.json version must be {EXPECTED_MOD_VERSION!r}")

    dependencies = metadata.get("depends", {})
    if not isinstance(dependencies, dict):
        errors.append("fabric.mod.json 'depends' must be an object")
        return

    minecraft_version = str(dependencies.get("minecraft", "")).strip()
    if minecraft_version not in {EXPECTED_MINECRAFT_VERSION, f"={EXPECTED_MINECRAFT_VERSION}"}:
        errors.append(f"fabric.mod.json must require Minecraft {EXPECTED_MINECRAFT_VERSION}")

    java_version = str(dependencies.get("java", "")).strip()
    if re.fullmatch(r">=\s*17(?:\.0+)?", java_version) is None:
        errors.append("fabric.mod.json must require Java >=17")

    required_dependency_ids = {str(key).lower() for key in dependencies}
    for integration_id in OPTIONAL_INTEGRATION_IDS:
        if integration_id in required_dependency_ids:
            errors.append(f"optional integration {integration_id!r} must not be a required dependency")


def _check_porting_lib(
    records: list[tuple[str, dict[str, Any]]],
    directly_embedded: bool,
    errors: list[str],
) -> None:
    porting_lib_metadata = [
        (source, metadata)
        for source, metadata in records
        if str(metadata.get("id", "")).lower() == "porting_lib"
    ]
    if not EXPECTED_PORTING_LIB_VERSION:
        if directly_embedded or porting_lib_metadata:
            errors.append("release jar must not embed Porting Lib")
        return

    if not porting_lib_metadata:
        errors.append("release jar must embed Porting Lib as a nested Fabric jar")
        return

    if not directly_embedded:
        errors.append("release jar must list the Porting Lib aggregate in its top-level 'jars' metadata")
    if not any(metadata.get("version") == EXPECTED_PORTING_LIB_VERSION for _, metadata in porting_lib_metadata):
        errors.append(f"embedded Porting Lib version must be {EXPECTED_PORTING_LIB_VERSION!r}")

def _directly_embeds_porting_lib(
    archive: zipfile.ZipFile,
    metadata: dict[str, Any],
) -> bool:
    references = metadata.get("jars", [])
    if not isinstance(references, list):
        return False

    for reference in references:
        if not isinstance(reference, dict) or not isinstance(reference.get("file"), str):
            continue
        try:
            nested_content = archive.read(reference["file"])
            with zipfile.ZipFile(io.BytesIO(nested_content)) as nested_archive:
                nested_metadata = _read_mod_metadata(nested_archive, reference["file"], [])
        except (KeyError, OSError, RuntimeError, zipfile.BadZipFile):
            continue
        if nested_metadata and str(nested_metadata.get("id", "")).lower() == "porting_lib":
            return True
    return False


def _check_required_notices(archive: zipfile.ZipFile, errors: list[str]) -> None:
    basenames = {Path(name).name.lower() for name in archive.namelist()}
    for label, accepted_names in REQUIRED_NOTICES.items():
        if not basenames.intersection(accepted_names):
            errors.append(f"release jar is missing required {label} file")
    for name in archive.namelist():
        if name.lower().startswith("licenses/") and not name.endswith("/"):
            if name not in ALLOWED_LICENSE_FILES:
                errors.append(f"release jar contains unexpected license file {name}")


def validate_jar(jar_path: str | Path) -> list[str]:
    """Return all detected release-contract violations for *jar_path*."""
    path = Path(jar_path)
    if not path.is_file():
        return [f"jar does not exist or is not a file: {path}"]

    try:
        with zipfile.ZipFile(path) as outer_archive:
            corrupt_entry = outer_archive.testzip()
            if corrupt_entry is not None:
                return [f"outer jar has a corrupt archive entry: {corrupt_entry}"]
            metadata = _read_mod_metadata(outer_archive, str(path), [])
            if metadata is None:
                return ["outer jar is missing a valid fabric.mod.json"]
            errors: list[str] = []
            for entry in ("data/minecraft/recipes/white_candle.json",
                          "data/minecraft/advancements/recipes/decorations/white_candle.json"):
                if entry in outer_archive.namelist():
                    errors.append(f"JAR overrides vanilla minecraft:white_candle: {entry}")
            _check_required_notices(outer_archive, errors)
            _check_metadata(metadata, errors)
            directly_embeds_porting_lib = _directly_embeds_porting_lib(outer_archive, metadata)
            records: list[tuple[str, dict[str, Any]]] = []
            porting_lib_module_counts: list[int] = []
            _walk_archive(path.read_bytes(), str(path), errors, records, porting_lib_module_counts)
            _check_porting_lib(records, directly_embeds_porting_lib, errors)
            if EXPECTED_PORTING_LIB_VERSION and not any(count > 0 for count in porting_lib_module_counts):
                errors.append("embedded Porting Lib must contain nested module jars")
            return errors
    except (OSError, RuntimeError, zipfile.BadZipFile) as exc:
        return [f"jar is not a readable zip archive: {exc}"]


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--jar", required=True, type=Path, help="Fabric release jar to validate")
    arguments = parser.parse_args(argv)

    errors = validate_jar(arguments.jar)
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1

    print(f"Validated {arguments.jar}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())




