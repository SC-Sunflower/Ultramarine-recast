#!/usr/bin/env python3
"""Validate the source resource tree for the Fabric 1.21.10 port."""

import argparse
import json
import re
import sys
from pathlib import Path


EXPECTED_MC = "1.21.10"
EXPECTED_MOD_VERSION = "0.7.0.2fixed"
EXPECTED_PACK_FORMAT = 69
EXPECTED_DATA_PACK_FORMAT = 88
EXPECTED_MODEL_FORMAT = (1, 21, 10)
RESOURCE_ROOTS = (Path("src/main/resources"),)
PLURAL_DATA_DIRS = {"recipes", "loot_tables", "advancements", "functions"}


def _resource_roots(project_root):
    return [project_root / relative for relative in RESOURCE_ROOTS if (project_root / relative).is_dir()]


def _load_json(path, issues):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, UnicodeError, json.JSONDecodeError) as error:
        issues.append(f"Invalid JSON {path}: {error}")
        return None


def _namespaced_file(project_root, resource_id, folder, extension):
    if ":" in resource_id:
        referenced_namespace, resource_id = resource_id.split(":", 1)
    else:
        referenced_namespace = "minecraft"
    if referenced_namespace != "ultramarine":
        return None
    if not re.fullmatch(r"[a-z0-9_.\-/]+", resource_id) or resource_id.startswith("/") or ".." in resource_id.split("/"):
        return None
    return [
        project_root / resource_root / "assets/ultramarine" / folder / (resource_id + extension)
        for resource_root in RESOURCE_ROOTS
    ]


def _walk_model_references(value, project_root, source_path, issues, key=""):
    if isinstance(value, dict):
        for child_key, child in value.items():
            if key == "textures" and isinstance(child, str):
                targets = _namespaced_file(project_root, child, "textures", ".png")
                if targets and not any(target.is_file() for target in targets):
                    issues.append(f"Missing Ultramarine texture reference '{child}' in {source_path}")
                continue
            _walk_model_references(child, project_root, source_path, issues, child_key)
    elif isinstance(value, list):
        for child in value:
            _walk_model_references(child, project_root, source_path, issues, key)
    elif isinstance(value, str) and key in {"model", "parent"}:
        targets = _namespaced_file(project_root, value, "models", ".json")
        if targets and not any(target.is_file() for target in targets):
            issues.append(f"Missing Ultramarine model reference '{value}' in {source_path}")


def validate(project_root):
    project_root = Path(project_root).resolve()
    issues = []
    roots = _resource_roots(project_root)
    if not roots:
        return [f"No resource directory found under {project_root}"]

    for resource_root in roots:
        for path in resource_root.rglob("*"):
            if not path.is_file():
                continue
            relative_parts = path.relative_to(resource_root).parts
            if any(part.lower() == "neoforge" for part in relative_parts):
                issues.append(f"NeoForge-only resource path found: {path}")
            if relative_parts[:4] == ("data", "minecraft", "recipe", "brick.json"):
                issues.append(f"Resource overrides vanilla recipe minecraft:brick: {path}")
            if (len(relative_parts) >= 6 and relative_parts[:4] == ("data", "minecraft", "advancement", "recipes")
                    and Path(relative_parts[-1]).stem == "brick"):
                issues.append(f"Resource overrides vanilla minecraft:brick recipe advancement: {path}")
            if len(relative_parts) >= 3 and relative_parts[0] == "data" and relative_parts[2] in PLURAL_DATA_DIRS:
                issues.append(f"Plural pre-1.21 data directory '{relative_parts[2]}' found: {path}")
            if path.suffix.lower() == ".json":
                document = _load_json(path, issues)
                if document is not None and any(part in {"blockstates", "models", "items"} for part in relative_parts[:-1]):
                    _walk_model_references(document, project_root, path, issues)
                if document is not None and "models" in relative_parts[:-1] and isinstance(document, dict):
                    model_format = document.get("format_version")
                    if model_format is not None:
                        try:
                            parsed_format = tuple(int(part) for part in model_format.split("."))
                        except (AttributeError, ValueError):
                            issues.append(f"Invalid model format_version '{model_format}' in {path}")
                        else:
                            if parsed_format > EXPECTED_MODEL_FORMAT:
                                issues.append(
                                    f"Model format_version '{model_format}' is newer than Minecraft "
                                    f"{EXPECTED_MC} in {path}"
                                )

    item_models = project_root / "src/main/resources/assets/ultramarine/models/item"
    item_definitions = project_root / "src/main/resources/assets/ultramarine/items"
    if item_models.is_dir():
        for model_path in item_models.glob("*.json"):
            definition_path = item_definitions / model_path.name
            if not definition_path.is_file():
                issues.append(f"Missing item model definition for {model_path.stem}: {definition_path}")
                continue
            definition = _load_json(definition_path, issues)
            model = definition.get("model") if isinstance(definition, dict) else None
            expected_model = f"ultramarine:item/{model_path.stem}"
            if not isinstance(model, dict) or model.get("type") != "minecraft:model" or model.get("model") != expected_model:
                issues.append(f"Expected {definition_path} to use a minecraft:model definition for {expected_model}")

    main_resources = project_root / "src/main/resources"
    pack_file = main_resources / "pack.mcmeta"
    metadata_file = main_resources / "fabric.mod.json"
    # The standalone resource pack descriptor is excluded from the Fabric source set.
    if pack_file.is_file():
        pack = _load_json(pack_file, issues)
        if isinstance(pack, dict):
            pack_section = pack.get("pack", {})
            if pack_section.get("pack_format") != EXPECTED_PACK_FORMAT:
                issues.append(f"Minecraft {EXPECTED_MC} requires resource pack format {EXPECTED_PACK_FORMAT} in {pack_file}")
            expected_format_range = [EXPECTED_PACK_FORMAT, 0]
            if pack_section.get("min_format") != expected_format_range:
                issues.append(f"Minecraft {EXPECTED_MC} requires min_format {expected_format_range} in {pack_file}")
            if pack_section.get("max_format") != expected_format_range:
                issues.append(f"Minecraft {EXPECTED_MC} requires max_format {expected_format_range} in {pack_file}")
            if "supported_formats" in pack_section:
                issues.append(f"Minecraft {EXPECTED_MC} uses min_format/max_format instead of supported_formats in {pack_file}")
    if not metadata_file.is_file():
        issues.append(f"Missing required file: {metadata_file}")
    else:
        metadata = _load_json(metadata_file, issues)
        if isinstance(metadata, dict):
            if metadata.get("version") != f"${{mod_version}}" and metadata.get("version") != EXPECTED_MOD_VERSION:
                issues.append(f"Expected mod version {EXPECTED_MOD_VERSION} in {metadata_file}")
            dependencies = metadata.get("depends", {})
            if dependencies.get("minecraft") != EXPECTED_MC:
                issues.append(f"Expected Minecraft dependency {EXPECTED_MC} in {metadata_file}")
            java_requirement = str(dependencies.get("java", ""))
            match = re.fullmatch(r">=(\d+)", java_requirement)
            if not match or int(match.group(1)) < 21:
                issues.append(f"Java dependency must require version 21 or newer in {metadata_file}")
            properties = (project_root / "gradle.properties")
            if properties.is_file():
                props = dict(line.split("=", 1) for line in properties.read_text(encoding="utf-8").splitlines()
                             if "=" in line and not line.lstrip().startswith("#"))
                if props.get("minecraft_version") != EXPECTED_MC:
                    issues.append(f"Expected minecraft_version={EXPECTED_MC} in {properties}")
                if props.get("mod_version") != EXPECTED_MOD_VERSION:
                    issues.append(f"Expected mod_version={EXPECTED_MOD_VERSION} in {properties}")
                if props.get("java_version", "0").isdigit() and int(props["java_version"]) < 21:
                    issues.append(f"Java target must be at least 21 in {properties}")
    return issues


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("project", nargs="?", default=".", help="project root directory")
    args = parser.parse_args()
    issues = validate(args.project)
    if issues:
        print("Source validation failed:")
        for issue in issues:
            print(f"- {issue}")
        return 1
    print(
        f"Source validation passed for Minecraft {EXPECTED_MC} "
        f"(resource pack {EXPECTED_PACK_FORMAT}, data pack {EXPECTED_DATA_PACK_FORMAT}), "
        f"mod {EXPECTED_MOD_VERSION}."
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
