#!/usr/bin/env python3
"""Validate packaged Fabric source resources for Minecraft 26.1.1."""

import argparse
import json
import re
import sys
from pathlib import Path


EXPECTED_MC = "26.1.1"
EXPECTED_MOD_VERSION = "0.7.0.2fixed"
EXPECTED_JAVA = 25
EXPECTED_FABRIC_API_MIN = ">=0.145.4+26.1.1"
EXPECTED_ITEM_DEFINITIONS = 659
EXPECTED_TRADES = 41
EXPECTED_TRADE_TAGS = 15
EXPECTED_COOK_TRADE_SETS = 5
RESOURCE_ROOT = Path("src/main/resources")
PLURAL_DATA_DIRS = {"recipes", "loot_tables", "advancements", "functions", "items", "blocks"}


def _load_json(path, issues):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, UnicodeError, json.JSONDecodeError) as error:
        issues.append(f"Invalid JSON {path}: {error}")
        return None


def _local_resource_path(resource_id, folder, suffix):
    if not isinstance(resource_id, str):
        return None
    if ":" in resource_id:
        namespace, path = resource_id.split(":", 1)
    else:
        namespace, path = "minecraft", resource_id
    if namespace != "ultramarine":
        return None
    if not re.fullmatch(r"[a-z0-9_.\-/]+", path) or path.startswith("/") or ".." in path.split("/"):
        return None
    return RESOURCE_ROOT / "assets/ultramarine" / folder / (path + suffix)


def _walk_references(value, project_root, source_path, issues, key=""):
    if isinstance(value, dict):
        if key == "textures":
            for texture in value.values():
                if not isinstance(texture, str) or texture.startswith("#"):
                    continue
                target = _local_resource_path(texture, "textures", ".png")
                if target and not (project_root / target).is_file():
                    issues.append(f"Missing Ultramarine texture reference '{texture}' in {source_path}")
        if key == "model" and value.get("type") == "minecraft:model":
            target = _local_resource_path(value.get("model"), "models", ".json")
            if target and not (project_root / target).is_file():
                issues.append(f"Missing Ultramarine item model '{value.get('model')}' in {source_path}")
        for child_key, child in value.items():
            _walk_references(child, project_root, source_path, issues, child_key)
    elif isinstance(value, list):
        for child in value:
            _walk_references(child, project_root, source_path, issues, key)
    elif isinstance(value, str) and key in {"parent", "model"}:
        target = _local_resource_path(value, "models", ".json")
        if target and not (project_root / target).is_file():
            issues.append(f"Missing Ultramarine model reference '{value}' in {source_path}")


def _validate_trades(project_root, issues):
    resources = project_root / RESOURCE_ROOT
    trade_dir = resources / "data/ultramarine/villager_trade"
    trade_files = sorted(trade_dir.glob("*.json")) if trade_dir.is_dir() else []
    if len(trade_files) != EXPECTED_TRADES:
        issues.append(f"Expected {EXPECTED_TRADES} data-driven Ultramarine trades, found {len(trade_files)}")

    trade_ids = {f"ultramarine:{path.stem}" for path in trade_files}
    for path in trade_files:
        data = _load_json(path, issues)
        if not isinstance(data, dict):
            continue
        for side in ("wants", "gives", "additional_wants"):
            if side == "additional_wants" and side not in data:
                continue
            stack = data.get(side)
            if not isinstance(stack, dict) or not isinstance(stack.get("id"), str):
                issues.append(f"Trade {path} requires an {side} stack with an item id")
            elif not isinstance(stack.get("count", 1), (int, float)) or stack.get("count", 1) < 1:
                issues.append(f"Trade {path} has an invalid {side}.count")
        for number in ("max_uses", "reputation_discount", "xp"):
            if not isinstance(data.get(number), (int, float)) or data[number] < 0:
                issues.append(f"Trade {path} requires a non-negative {number}")

    tag_root = resources / "data"
    tag_files = []
    for namespace in ("minecraft", "ultramarine"):
        directory = tag_root / namespace / "tags/villager_trade"
        if directory.is_dir():
            tag_files.extend(directory.rglob("*.json"))
    if len(tag_files) != EXPECTED_TRADE_TAGS:
        issues.append(f"Expected {EXPECTED_TRADE_TAGS} profession/trader trade tag files, found {len(tag_files)}")
    for path in tag_files:
        data = _load_json(path, issues)
        if not isinstance(data, dict):
            continue
        namespace = path.relative_to(tag_root).parts[0]
        if namespace == "minecraft" and data.get("replace", False):
            issues.append(f"Vanilla trade tags must merge without replacing vanilla offers: {path}")
        for value in data.get("values", []):
            identifier = value if isinstance(value, str) else value.get("id") if isinstance(value, dict) else None
            if identifier in trade_ids:
                continue
            if isinstance(identifier, str) and identifier.startswith("ultramarine:"):
                issues.append(f"Trade tag references missing custom trade '{identifier}' in {path}")

    trade_set_root = resources / "data/ultramarine/trade_set/cook"
    trade_sets = sorted(trade_set_root.glob("*.json")) if trade_set_root.is_dir() else []
    if len(trade_sets) != EXPECTED_COOK_TRADE_SETS:
        issues.append(f"Expected {EXPECTED_COOK_TRADE_SETS} cook trade sets, found {len(trade_sets)}")
    for path in trade_sets:
        data = _load_json(path, issues)
        if isinstance(data, dict):
            if data.get("trades") != f"#ultramarine:cook/{path.stem}":
                issues.append(f"Cook trade set {path} must point to its matching ultramarine:cook/{path.stem} tag")
            if not isinstance(data.get("amount"), (int, float)) or data["amount"] < 1:
                issues.append(f"Cook trade set {path} has invalid offer amount")
            if data.get("random_sequence") != f"ultramarine:cook/{path.stem}":
                issues.append(f"Cook trade set {path} must use its stable recipe sequence id")


def validate(project_root):
    project_root = Path(project_root).resolve()
    resource_root = project_root / RESOURCE_ROOT
    issues = []
    if not resource_root.is_dir():
        return [f"Missing resource directory: {resource_root}"]

    for relative in (
        "data/minecraft/recipe/brick.json",
        "data/minecraft/advancement/recipes/misc/brick.json",
    ):
        collision = resource_root / relative
        if collision.exists():
            issues.append(f"Vanilla brick recipe collision must remain namespaced to ultramarine: {collision}")

    pack_file = resource_root / "pack.mcmeta"
    if pack_file.exists():
        issues.append(
            f"Do not package one shared pack.mcmeta: Fabric 26.1.1 supplies resource format 84.0 and data format 101.1 separately ({pack_file})"
        )

    for path in resource_root.rglob("*"):
        if not path.is_file():
            continue
        relative = path.relative_to(resource_root)
        parts = relative.parts
        if any(part.lower() == "neoforge" for part in parts):
            issues.append(f"NeoForge-only resource path found: {path}")
        plural_data_path = (
            len(parts) >= 3 and parts[0] == "data" and parts[2] in PLURAL_DATA_DIRS
        ) or (
            len(parts) >= 4 and parts[0] == "data" and parts[2] == "tags" and parts[3] in PLURAL_DATA_DIRS
        )
        if plural_data_path:
            issues.append(f"Pre-1.21 plural data directory '{parts[2]}' found: {path}")
        if path.suffix.lower() == ".json":
            document = _load_json(path, issues)
            if document is not None:
                if any(part in {"models", "items", "blockstates"} for part in parts[:-1]):
                    _walk_references(document, project_root, path, issues)

    _validate_trades(project_root, issues)

    item_definition_dir = resource_root / "assets/ultramarine/items"
    item_model_dir = resource_root / "assets/ultramarine/models/item"
    if not item_definition_dir.is_dir():
        issues.append(f"Missing required 26.1.1 item-model definitions: {item_definition_dir}")
    else:
        definitions = {path.relative_to(item_definition_dir).with_suffix("").as_posix() for path in item_definition_dir.rglob("*.json")}
        models = {path.relative_to(item_model_dir).with_suffix("").as_posix() for path in item_model_dir.rglob("*.json")}
        if len(definitions) != EXPECTED_ITEM_DEFINITIONS:
            issues.append(f"Expected {EXPECTED_ITEM_DEFINITIONS} Ultramarine item definitions, found {len(definitions)}")
        if definitions != models:
            missing = sorted(models - definitions)
            extra = sorted(definitions - models)
            if missing:
                issues.append(f"Item model definitions are missing for: {', '.join(missing[:20])}")
            if extra:
                issues.append(f"Item definitions have no corresponding model resource: {', '.join(extra[:20])}")

    metadata_file = resource_root / "fabric.mod.json"
    if not metadata_file.is_file():
        issues.append(f"Missing required file: {metadata_file}")
    else:
        metadata = _load_json(metadata_file, issues)
        if isinstance(metadata, dict):
            if metadata.get("id") not in {"ultramarine", "${mod_id}"}:
                issues.append(f"Expected mod id 'ultramarine' in {metadata_file}")
            if metadata.get("version") not in {"${mod_version}", EXPECTED_MOD_VERSION}:
                issues.append(f"Expected mod version {EXPECTED_MOD_VERSION} in {metadata_file}")
            dependencies = metadata.get("depends", {})
            if dependencies.get("minecraft") != EXPECTED_MC:
                issues.append(f"Expected Minecraft dependency {EXPECTED_MC} in {metadata_file}")
            if dependencies.get("fabric-api") not in {EXPECTED_FABRIC_API_MIN, ">=${fabric_api_version}"}:
                issues.append(f"Expected Fabric API dependency {EXPECTED_FABRIC_API_MIN} in {metadata_file}")
            match = re.fullmatch(r">=(\d+)", str(dependencies.get("java", "")))
            if not match or int(match.group(1)) < EXPECTED_JAVA:
                issues.append(f"Java dependency must require version {EXPECTED_JAVA} or newer in {metadata_file}")

    properties_file = project_root / "gradle.properties"
    if not properties_file.is_file():
        issues.append(f"Missing build properties: {properties_file}")
    else:
        props = {}
        for line in properties_file.read_text(encoding="utf-8").splitlines():
            if "=" in line and not line.lstrip().startswith("#"):
                key, value = line.split("=", 1)
                props[key.strip()] = value.strip()
        if props.get("minecraft_version") != EXPECTED_MC:
            issues.append(f"Expected minecraft_version={EXPECTED_MC} in {properties_file}")
        if props.get("mod_version") != EXPECTED_MOD_VERSION:
            issues.append(f"Expected mod_version={EXPECTED_MOD_VERSION} in {properties_file}")
        if props.get("java_version") != str(EXPECTED_JAVA) or props.get("java_toolchain") != str(EXPECTED_JAVA):
            issues.append(f"Java source and toolchain versions must both be {EXPECTED_JAVA} in {properties_file}")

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
    print(f"Source validation passed for Minecraft {EXPECTED_MC}, mod {EXPECTED_MOD_VERSION}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
