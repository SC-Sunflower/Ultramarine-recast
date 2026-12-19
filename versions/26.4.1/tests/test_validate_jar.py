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


def java25_class():
    return b"\xca\xfe\xba\xbe\x00\x00\x00\x45\x00\x01"


class ValidateJarTests(unittest.TestCase):
    def test_validator_targets_minecraft_26_4_1_java25_artifacts(self):
        self.assertEqual("26.4.1", validator.EXPECTED_MC)
        self.assertEqual(69, validator.EXPECTED_CLASS_MAJOR)
        self.assertEqual(">=0.170.0+26.4.1", validator.EXPECTED_FABRIC_API_MIN)

    def create_jar(self, path, metadata=None, extra_entries=None, class_bytes=None):
        metadata = metadata or {
            "id": "ultramarine", "version": "0.7.0.3", "license": "BSD-3-Clause AND CC-BY-NC-4.0",
            "depends": {"minecraft": "26.4.1", "java": ">=25", "fabricloader": ">=0.20.1", "fabric-api": ">=0.170.0+26.4.1"},
            "suggests": {"roughlyenoughitems": "*", "jade": "*"},
        }
        with zipfile.ZipFile(path, "w") as jar:
            jar.writestr("fabric.mod.json", json.dumps(metadata))
            for name in ("LICENSE", "LICENSE-UPSTREAM", "NOTICE.md", "CREDITS.md", "THIRD_PARTY_NOTICES.md"):
                jar.writestr(name, "notice")
            jar.writestr("com/voxelutopia/ultramarine/Ultramarine.class", class_bytes or java25_class())
            for index in range(validator.EXPECTED_ITEM_DEFINITIONS):
                item = f"item_{index:03d}.json"
                jar.writestr(f"assets/ultramarine/items/{item}", json.dumps({"model": {"type": "minecraft:model", "model": f"ultramarine:item/item_{index:03d}"}}))
                jar.writestr(f"assets/ultramarine/models/item/{item}", json.dumps({"parent": "minecraft:item/generated"}))
            for name, data in (extra_entries or {}).items():
                jar.writestr(name, data)

    def test_accepts_valid_26_4_1_non_remapped_java25_jar(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            self.create_jar(path)
            self.assertEqual([], validator.validate(path))

    def test_rejects_empty_cobalt_tag_placeholder(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            tag = "data/c/tags/item/ingots/cobalt.json"
            self.create_jar(path, extra_entries={tag: '{"values": []}'})
            self.assertTrue(any(tag in issue for issue in validator.validate(path)))

    def test_rejects_intermediary_java24_classfile(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "old-bytecode.jar"
            wrong_major = b"\xca\xfe\xba\xbe\x00\x00\x00\x44\x00\x01"
            self.create_jar(path, class_bytes=wrong_major)
            self.assertTrue(any("major 69" in issue for issue in validator.validate(path)))

    def test_rejects_wrong_target_and_required_optional_mod(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            metadata = {
                "id": "ultramarine", "version": "0.7.0.3", "license": "BSD-3-Clause",
                "depends": {"minecraft": "26.2", "java": ">=21", "roughlyenoughitems": "*"},
                "suggests": {"jade": "*"},
            }
            self.create_jar(path, metadata)
            issues = validator.validate(path)
            self.assertTrue(any("exact Minecraft" in issue for issue in issues))
            self.assertTrue(any("Java dependency" in issue for issue in issues))
            self.assertTrue(any("roughlyenoughitems" in issue for issue in issues))

    def test_rejects_shared_pack_metadata_and_bundled_optional_integrations(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            self.create_jar(path, extra_entries={"pack.mcmeta": "{}", "snownee/jade/Plugin.class": b"class"})
            issues = validator.validate(path)
            self.assertTrue(any("pack.mcmeta" in issue for issue in issues))
            self.assertTrue(any("Optional integration code is bundled" in issue for issue in issues))

    def test_rejects_optional_integration_nested_in_jar_in_jar(self):
        nested = io.BytesIO()
        with zipfile.ZipFile(nested, "w") as embedded:
            embedded.writestr("fabric.mod.json", json.dumps({"id": "jade"}))
        metadata = {
            "id": "ultramarine", "version": "0.7.0.3", "license": "BSD-3-Clause",
            "depends": {"minecraft": "26.4.1", "java": ">=25", "fabric-api": ">=0.170.0+26.4.1"},
            "suggests": {"roughlyenoughitems": "*", "jade": "*"},
            "jars": [{"file": "META-INF/jars/jade-99.jar"}],
        }
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "mod.jar"
            self.create_jar(path, metadata, {"META-INF/jars/jade-99.jar": nested.getvalue()})
            issues = validator.validate(path)
            self.assertTrue(any("jade" in issue.lower() and "bundled" in issue.lower() for issue in issues))


if __name__ == "__main__":
    unittest.main()
