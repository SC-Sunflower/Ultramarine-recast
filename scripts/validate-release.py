#!/usr/bin/env python3
"""Validate a release archive and its local Gradle build receipt (Python 3.9+).

Structural checks and a build receipt detect incomplete or substituted inputs.
They do not establish game compatibility, authorship, or a trusted signature.
"""
from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import sys
import zipfile
from pathlib import Path, PurePosixPath


class ReleaseError(ValueError):
    pass


def require(condition, message):
    if not condition:
        raise ReleaseError(message)


def properties(root):
    return dict(re.findall(r"^\s*([\w.-]+)\s*=\s*(.*?)\s*$", (root / "gradle.properties").read_text(encoding="utf-8-sig"), re.M))


def safe_name(name):
    path = PurePosixPath(name)
    return bool(name) and "\\" not in name and not path.is_absolute() and ":" not in name and all(part not in ("", ".", "..") for part in name.rstrip("/").split("/"))


def json_entry(archive, name):
    require(name in archive.namelist(), f"Missing archive entry: {name}")
    return json.loads(archive.read(name).decode("utf-8-sig"))


def validate_archive(archive, label, depth=0):
    require(depth <= 8, f"Nested archive depth exceeds limit: {label}")
    names = archive.namelist()
    require(len(names) == len(set(names)), f"Duplicate ZIP entry: {label}")
    require(all(safe_name(name) for name in names), f"Unsafe ZIP entry path: {label}")
    files = [name for name in names if not name.endswith("/")]
    require(len(files) == len({name.casefold() for name in files}), f"Case-insensitive ZIP path collision: {label}")
    require(archive.testzip() is None, f"ZIP CRC verification failed: {label}")
    metadata = json_entry(archive, "fabric.mod.json")
    require(isinstance(metadata, dict) and metadata.get("id") and metadata.get("version"), f"Invalid Fabric metadata: {label}")
    declared = []
    children = []
    for entry in metadata.get("jars", []):
        name = entry.get("file", "")
        require(name.startswith("META-INF/jars/") and name.endswith(".jar") and safe_name(name), f"Invalid nested jar declaration: {label}: {name}")
        require(name not in declared, f"Duplicate nested jar declaration: {label}: {name}")
        declared.append(name)
        require(name in names, f"Declared nested dependency missing: {label}: {name}")
        with zipfile.ZipFile(io.BytesIO(archive.read(name))) as child:
            children.extend(validate_archive(child, f"{label}!/{name}", depth + 1))
    actual = {name for name in files if name.startswith("META-INF/jars/") and name.endswith(".jar")}
    require(actual == set(declared), f"Undeclared nested dependency: {label}: {sorted(actual - set(declared))}")
    return [(metadata["id"], str(metadata["version"]))] + children


def validate_release(jar, root, require_receipt=False):
    jar, root = Path(jar).resolve(), Path(root).resolve()
    props = properties(root)
    expected = f"{props['archives_base_name']}-fabric-{props['minecraft_version']}-{props['mod_version']}.jar"
    require(jar.is_file(), f"Built jar not found: {jar}")
    if require_receipt:
        canonical = (root / "build/libs" / expected).resolve()
        require(jar == canonical, "Release input must be the canonical Gradle remapJar output in build/libs.")
        receipt_path = root / "build/release-inputs.json"
        require(receipt_path.is_file(), "Gradle build receipt missing: build/release-inputs.json. Run the documented build first.")
        receipt = json.loads(receipt_path.read_text(encoding="utf-8-sig"))
        require(receipt.get("schemaVersion") == 1 and receipt.get("producer") == "remapJar", "Invalid Gradle build receipt producer/schema.")
        require(receipt.get("minecraftVersion") == props["minecraft_version"] and receipt.get("modVersion") == props["mod_version"], "Gradle build receipt target/version mismatch.")
        artifact = receipt.get("artifact", {})
        require((root / artifact.get("path", "")).resolve() == canonical, "Gradle build receipt artifact path mismatch.")
        require(artifact.get("sha256", "").lower() == hashlib.sha256(jar.read_bytes()).hexdigest(), "Gradle build receipt SHA-256 mismatch.")
    with zipfile.ZipFile(jar) as archive:
        nested = validate_archive(archive, jar.name)
        metadata = json_entry(archive, "fabric.mod.json")
        require(metadata["id"] == props["mod_id"], "Unexpected mod id.")
        require(str(metadata["version"]) == props["mod_version"], "Jar mod version does not match gradle.properties.")
        require(metadata.get("depends", {}).get("minecraft") == props["minecraft_version"], "Jar Minecraft target does not match gradle.properties.")
        names = set(archive.namelist())
        entrypoints = metadata.get("entrypoints", {})
        require(entrypoints.get("main") and entrypoints.get("client"), "Required main/client entrypoint declarations missing.")
        for entries in entrypoints.values():
            for entry in entries:
                value = entry if isinstance(entry, str) else entry.get("value", "")
                class_name = value.split("::", 1)[0]
                class_path = class_name.replace(".", "/") + ".class"
                require(class_path in names, f"Entrypoint class missing: {class_path}")
                require(archive.read(class_path).startswith(b"\xca\xfe\xba\xbe"), f"Invalid class header: {class_path}")
        require(metadata.get("mixins"), "Mixin declarations missing.")
        for declaration in metadata["mixins"]:
            config = declaration if isinstance(declaration, str) else declaration.get("config", "")
            data = json_entry(archive, config)
            package = data.get("package", "")
            for key in ("mixins", "client", "server"):
                for mixin in data.get(key, []):
                    class_path = (package + "." + mixin).replace(".", "/") + ".class"
                    require(class_path in names, f"Mixin class missing: {class_path}")
                    require(archive.read(class_path).startswith(b"\xca\xfe\xba\xbe"), f"Invalid mixin class header: {class_path}")
            if data.get("refmap"):
                json_entry(archive, data["refmap"])
        aw_name = metadata.get("accessWidener", "")
        require(aw_name in names, "Access widener missing.")
        header = archive.read(aw_name).decode("utf-8-sig").splitlines()[0].split()
        require(len(header) == 3 and header[0] == "accessWidener" and header[2] == "intermediary", "Release access widener is not in the intermediary namespace.")
        for source in ("LICENSE", "LICENSE-UPSTREAM"):
            target = f"{source}_{props['mod_id']}"
            require(target in names, f"License missing: {target}")
            require(archive.read(target) == (root / source).read_bytes(), f"License content mismatch: {target}")
        icon = metadata.get("icon", "")
        require(isinstance(icon, str) and icon in names, "Declared mod icon missing.")
        require(not any(name.startswith("com/voxelutopia/ultramarine/world/block/RegressionChecks") for name in names), "Test classes found in release archive.")
        lock = json.loads((root / "scripts/release-dependencies.json").read_text(encoding="utf-8"))
        require(lock["porting_lib_version"] == props["porting_lib_version"], "Porting Lib lock version does not match gradle.properties.")
        dependencies = metadata.get("jars", [])
        require(len(dependencies) == 1 and dependencies[0].get("file") == lock["file"], "Expected pinned Porting Lib aggregate dependency missing or altered.")
        require(hashlib.sha512(archive.read(lock["file"])).hexdigest() == lock["sha512"], "Embedded Porting Lib differs from the pinned upstream distribution.")
        require(("porting_lib", props["porting_lib_version"]) in nested, "Expected Porting Lib metadata missing.")
    return len(nested) - 1


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--jar", type=Path, required=True)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--require-receipt", action="store_true")
    args = parser.parse_args()
    try:
        count = validate_release(args.jar, args.root, args.require_receipt)
    except (ReleaseError, OSError, ValueError, KeyError, TypeError, zipfile.BadZipFile) as exc:
        print(f"Release validation failed: {exc}", file=sys.stderr)
        return 1
    print(f"PASS: release structure, ZIP CRC, licenses and {count} recursively declared dependencies")
    if args.require_receipt:
        print("PASS: canonical remapJar output matches the local Gradle build receipt")
    print("Game loading and gameplay compatibility require separate runtime validation.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
