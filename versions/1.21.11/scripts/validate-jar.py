#!/usr/bin/env python3
"""Validate a built Ultramarine Fabric 1.21.11 mod JAR."""

import argparse
import io
import json
import sys
import zipfile


EXPECTED_MC = "1.21.11"
EXPECTED_MOD_VERSION = "0.7.0.2fixed"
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


def inspect_mixin_refmaps(archive, metadata, issues):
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
            config = json.loads(archive.read(config_name).decode("utf-8"))
        except (KeyError, OSError, RuntimeError, UnicodeError, json.JSONDecodeError, zipfile.BadZipFile) as error:
            issues.append(f"Cannot read mixin config {config_name}: {error}")
            continue
        refmap = config.get("refmap") if isinstance(config, dict) else None
        if isinstance(refmap, str) and refmap not in names:
            issues.append(f"Mixin config {config_name} references missing refmap {refmap}")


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
        if "pack.mcmeta" in names:
            issues.append("A shared pack.mcmeta must not be packaged for Minecraft 1.21.11 resource/data format defaults")
        if "data/minecraft/recipe/brick.json" in names:
            issues.append("JAR overrides vanilla recipe minecraft:brick")
        if any(
            name.startswith("data/minecraft/advancement/recipes/")
            and name.endswith("/brick.json")
            for name in names
        ):
            issues.append("JAR overrides the vanilla minecraft:brick recipe advancement")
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
            issues.append(f"Expected Minecraft dependency {EXPECTED_MC}")
        java_requirement = str(metadata.get("depends", {}).get("java", ""))
        if not java_requirement.startswith(">=") or not java_requirement[2:].isdigit() or int(java_requirement[2:]) < 21:
            issues.append("Java dependency must require version 21 or newer")
        if not metadata.get("license"):
            issues.append("Missing mod license declaration")
        depends = metadata.get("depends", {})
        suggests = metadata.get("suggests", {})
        for mod_id in OPTIONAL_MODS:
            if mod_id in depends:
                issues.append(f"Optional integration '{mod_id}' is listed as required")
            if mod_id not in suggests:
                issues.append(f"Optional integration '{mod_id}' should be declared in suggests")
        inspect_mixin_refmaps(archive, metadata, issues)
        missing_notices = sorted(REQUIRED_NOTICES - names)
        for notice in missing_notices:
            issues.append(f"Missing license or attribution notice {notice}")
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
    print(f"JAR validation passed for Minecraft {EXPECTED_MC}, mod {EXPECTED_MOD_VERSION}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())

