#!/usr/bin/env python3
"""Validate JSON, internal model/texture references and the built Fabric artifact."""
from __future__ import annotations

import argparse
import ast
import importlib.util
import json
from pathlib import Path


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--jar", type=Path)
    parser.add_argument("--project", type=Path, help="Validate a version project resource tree")
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    project = args.project.resolve() if args.project else root
    resources = project / "src/main/resources"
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
    template_path = resources / "data/ultramarine/tags/items/chisel_templates.json"
    if not template_path.exists():
        template_path = resources / "data/ultramarine/tags/item/chisel_templates.json"
    templates = json.loads(template_path.read_text())
    assert "ultramarine:carved_wool_template" in templates["values"]
    book = json.loads((resources / "data/ultramarine/patchouli_books/tiangong_kaiwu/book.json").read_text(encoding="utf8"))
    assert book["creative_tab"] == "ultramarine:tools_tab", "Patchouli book must use the registered creative tab"
    metadata = json.loads((resources / "fabric.mod.json").read_text(encoding="utf8"))
    assert "fabric-datagen" not in metadata.get("entrypoints", {}), "Release metadata advertises an unconfigured datagen run"
    mixins = json.loads((resources / "ultramarine.mixins.json").read_text())
    assert "PlayerMixin" in mixins["mixins"]
    for path in (root / "scripts").glob("*.py"):
        ast.parse(path.read_text(encoding="utf-8-sig"), filename=str(path))
    print(f"PASS: {len(documents)} JSON files, {count} internal model/texture references, Python syntax")

    if args.jar and project != root:
        parser.error("Use validate-matrix.py for version-project archives")
    if args.jar:
        spec = importlib.util.spec_from_file_location("release_validator", root / "scripts/validate-release.py")
        validator = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(validator)
        nested_count = validator.validate_release(args.jar, root)
        print(f"PASS: release structure, ZIP CRC, license contents and {nested_count} pinned recursive dependencies")


if __name__ == "__main__":
    main()
