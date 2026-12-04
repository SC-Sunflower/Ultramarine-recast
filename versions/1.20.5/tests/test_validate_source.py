import importlib.util
import json
import tempfile
import unittest
from pathlib import Path


SCRIPT_PATH = Path(__file__).resolve().parents[1] / "scripts" / "validate-source.py"
SPEC = importlib.util.spec_from_file_location("validate_source", SCRIPT_PATH)
VALIDATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(VALIDATOR)


class ValidateSourceTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        resources = self.root / "src/main/resources"
        (resources / "assets/ultramarine/models/block").mkdir(parents=True)
        (resources / "assets/ultramarine/textures/block").mkdir(parents=True)
        (resources / "data/ultramarine/recipes").mkdir(parents=True)
        (resources / "data/minecraft/recipes").mkdir(parents=True)
        (resources / "fabric.mod.json").write_text(
            json.dumps(
                {
                    "schemaVersion": 1,
                    "id": "ultramarine",
                    "version": "0.7.0.2fixed",
                    "depends": {"minecraft": "1.20.5", "java": ">=21"},
                }
            ),
            encoding="utf-8",
        )
        (resources / "pack.mcmeta").write_text(
            json.dumps({"pack": {"pack_format": 32}}), encoding="utf-8"
        )
        (resources / "assets/ultramarine/models/block/test.json").write_text(
            json.dumps({"textures": {"all": "ultramarine:block/test"}}),
            encoding="utf-8",
        )
        (resources / "assets/ultramarine/textures/block/test.png").write_bytes(
            b"test texture placeholder"
        )
        (resources / "data/ultramarine/recipes/test.json").write_text(
            json.dumps(
                {
                    "type": "minecraft:crafting_shapeless",
                    "ingredients": [{"item": "minecraft:book"}],
                    "result": {
                        "id": "minecraft:potion",
                        "count": 1,
                        "components": {
                            "minecraft:potion_contents": {"potion": "minecraft:healing"}
                        },
                    },
                }
            ),
            encoding="utf-8",
        )

    def tearDown(self):
        self.temp.cleanup()

    def test_rejects_vanilla_brick_recipe_override(self):
        recipe = self.root / "src/main/resources/data/minecraft/recipes/brick.json"
        recipe.parent.mkdir(parents=True, exist_ok=True)
        recipe.write_text(json.dumps({"type": "minecraft:crafting_shapeless"}), encoding="utf-8")

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("data/minecraft/recipes/brick.json" in error.replace(chr(92), "/") for error in errors))

    def test_rejects_vanilla_brick_advancement_override(self):
        advancement = self.root / "src/main/resources/data/minecraft/advancements/recipes/misc/brick.json"
        advancement.parent.mkdir(parents=True, exist_ok=True)
        advancement.write_text(json.dumps({"parent": "minecraft:recipes/root"}), encoding="utf-8")

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("data/minecraft/advancements/recipes/misc/brick.json" in error.replace(chr(92), "/") for error in errors))

    def test_accepts_exact_fabric_1205_project_with_valid_local_model_refs(self):
        self.assertEqual(VALIDATOR.validate_project(self.root), [])

    def test_rejects_wrong_minecraft_version(self):
        metadata_path = self.root / "src/main/resources/fabric.mod.json"
        metadata = json.loads(metadata_path.read_text(encoding="utf-8"))
        metadata["depends"]["minecraft"] = "1.21.1"
        metadata_path.write_text(json.dumps(metadata), encoding="utf-8")

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("minecraft" in error.lower() for error in errors))

    def test_rejects_java_runtime_below_21(self):
        metadata_path = self.root / "src/main/resources/fabric.mod.json"
        metadata = json.loads(metadata_path.read_text(encoding="utf-8"))
        metadata["depends"]["java"] = ">=17"
        metadata_path.write_text(json.dumps(metadata), encoding="utf-8")

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("java" in error.lower() for error in errors))

    def test_rejects_invalid_json(self):
        (self.root / "src/main/resources/data/ultramarine/recipes/bad.json").write_text(
            "{bad", encoding="utf-8"
        )

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("invalid json" in error.lower() for error in errors))

    def test_rejects_unconverted_121_recipe_directory(self):
        recipes = self.root / "src/main/resources/data/ultramarine/recipe"
        recipes.mkdir()
        (recipes / "bad.json").write_text("{}", encoding="utf-8")

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("recipe" in error.lower() for error in errors))

    def test_rejects_pre_component_item_stack_recipe_result(self):
        recipe_path = self.root / "src/main/resources/data/ultramarine/recipes/test.json"
        recipe = json.loads(recipe_path.read_text(encoding="utf-8"))
        recipe["result"] = {"item": "minecraft:potion", "tag": {"Potion": "minecraft:healing"}}
        recipe_path.write_text(json.dumps(recipe), encoding="utf-8")

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("component" in error.lower() or "result.id" in error.lower() for error in errors))

    def test_rejects_string_recipe_result(self):
        recipe_path = self.root / "src/main/resources/data/minecraft/recipes/legacy.json"
        recipe_path.write_text(
            json.dumps(
                {
                    "type": "minecraft:stonecutting",
                    "ingredient": {"item": "minecraft:stone"},
                    "result": "minecraft:stone",
                }
            ),
            encoding="utf-8",
        )

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("result" in error.lower() for error in errors))

    def test_rejects_missing_ultramarine_texture_reference(self):
        texture = self.root / "src/main/resources/assets/ultramarine/textures/block/test.png"
        texture.unlink()

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("texture" in error.lower() for error in errors))

    def test_rejects_required_optional_integration(self):
        metadata_path = self.root / "src/main/resources/fabric.mod.json"
        metadata = json.loads(metadata_path.read_text(encoding="utf-8"))
        metadata["depends"]["rei"] = "*"
        metadata_path.write_text(json.dumps(metadata), encoding="utf-8")

        errors = VALIDATOR.validate_project(self.root)

        self.assertTrue(any("optional" in error.lower() for error in errors))


if __name__ == "__main__":
    unittest.main()
