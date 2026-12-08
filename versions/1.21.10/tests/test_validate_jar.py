import importlib.util
import io
import json
import tempfile
import unittest
import zipfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("validate_jar", ROOT / "scripts" / "validate-jar.py")
validator = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(validator)


class ValidateJarTests(unittest.TestCase):
    def create_jar(self, path, metadata=None, extra_entries=None):
        metadata = metadata or {
            "id": "ultramarine", "version": "0.7.0.2fixed", "license": "BSD-3-Clause AND CC-BY-NC-4.0",
            "depends": {"minecraft": "1.21.10", "java": ">=21", "fabricloader": ">=0.20.1"},
            "suggests": {"roughlyenoughitems": "*", "jade": "*"},
            "mixins": ["ultramarine.mixins.json"]
        }
        entries = {
            "ultramarine.mixins.json": json.dumps({"refmap": "ultramarine.refmap.json"}),
            "ultramarine.refmap.json": json.dumps({"mappings": {}}),
        }
        entries.update(extra_entries or {})
        with zipfile.ZipFile(path, "w") as jar:
            jar.writestr("fabric.mod.json", json.dumps(metadata))
            for name in ("LICENSE", "LICENSE-UPSTREAM", "NOTICE.md", "CREDITS.md", "THIRD_PARTY_NOTICES.md"):
                jar.writestr(name, "notice")
            for name, data in entries.items():
                jar.writestr(name, data)

    def test_accepts_valid_jar_with_optional_integrations(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            self.create_jar(path)
            self.assertEqual([], validator.validate(path))

    def test_rejects_required_or_bundled_optional_integrations(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            metadata = {"id": "ultramarine", "version": "0.7.0.2fixed", "license": "BSD-3-Clause AND CC-BY-NC-4.0",
                        "depends": {"minecraft": "1.21.10", "java": ">=21", "roughlyenoughitems": "*"},
                        "suggests": {"jade": "*"}}
            self.create_jar(path, metadata, {"me/shedaniel/rei/api/RecipeDisplay.class": b"class"})
            issues = validator.validate(path)
            self.assertTrue(any("optional" in issue.lower() or "bundled" in issue.lower() for issue in issues))

    def test_rejects_wrong_versions_and_missing_notices(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            metadata = {"id": "ultramarine", "version": "0.7.0.1", "license": "BSD-3-Clause",
                        "depends": {"minecraft": "1.20.1", "java": ">=17"}, "suggests": {}}
            self.create_jar(path, metadata)
            # Build a second archive without one required notice.
            path2 = Path(tmp) / "missing-notice.jar"
            with zipfile.ZipFile(path, "r") as source, zipfile.ZipFile(path2, "w") as target:
                for item in source.infolist():
                    if item.filename != "NOTICE.md":
                        target.writestr(item, source.read(item.filename))
            issues = validator.validate(path2)
            self.assertTrue(any("1.21.10" in issue for issue in issues))
            self.assertTrue(any("0.7.0.2fixed" in issue for issue in issues))
            self.assertTrue(any("NOTICE.md" in issue for issue in issues))

    def test_rejects_optional_integration_nested_in_jar_in_jar(self):
        with tempfile.TemporaryDirectory() as tmp:
            nested = io.BytesIO()
            with zipfile.ZipFile(nested, "w") as embedded:
                embedded.writestr("fabric.mod.json", json.dumps({"id": "jade"}))
            metadata = {
                "id": "ultramarine", "version": "0.7.0.2fixed", "license": "BSD-3-Clause AND CC-BY-NC-4.0",
                "depends": {"minecraft": "1.21.10", "java": ">=21"},
                "suggests": {"roughlyenoughitems": "*", "jade": "*"},
                "jars": [{"file": "META-INF/jars/jade-99.jar"}],
            }
            path = Path(tmp) / "mod.jar"
            self.create_jar(path, metadata, {"META-INF/jars/jade-99.jar": nested.getvalue()})
            issues = validator.validate(path)
            self.assertTrue(any("jade" in issue.lower() and "bundled" in issue.lower() for issue in issues))

    def test_rejects_minecraft_version_that_only_contains_target_as_substring(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "wrong-minecraft.jar"
            metadata = {
                "id": "ultramarine", "version": "0.7.0.2fixed", "license": "BSD-3-Clause AND CC-BY-NC-4.0",
                "depends": {"minecraft": "1.21.60", "java": ">=21"},
                "suggests": {"roughlyenoughitems": "*", "jade": "*"},
            }
            self.create_jar(path, metadata)
            issues = validator.validate(path)
            self.assertTrue(any("Minecraft dependency 1.21.10" in issue for issue in issues))

    def test_rejects_missing_declared_mixin_refmap(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "missing-refmap.jar"
            self.create_jar(path)
            with zipfile.ZipFile(path, "r") as source:
                entries = {name: source.read(name) for name in source.namelist()
                           if name != "ultramarine.refmap.json"}
            with zipfile.ZipFile(path, "w") as archive:
                for name, data in entries.items():
                    archive.writestr(name, data)
            issues = validator.validate(path)
            self.assertTrue(any("ultramarine.refmap.json" in issue for issue in issues))

    def test_rejects_shared_pack_metadata(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            self.create_jar(path, extra_entries={"pack.mcmeta": "{}"})
            self.assertTrue(any("pack.mcmeta" in issue for issue in validator.validate(path)))

    def test_rejects_vanilla_brick_recipe_override(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "brick-override.jar"
            self.create_jar(path, extra_entries={"data/minecraft/recipe/brick.json": b"{}"})
            issues = validator.validate(path)
            self.assertTrue(any("minecraft:brick" in issue for issue in issues))


if __name__ == "__main__":
    unittest.main()


