#!/usr/bin/env python3
"""Validate packaged Fabric source resources for Minecraft 26.4.1."""

import argparse
import json
import re
import sys
from pathlib import Path


EXPECTED_MC = "26.4.1"
EXPECTED_MOD_VERSION = "0.7.0.3"
EXPECTED_JAVA = 25
EXPECTED_FABRIC_API_MIN = ">=0.170.0+26.4.1"
EXPECTED_ITEM_DEFINITIONS = 659
EXPECTED_TRADES = 41
EXPECTED_TRADE_TAGS = 15
EXPECTED_COOK_TRADE_SETS = 5
RESOURCE_ROOT = Path("src/main/resources")
PLURAL_DATA_DIRS = {"recipes", "loot_tables", "advancements", "functions", "items", "blocks"}


def _load_json(path, issues, replacements=None):
    try:
        content = path.read_text(encoding="utf-8")
        for key, value in (replacements or {}).items():
            content = content.replace("${" + key + "}", value)
        return json.loads(content)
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
    trade_files = sorted(trade_dir.rglob("*.json")) if trade_dir.is_dir() else []
    if len(trade_files) != EXPECTED_TRADES:
        issues.append(f"Expected {EXPECTED_TRADES} data-driven Ultramarine trades, found {len(trade_files)}")

    trade_ids = {
        f"ultramarine:{path.relative_to(trade_dir).with_suffix('').as_posix()}"
        for path in trade_files
    }
    for path in trade_files:
        relative_path = path.relative_to(trade_dir).with_suffix("")
        path_parts = relative_path.parts
        if not path_parts or (
            path_parts[0] == "wandering_trader" and len(path_parts) != 2
        ) or (
            path_parts[0] != "wandering_trader"
            and (len(path_parts) != 3 or not path_parts[1].isdigit())
        ):
            issues.append(f"Trade {path} must use the 26.4.1 profession/level/name directory layout")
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
    tag_ids = set()
    for path in tag_files:
        namespace = path.relative_to(tag_root).parts[0]
        tag_dir = tag_root / namespace / "tags/villager_trade"
        tag_ids.add(f"{namespace}:{path.relative_to(tag_dir).with_suffix('').as_posix()}")
    for path in tag_files:
        data = _load_json(path, issues)
        if not isinstance(data, dict):
            continue
        namespace = path.relative_to(tag_root).parts[0]
        if namespace == "minecraft" and data.get("replace", False):
            issues.append(f"Vanilla trade tags must merge without replacing vanilla offers: {path}")
        for value in data.get("values", []):
            identifier = value if isinstance(value, str) else value.get("id") if isinstance(value, dict) else None
            if not isinstance(identifier, str):
                continue
            if identifier.startswith("#"):
                tag_identifier = identifier[1:]
                if tag_identifier.startswith("ultramarine:") and tag_identifier not in tag_ids:
                    issues.append(f"Trade tag references missing custom trade tag '{tag_identifier}' in {path}")
            elif identifier.startswith("ultramarine:") and identifier not in trade_ids:
                issues.append(f"Trade tag references missing custom trade '{identifier}' in {path}")

    trade_set_root = resources / "data/ultramarine/trade_set/cook"
    trade_sets = sorted(trade_set_root.rglob("*.json")) if trade_set_root.is_dir() else []
    if len(trade_sets) != EXPECTED_COOK_TRADE_SETS:
        issues.append(f"Expected {EXPECTED_COOK_TRADE_SETS} cook trade sets, found {len(trade_sets)}")
    for path in trade_sets:
        data = _load_json(path, issues)
        if isinstance(data, dict):
            level = path.stem
            if data.get("trades") != f"#ultramarine:cook/{level}":
                issues.append(f"Cook trade set {path} must point to its matching ultramarine:cook/{level} tag")
            if not isinstance(data.get("amount"), (int, float)) or data["amount"] < 1:
                issues.append(f"Cook trade set {path} has invalid offer amount")
            if data.get("random_sequence") != f"ultramarine:trade_set/cook/{level}":
                issues.append(f"Cook trade set {path} must use its stable recipe sequence id")


def _validate_advancement_schema(path, data, issues):
    criteria = data.get("criteria") if isinstance(data, dict) else None
    if not isinstance(criteria, dict):
        issues.append(f"Advancement {path} requires a criteria object")
        return

    for name, criterion in criteria.items():
        if not isinstance(criterion, dict):
            continue
        trigger = criterion.get("trigger")
        conditions = criterion.get("conditions", {})
        if trigger == "minecraft:recipe_unlocked":
            if not isinstance(conditions, dict) or "recipe" in conditions or not isinstance(conditions.get("recipes"), str):
                issues.append(f"26.4.1 recipe_unlocked criterion '{name}' in {path} must use a recipes string")
        elif trigger == "minecraft:inventory_changed" and isinstance(conditions, dict) and "items" in conditions:
            predicates = conditions["items"]
            if not isinstance(predicates, list):
                issues.append(f"26.4.1 inventory_changed conditions.items must remain a list in {path}")
                continue
            for predicate in predicates:
                if not isinstance(predicate, dict):
                    continue
                if "items" in predicate and not isinstance(predicate["items"], str):
                    issues.append(f"26.4.1 ItemPredicate.items must be a string in {path}")


def _validate_loot_schema(path, data, issues):
    def walk(value):
        if isinstance(value, dict):
            if "conditions" in value or "functions" in value:
                issues.append(f"legacy loot schema fields conditions/functions found in {path}")
            if value.get("predicate_type") == "minecraft:block_state_property":
                issues.append(f"Legacy block_state_property loot predicate found in {path}")
            if "condition" in value and not isinstance(value["condition"], dict):
                issues.append(f"26.4.1 loot condition must be a single condition object in {path}")
            if "modifier" in value and not isinstance(value["modifier"], list):
                issues.append(f"26.4.1 loot modifier must be a modifier list in {path}")
            for child in value.values():
                walk(child)
        elif isinstance(value, list):
            for child in value:
                walk(child)

    if not isinstance(data, dict):
        issues.append(f"26.4.1 loot table {path} must be an object")
        return
    if "pools" in data and not isinstance(data["pools"], list):
        issues.append(f"26.4.1 loot table {path} pools must be a list when present")
        return
    walk(data)


def _split_resource_id(resource_id):
    if not isinstance(resource_id, str):
        return None, None
    if ":" in resource_id:
        namespace, path = resource_id.split(":", 1)
    else:
        namespace, path = "minecraft", resource_id
    if not re.fullmatch(r"[a-z0-9_.-]+", namespace) or not re.fullmatch(r"[a-z0-9_.\-/]+", path):
        return None, None
    return namespace, path


def _validate_worldgen(project_root, issues):
    data_root = project_root / RESOURCE_ROOT / "data"
    if not data_root.is_dir():
        return

    features = set()
    feature_dirs = []
    placed_files = []
    for namespace_dir in data_root.iterdir():
        if not namespace_dir.is_dir():
            continue
        worldgen_dir = namespace_dir / "worldgen"
        if not worldgen_dir.is_dir():
            continue
        configured_dirs = [path for path in worldgen_dir.rglob("*") if path.is_dir() and path.name == "configured_feature"]
        for path in configured_dirs:
            issues.append(f"26.4.1 worldgen must not use configured_feature directories: {path}")
            for feature_path in path.rglob("*.json"):
                feature_data = _load_json(feature_path, issues)
                if isinstance(feature_data, dict) and "config" in feature_data:
                    issues.append(f"26.4.1 feature {feature_path} must not use a config wrapper")

        feature_dir = worldgen_dir / "feature"
        if feature_dir.is_dir():
            feature_dirs.append((namespace_dir.name, feature_dir))
            for path in feature_dir.rglob("*.json"):
                relative_id = path.relative_to(feature_dir).with_suffix("").as_posix()
                features.add(f"{namespace_dir.name}:{relative_id}")
                data = _load_json(path, issues)
                if not isinstance(data, dict):
                    continue
                if "config" in data:
                    issues.append(f"26.4.1 feature {path} must not use a config wrapper")
                if not isinstance(data.get("type"), str):
                    issues.append(f"26.4.1 feature {path} requires a top-level type")
                if data.get("type") == "minecraft:ore":
                    if not isinstance(data.get("size"), int) or data["size"] < 1:
                        issues.append(f"26.4.1 ore feature {path} requires a positive top-level size")
                    targets = data.get("targets")
                    if not isinstance(targets, list) or not targets:
                        issues.append(f"26.4.1 ore feature {path} requires a non-empty top-level targets list")
                    else:
                        for target in targets:
                            if not isinstance(target, dict) or not isinstance(target.get("state"), str) or not isinstance(target.get("target"), dict):
                                issues.append(f"26.4.1 ore feature target in {path} must use a string state and predicate object")

        placed_dir = worldgen_dir / "placed_feature"
        if placed_dir.is_dir():
            placed_files.extend(placed_dir.rglob("*.json"))

    for path in placed_files:
        data = _load_json(path, issues)
        if not isinstance(data, dict):
            continue
        namespace, feature_path = _split_resource_id(data.get("feature"))
        if namespace == "ultramarine" and f"{namespace}:{feature_path}" not in features:
            issues.append(f"26.4.1 placed feature references missing Ultramarine feature '{data.get('feature')}' in {path}")
        if not isinstance(data.get("placement"), list):
            issues.append(f"26.4.1 placed feature {path} requires a placement list")


def validate(project_root):
    project_root = Path(project_root).resolve()
    resource_root = project_root / RESOURCE_ROOT
    issues = []
    if not resource_root.is_dir():
        return [f"Missing resource directory: {resource_root}"]

    properties_file = project_root / "gradle.properties"
    props = {}
    if not properties_file.is_file():
        issues.append(f"Missing build properties: {properties_file}")
    else:
        for line in properties_file.read_text(encoding="utf-8").splitlines():
            if "=" in line and not line.lstrip().startswith("#"):
                key, value = line.split("=", 1)
                props[key.strip()] = value.strip()

    pack_file = resource_root / "pack.mcmeta"
    if pack_file.exists():
        issues.append(
            f"Do not package one shared pack.mcmeta: Fabric 26.4.1 supplies separate resource and data pack formats ({pack_file})"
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
                if len(parts) >= 4 and parts[0] == "data" and parts[2] == "advancement":
                    _validate_advancement_schema(path, document, issues)
                if len(parts) >= 4 and parts[0] == "data" and parts[2] == "loot_table":
                    _validate_loot_schema(path, document, issues)

    _validate_trades(project_root, issues)
    _validate_worldgen(project_root, issues)

    item_definition_dir = resource_root / "assets/ultramarine/items"
    item_model_dir = resource_root / "assets/ultramarine/models/item"
    if not item_definition_dir.is_dir():
        issues.append(f"Missing required 26.4.1 item-model definitions: {item_definition_dir}")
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
        metadata = _load_json(metadata_file, issues, {"fabric_api_version": props.get("fabric_api_version", "")})
        if isinstance(metadata, dict):
            if metadata.get("id") not in {"ultramarine", "${mod_id}"}:
                issues.append(f"Expected mod id 'ultramarine' in {metadata_file}")
            if metadata.get("version") not in {"${mod_version}", EXPECTED_MOD_VERSION}:
                issues.append(f"Expected mod version {EXPECTED_MOD_VERSION} in {metadata_file}")
            dependencies = metadata.get("depends", {})
            if dependencies.get("minecraft") != EXPECTED_MC:
                issues.append(f"Expected Minecraft dependency {EXPECTED_MC} in {metadata_file}")
            if dependencies.get("fabric-api") != EXPECTED_FABRIC_API_MIN:
                issues.append(f"Expected Fabric API dependency {EXPECTED_FABRIC_API_MIN} in {metadata_file}")
            match = re.fullmatch(r">=(\d+)", str(dependencies.get("java", "")))
            if not match or int(match.group(1)) < EXPECTED_JAVA:
                issues.append(f"Java dependency must require version {EXPECTED_JAVA} or newer in {metadata_file}")

    if properties_file.is_file():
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
