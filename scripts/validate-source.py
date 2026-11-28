#!/usr/bin/env python3
"""Validate JSON, internal model/texture references and the built Fabric artifact."""
from __future__ import annotations

import argparse
import ast
import io
import json
import re
import zipfile
from pathlib import Path


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--jar", type=Path)
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    resources = root / "src/main/resources"
    documents = {}
    for path in resources.rglob("*.json"):
        documents[path] = json.loads(path.read_text(encoding="utf-8-sig"))
    count = 0

    def check_reference(value: str, kind: str) -> None:
        nonlocal count
        if not value.startswith("ultramarine:"):
            return
        relative = value.split(":", 1)[1]
        suffix = ".json" if kind == "models" else ".png"
        target = resources / "assets/ultramarine" / kind / (relative + suffix)
        assert target.is_file(), f"Missing {kind} reference: {value}"
        count += 1

    def visit(node, model=False):
        if isinstance(node, dict):
            for key, value in node.items():
                if key in ("model", "parent") and isinstance(value, str):
                    check_reference(value, "models")
                elif key == "textures" and isinstance(value, dict):
                    for texture in value.values():
                        if isinstance(texture, str):
                            check_reference(texture, "textures")
                else:
                    visit(value)
        elif isinstance(node, list):
            for entry in node:
                visit(entry)

    for path, document in documents.items():
        if "/assets/" in path.as_posix():
            visit(document)
    templates = json.loads((resources / "data/ultramarine/tags/items/chisel_templates.json").read_text())
    assert "ultramarine:carved_wool_template" in templates["values"]
    mixins = json.loads((resources / "ultramarine.mixins.json").read_text())
    assert "PlayerMixin" in mixins["mixins"]
    for path in (root / "scripts").glob("*.py"):
        ast.parse(path.read_text(encoding="utf-8-sig"), filename=str(path))
    print(f"PASS: {len(documents)} JSON files, {count} internal model/texture references, Python syntax")

    if args.jar:
        properties = dict(re.findall(r"^([\w.]+)=(.*)$", (root / "gradle.properties").read_text(), re.M))
        with zipfile.ZipFile(args.jar) as archive:
            assert archive.testzip() is None
            metadata = json.loads(archive.read("fabric.mod.json"))
            assert metadata["id"] == properties["mod_id"]
            assert metadata["version"] == properties["mod_version"]
            assert metadata["depends"]["minecraft"] == properties["minecraft_version"]
            assert "LICENSE_ultramarine" in archive.namelist()
            assert "LICENSE-UPSTREAM_ultramarine" in archive.namelist()
            nested_count = 0

            def nested_metadata(parent):
                nonlocal nested_count
                data = json.loads(parent.read("fabric.mod.json"))
                for entry in data.get("jars", []):
                    with zipfile.ZipFile(io.BytesIO(parent.read(entry["file"]))) as nested:
                        assert nested.testzip() is None
                        nested_count += 1
                        nested_metadata(nested)

            nested_metadata(archive)
            assert nested_count >= 39, f"Incomplete nested dependencies: {nested_count}"
            assert not any(name.startswith("com/voxelutopia/ultramarine/world/block/RegressionChecks") for name in archive.namelist())
            print(f"PASS: JAR id/version/target/license, ZIP integrity and {nested_count} nested dependencies")


if __name__ == "__main__":
    main()
