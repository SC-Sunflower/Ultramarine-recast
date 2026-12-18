#!/usr/bin/env python3
"""Validate a non-remapped Ultramarine Fabric 26.1.2 artifact."""

import argparse
import io
import json
import sys
import zipfile


EXPECTED_MC = "26.1.2"
EXPECTED_MOD_VERSION = "0.7.0.2fixed"
EXPECTED_CLASS_MAJOR = 69  # Java 25
EXPECTED_ITEM_DEFINITIONS = 659
EXPECTED_FABRIC_API_MIN = ">=0.155.3+26.1.2"
REQUIRED_NOTICES = {"LICENSE", "LICENSE-UPSTREAM", "NOTICE.md", "CREDITS.md", "THIRD_PARTY_NOTICES.md"}
OPTIONAL_MODS = {"roughlyenoughitems", "jade"}


def inspect_embedded_jars(archive, issues, parent=""):
    for name in archive.namelist():
        display_name = f"{parent}!/{name}" if parent else name
        if name.lower().endswith(".class") and (
            name.startswith("me/shedaniel/rei/") or name.startswith("snownee/jade/")
        ):
            issues.append(f"Optional integration code is bundled: {display_name}")
        if not name.lower().endswith(".jar"):
            continue
        try:
            embedded = zipfile.ZipFile(io.BytesIO(archive.read(name)))
        except (KeyError, OSError, zipfile.BadZipFile) as error:
            issues.append(f"Invalid embedded JAR {display_name}: {error}")
            continue
        with embedded:
            try:
                metadata = json.loads(embedded.read("fabric.mod.json").decode("utf-8"))
            except KeyError:
                metadata = {}
            except (UnicodeError, json.JSONDecodeError) as error:
                issues.append(f"Invalid embedded fabric.mod.json in {display_name}: {error}")
                metadata = {}
            mod_id = metadata.get("id")
            if mod_id in OPTIONAL_MODS:
                issues.append(f"Optional integration '{mod_id}' is bundled: {display_name}")
            inspect_embedded_jars(embedded, issues, display_name)


def validate(jar_path):
    issues = []
    try:
        archive = zipfile.ZipFile(jar_path)
    except (OSError, zipfile.BadZipFile) as error:
        return [f"Cannot open valid JAR {jar_path}: {error}"]

    with archive:
        bad_member = archive.testzip()
        if bad_member:
            issues.append(f"Corrupt JAR member: {bad_member}")
        names = set(archive.namelist())
        for collision in (
            "data/minecraft/recipe/brick.json",
            "data/minecraft/advancement/recipes/misc/brick.json",
        ):
            if collision in names:
                issues.append(f"Vanilla brick recipe collision must remain namespaced to ultramarine: {collision}")
        if "fabric.mod.json" not in names:
            return issues + ["Missing fabric.mod.json"]
        try:
            metadata = json.loads(archive.read("fabric.mod.json").decode("utf-8"))
        except (UnicodeError, json.JSONDecodeError) as error:
            return issues + [f"Invalid fabric.mod.json: {error}"]

        if metadata.get("id") != "ultramarine":
            issues.append("Expected fabric.mod.json id 'ultramarine'")
        if metadata.get("version") != EXPECTED_MOD_VERSION:
            issues.append(f"Expected mod version {EXPECTED_MOD_VERSION}")
        if metadata.get("depends", {}).get("minecraft") != EXPECTED_MC:
            issues.append(f"Expected exact Minecraft dependency {EXPECTED_MC}")
        if metadata.get("depends", {}).get("fabric-api") != EXPECTED_FABRIC_API_MIN:
            issues.append(f"Expected Fabric API dependency {EXPECTED_FABRIC_API_MIN}")
        java_requirement = str(metadata.get("depends", {}).get("java", ""))
        if java_requirement != ">=25":
            issues.append("Java dependency must require version 25 or newer")
        if not metadata.get("license"):
            issues.append("Missing mod license declaration")
        for mod_id in OPTIONAL_MODS:
            if mod_id in metadata.get("depends", {}):
                issues.append(f"Optional integration '{mod_id}' is listed as required")
            if mod_id not in metadata.get("suggests", {}):
                issues.append(f"Optional integration '{mod_id}' should be declared in suggests")

        for notice in sorted(REQUIRED_NOTICES - names):
            issues.append(f"Missing license or attribution notice {notice}")

        item_definitions = {
            name for name in names
            if name.startswith("assets/ultramarine/items/") and name.endswith(".json")
        }
        item_models = {
            name for name in names
            if name.startswith("assets/ultramarine/models/item/") and name.endswith(".json")
        }
        if len(item_definitions) != EXPECTED_ITEM_DEFINITIONS:
            issues.append(f"Expected {EXPECTED_ITEM_DEFINITIONS} item model definitions, found {len(item_definitions)}")
        for definition in sorted(item_definitions):
            path = definition.removeprefix("assets/ultramarine/items/")
            corresponding_model = "assets/ultramarine/models/item/" + path
            if corresponding_model not in item_models:
                issues.append(f"Item definition has no legacy model asset: {definition}")
        if "pack.mcmeta" in names:
            issues.append("A shared pack.mcmeta must not be packaged; Fabric supplies distinct 26.1.2 defaults for client and server packs")

        ultramarine_classes = [
            name for name in names
            if name.startswith("com/voxelutopia/ultramarine/") and name.endswith(".class")
        ]
        if not ultramarine_classes:
            issues.append("No Ultramarine classes found in artifact")
        for name in ultramarine_classes:
            data = archive.read(name)
            if len(data) < 8 or data[:4] != b"\xca\xfe\xba\xbe":
                issues.append(f"Invalid Java class file: {name}")
                continue
            major = int.from_bytes(data[6:8], "big")
            if major != EXPECTED_CLASS_MAJOR:
                issues.append(f"Expected non-remapped Java 25 class major {EXPECTED_CLASS_MAJOR}, got {major}: {name}")

        inspect_embedded_jars(archive, issues)

    return issues


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jar", help="built mod JAR")
    args = parser.parse_args()
    issues = validate(args.jar)
    if issues:
        print("JAR validation failed:")
        for issue in issues:
            print(f"- {issue}")
        return 1
    print(f"JAR validation passed for Minecraft {EXPECTED_MC}, non-remapped Java 25, mod {EXPECTED_MOD_VERSION}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
