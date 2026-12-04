#!/usr/bin/env python3
"""Validate Fabric 1.20.6 project metadata, pack formats, components, and references."""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path
from typing import Any


EXPECTED_MOD_ID = "ultramarine"
EXPECTED_MOD_VERSION = "0.7.0.2fixed"
EXPECTED_MINECRAFT_VERSION = "1.20.6"
EXPECTED_JAVA_VERSION = ">=21"
EXPECTED_RESOURCE_PACK_FORMAT = 32
EXPECTED_DATA_PACK_FORMAT = 41
OPTIONAL_INTEGRATIONS = {"jade", "jei", "rei", "roughlyenoughitems"}
FORBIDDEN_DATA_DIRECTORIES = {"recipe", "loot_table", "advancement"}


def _read_json(path: Path, errors: list[str], replacements: dict[str, str] | None = None) -> Any | None:
    try:
        content = path.read_text(encoding="utf-8-sig")
        for key, value in (replacements or {}).items():
            content = content.replace("${" + key + "}", value)
        return json.loads(content)
    except (OSError, UnicodeDecodeError, json.JSONDecodeError) as exc:
        errors.append(f"{path}: invalid JSON: {exc}")
        return None


def _project_properties(project_root: Path) -> dict[str, str]:
    properties_path = project_root / "gradle.properties"
    properties: dict[str, str] = {}
    try:
        for line in properties_path.read_text(encoding="utf-8-sig").splitlines():
            stripped = line.strip()
            if not stripped or stripped.startswith(("#", "!")) or "=" not in stripped:
                continue
            key, value = stripped.split("=", 1)
            properties[key.strip()] = value.strip()
    except OSError:
        pass
    return properties


def _validate_project_metadata(resources: Path, errors: list[str], properties: dict[str, str]) -> None:
    metadata_path = resources / "fabric.mod.json"
    metadata = _read_json(metadata_path, errors, properties)
    if not isinstance(metadata, dict):
        errors.append(f"{metadata_path}: expected a JSON object")
    else:
        if metadata.get("id") != EXPECTED_MOD_ID:
            errors.append(f"{metadata_path}: mod id must be {EXPECTED_MOD_ID}")
        if metadata.get("version") != EXPECTED_MOD_VERSION:
            errors.append(f"{metadata_path}: mod version must be {EXPECTED_MOD_VERSION}")
        depends = metadata.get("depends")
        if not isinstance(depends, dict):
            errors.append(f"{metadata_path}: required dependency map is missing")
        else:
            if depends.get("minecraft") != EXPECTED_MINECRAFT_VERSION:
                errors.append(f"{metadata_path}: Minecraft dependency must be {EXPECTED_MINECRAFT_VERSION}")
            if depends.get("java") != EXPECTED_JAVA_VERSION:
                errors.append(f"{metadata_path}: Java dependency must be {EXPECTED_JAVA_VERSION}")
            required_optional = sorted(OPTIONAL_INTEGRATIONS.intersection(depends))
            if required_optional:
                errors.append(f"{metadata_path}: optional integrations are required: {', '.join(required_optional)}")

    pack_path = resources / "pack.mcmeta"
    pack = _read_json(pack_path, errors)
    if not isinstance(pack, dict) or not isinstance(pack.get("pack"), dict):
        errors.append(f"{pack_path}: pack object is missing")
    elif pack["pack"].get("pack_format") != EXPECTED_RESOURCE_PACK_FORMAT:
        errors.append(f"{pack_path}: resource pack format must be {EXPECTED_RESOURCE_PACK_FORMAT}")


def _validate_json_resources(resources: Path, errors: list[str]) -> int:
    paths = list(resources.rglob("*.json")) + list(resources.rglob("*.mcmeta"))
    for path in paths:
        _read_json(path, errors)
    return len(paths)


def _validate_vanilla_brick_overrides(resources: Path, errors: list[str]) -> None:
    forbidden_paths = (
        resources / "data" / "minecraft" / "recipes" / "brick.json",
        resources / "data" / "minecraft" / "advancements" / "recipes" / "misc" / "brick.json",
    )
    for path in forbidden_paths:
        if path.is_file():
            errors.append(f"{path}: must use the Ultramarine namespaced brick recipe and advancement instead of overriding minecraft:brick")


def _validate_legacy_directories(resources: Path, errors: list[str]) -> None:
    data_root = resources / "data"
    if not data_root.exists():
        return
    for path in data_root.rglob("*"):
        if not path.is_file():
            continue
        relative = path.relative_to(data_root)
        if len(relative.parts) >= 2 and relative.parts[1] in FORBIDDEN_DATA_DIRECTORIES:
            errors.append(f"{path}: Minecraft 1.20.6 requires the plural data directory name")
        if len(relative.parts) >= 3 and relative.parts[1] == "tags" and relative.parts[2] in {"item", "block"}:
            errors.append(f"{path}: Minecraft 1.20.6 tag directory must be plural")
        if any(part.lower() == "neoforge" for part in relative.parts):
            errors.append(f"{path}: NeoForge-only data must be adapted to Fabric or removed")

    legacy_metadata = resources / "META-INF" / "neoforge.mods.toml"
    if legacy_metadata.exists():
        errors.append(f"{legacy_metadata}: NeoForge metadata must not be included in the Fabric project")


def _validate_recipe_result_components(resources: Path, errors: list[str]) -> int:
    recipes_root = resources / "data"
    recipe_files = list(recipes_root.rglob("recipes/*.json"))
    recipe_files.extend(path for path in recipes_root.rglob("*.json") if "recipes" not in path.parts)
    for path in recipe_files:
        recipe = _read_json(path, errors)
        if not isinstance(recipe, dict):
            continue
        recipe_type = recipe.get("type", "")
        if recipe_type in {"minecraft:crafting_shaped", "minecraft:crafting_shapeless", "minecraft:stonecutting", "minecraft:smelting", "minecraft:blasting", "minecraft:smoking", "minecraft:smithing_transform"}:
            result = recipe.get("result")
            if isinstance(result, str):
                errors.append(f"{path}: Minecraft 1.20.6 recipe results must be item-stack objects with an 'id' field")
            elif isinstance(result, dict) and ("item" in result or "tag" in result):
                errors.append(f"{path}: Minecraft 1.20.6 recipe results must use item-stack components with an 'id' field")
        if recipe_type.startswith("ultramarine:") and isinstance(recipe.get("result"), dict):
            result = recipe["result"]
            if "item" in result or "tag" in result:
                errors.append(f"{path}: Minecraft 1.20.6 custom recipe results must use item-stack components with an 'id' field")
    return len(recipe_files)


def _resource_location(value: str, default_namespace: str) -> tuple[str, str]:
    if ":" in value:
        namespace, path = value.split(":", 1)
        return namespace, path
    return default_namespace, value


def _validate_local_model_references(resources: Path, errors: list[str]) -> int:
    models_root = resources / "assets" / EXPECTED_MOD_ID / "models"
    if not models_root.exists():
        errors.append(f"{models_root}: model directory is missing")
        return 0

    model_paths = list(models_root.rglob("*.json"))
    for path in model_paths:
        model = _read_json(path, errors)
        if not isinstance(model, dict):
            continue

        parent = model.get("parent")
        if isinstance(parent, str):
            namespace, model_path = _resource_location(parent, "minecraft")
            if namespace == EXPECTED_MOD_ID and not (models_root / f"{model_path}.json").is_file():
                errors.append(f"{path}: missing Ultramarine parent model {parent}")

        textures = model.get("textures", {})
        if not isinstance(textures, dict):
            continue
        for texture in textures.values():
            if not isinstance(texture, str) or texture.startswith("#"):
                continue
            namespace, texture_path = _resource_location(texture, "minecraft")
            if namespace == EXPECTED_MOD_ID:
                texture_file = resources / "assets" / namespace / "textures" / f"{texture_path}.png"
                if not texture_file.is_file():
                    errors.append(f"{path}: missing Ultramarine texture {texture}")
    return len(model_paths)


def validate_project(project_root: Path) -> list[str]:
    """Return validation errors for one project root; an empty list means success."""
    root = project_root.resolve()
    resources = root / "src" / "main" / "resources"
    if not resources.is_dir():
        return [f"{resources}: resource directory does not exist"]

    errors: list[str] = []
    properties = _project_properties(root)
    _validate_project_metadata(resources, errors, properties)
    _validate_json_resources(resources, errors)
    _validate_legacy_directories(resources, errors)
    _validate_recipe_result_components(resources, errors)
    _validate_vanilla_brick_overrides(resources, errors)
    _validate_local_model_references(resources, errors)
    return errors


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--project-dir",
        type=Path,
        default=Path(__file__).resolve().parents[1],
        help="project root to validate (defaults to this script's repository)",
    )
    args = parser.parse_args(argv)

    errors = validate_project(args.project_dir)
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1

    print(f"Validated Fabric source resources under {args.project_dir.resolve()}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
