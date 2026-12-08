import importlib.util
import json
import tempfile
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("validate_source", ROOT / "scripts" / "validate-source.py")
validator = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(validator)


class ValidateSourceTests(unittest.TestCase):
    def test_tracks_1_21_11_resource_and_data_pack_formats_separately(self):
        self.assertEqual(75, validator.EXPECTED_RESOURCE_PACK_FORMAT)
        self.assertEqual(94, validator.EXPECTED_DATA_PACK_FORMAT)
        self.assertEqual(1, validator.EXPECTED_DATA_PACK_FORMAT_MINOR)

    def make_project(self, root):
        resources = root / "src" / "main" / "resources"
        (resources / "assets" / "ultramarine" / "textures" / "block").mkdir(parents=True)
        (resources / "assets" / "ultramarine" / "models" / "block").mkdir(parents=True)
        (resources / "data" / "ultramarine" / "recipe").mkdir(parents=True)
        (resources / "assets" / "ultramarine" / "textures" / "block" / "stone.png").write_bytes(b"png")
        (resources / "assets" / "ultramarine" / "models" / "block" / "stone.json").write_text(
            json.dumps({"textures": {"all": "ultramarine:block/stone"}}), encoding="utf-8"
        )
        (resources / "assets" / "ultramarine" / "blockstates.json").write_text("{}", encoding="utf-8")
        metadata = {"version": "${mod_version}", "depends": {"minecraft": "1.21.11", "java": ">=21"}}
        (resources / "fabric.mod.json").write_text(json.dumps(metadata), encoding="utf-8")
        return resources

    def test_accepts_1_21_11_singular_resource_layout_without_shared_pack_metadata(self):
        with tempfile.TemporaryDirectory() as tmp:
            self.make_project(Path(tmp))
            self.assertEqual([], validator.validate(Path(tmp)))

    def test_rejects_shared_pack_metadata_with_resource_and_data_formats(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            (resources / "pack.mcmeta").write_text(json.dumps({"pack": {"min_format": [75, 0], "max_format": [75, 0]}}), encoding="utf-8")
            self.assertTrue(any("shared pack.mcmeta" in issue for issue in validator.validate(Path(tmp))))

    def test_rejects_plural_1_20_resource_directories(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            (resources / "data" / "ultramarine" / "recipes").mkdir()
            (resources / "data" / "ultramarine" / "recipes" / "marker.json").write_text("{}", encoding="utf-8")
            self.assertTrue(any("plural" in issue.lower() for issue in validator.validate(Path(tmp))))

    def test_rejects_vanilla_brick_recipe_override(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            brick_recipe = resources / "data" / "minecraft" / "recipe" / "brick.json"
            brick_recipe.parent.mkdir(parents=True)
            brick_recipe.write_text("{}", encoding="utf-8")
            self.assertTrue(any("minecraft:brick" in issue for issue in validator.validate(Path(tmp))))

    def test_rejects_vanilla_brick_recipe_advancement_override(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            advancement = resources / "data" / "minecraft" / "advancement" / "recipes" / "misc" / "brick.json"
            advancement.parent.mkdir(parents=True)
            advancement.write_text("{}", encoding="utf-8")
            self.assertTrue(any("minecraft:brick" in issue for issue in validator.validate(Path(tmp))))

    def test_rejects_unresolved_ultramarine_texture(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            model = resources / "assets" / "ultramarine" / "models" / "block" / "stone.json"
            model.write_text(json.dumps({"textures": {"all": "ultramarine:block/missing"}}), encoding="utf-8")
            self.assertTrue(any("missing" in issue.lower() for issue in validator.validate(Path(tmp))))

    def test_rejects_item_definition_with_unresolved_model(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            item_definition = resources / "assets" / "ultramarine" / "items" / "stone.json"
            item_definition.parent.mkdir(parents=True)
            item_definition.write_text(
                json.dumps({"model": {"type": "minecraft:model", "model": "ultramarine:item/missing"}}),
                encoding="utf-8",
            )

            self.assertTrue(any("missing" in issue.lower() for issue in validator.validate(Path(tmp))))

    def test_rejects_model_format_version_newer_than_target(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            model = resources / "assets" / "ultramarine" / "models" / "block" / "stone.json"
            model.write_text(json.dumps({"format_version": "1.21.12"}), encoding="utf-8")
            issues = validator.validate(Path(tmp))
            self.assertTrue(any("format_version" in issue and "1.21.12" in issue for issue in issues))

    def test_rejects_pack_mcmeta_and_neoforge_paths(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            (resources / "pack.mcmeta").write_text(json.dumps({"pack": {"pack_format": 15}}), encoding="utf-8")
            (resources / "data" / "ultramarine" / "neoforge").mkdir()
            (resources / "data" / "ultramarine" / "neoforge" / "marker.json").write_text("{}", encoding="utf-8")
            issues = validator.validate(Path(tmp))
            self.assertTrue(any("shared pack.mcmeta" in issue for issue in issues))
            self.assertTrue(any("NeoForge" in issue for issue in issues))

    def test_ignores_generated_resources_outside_the_configured_source_set(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            self.make_project(root)
            generated = root / "src" / "generated" / "resources"
            generated_neoforge_file = generated / "data" / "ultramarine" / "neoforge" / "marker.json"
            generated_neoforge_file.parent.mkdir(parents=True)
            generated_neoforge_file.write_text("not json", encoding="utf-8")

            self.assertEqual([], validator.validate(root))


if __name__ == "__main__":
    unittest.main()


