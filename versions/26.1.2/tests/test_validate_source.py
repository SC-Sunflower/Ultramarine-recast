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
    def test_rejects_vanilla_brick_recipe_and_advancement_collisions(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            recipe = resources / "data" / "minecraft" / "recipe" / "brick.json"
            recipe.parent.mkdir(parents=True)
            recipe.write_text("{}", encoding="utf-8")
            advancement = resources / "data" / "minecraft" / "advancement" / "recipes" / "misc" / "brick.json"
            advancement.parent.mkdir(parents=True)
            advancement.write_text("{}", encoding="utf-8")

            issues = validator.validate(root)

            collisions = [issue for issue in issues if "Vanilla brick recipe collision" in issue]
            self.assertEqual(2, len(collisions))

    def make_project(self, root):
        resources = root / "src" / "main" / "resources"
        items = resources / "assets" / "ultramarine" / "items"
        models = resources / "assets" / "ultramarine" / "models" / "item"
        blocks = resources / "assets" / "ultramarine" / "models" / "block"
        recipes = resources / "data" / "ultramarine" / "recipe"
        items.mkdir(parents=True)
        models.mkdir(parents=True)
        blocks.mkdir(parents=True)
        recipes.mkdir(parents=True)
        for index in range(validator.EXPECTED_ITEM_DEFINITIONS):
            name = f"item_{index:03d}"
            (items / f"{name}.json").write_text(
                json.dumps({"model": {"type": "minecraft:model", "model": f"ultramarine:item/{name}"}}),
                encoding="utf-8",
            )
            (models / f"{name}.json").write_text(json.dumps({"parent": "minecraft:item/generated"}), encoding="utf-8")
        (blocks / "abacus.json").write_text(json.dumps({"textures": {"all": "ultramarine:block/abacus"}}), encoding="utf-8")
        (resources / "assets" / "ultramarine" / "textures" / "block").mkdir(parents=True)
        (resources / "assets" / "ultramarine" / "textures" / "block" / "abacus.png").write_bytes(b"png")
        metadata = {
            "id": "ultramarine", "version": "${mod_version}",
            "depends": {"minecraft": "26.1.2", "java": ">=25", "fabricloader": ">=0.20.1", "fabric-api": ">=${fabric_api_version}"},
        }
        (resources / "fabric.mod.json").write_text(json.dumps(metadata), encoding="utf-8")
        (root / "gradle.properties").write_text(
            "minecraft_version=26.1.2\nmod_version=0.7.0.2fixed\nfabric_api_version=0.155.3+26.1.2\njava_version=25\njava_toolchain=25\n",
            encoding="utf-8",
        )
        trades = resources / "data" / "ultramarine" / "villager_trade"
        trades.mkdir(parents=True)
        trade_names = [f"trade_{index:02d}" for index in range(validator.EXPECTED_TRADES)]
        for name in trade_names:
            (trades / f"{name}.json").write_text(json.dumps({
                "wants": {"id": "minecraft:emerald", "count": 2},
                "gives": {"id": "ultramarine:item_000"},
                "max_uses": 4, "reputation_discount": 0.05, "xp": 3,
            }), encoding="utf-8")
        tag_keys = [
            ("ultramarine", "cook", str(level)) for level in range(1, 6)
        ] + [
            ("minecraft", profession, level)
            for profession, levels in {
                "mason": ("4", "5"), "toolsmith": ("4", "5"),
                "farmer": ("3", "4"), "librarian": ("4", "5"),
                "cleric": ("5",), "wandering_trader": ("uncommon",),
            }.items() for level in levels
        ]
        for index, (namespace, profession, level) in enumerate(tag_keys):
            tag = resources / "data" / namespace / "tags" / "villager_trade" / profession / f"{level}.json"
            tag.parent.mkdir(parents=True, exist_ok=True)
            tag.write_text(json.dumps({"values": [f"ultramarine:{trade_names[index]}"]}), encoding="utf-8")
        for level in range(1, validator.EXPECTED_COOK_TRADE_SETS + 1):
            trade_set = resources / "data/ultramarine/trade_set/cook" / f"{level}.json"
            trade_set.parent.mkdir(parents=True, exist_ok=True)
            trade_set.write_text(json.dumps({
                "amount": 2.0, "random_sequence": f"ultramarine:cook/{level}",
                "trades": f"#ultramarine:cook/{level}",
            }), encoding="utf-8")
        return resources

    def test_accepts_java25_mod_with_complete_26_1_item_definitions(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            self.assertEqual([], validator.validate(Path(tmp)))
            self.assertFalse((resources / "pack.mcmeta").exists())

    def test_rejects_stale_higher_fabric_api_floor(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            metadata_file = resources / "fabric.mod.json"
            metadata = json.loads(metadata_file.read_text(encoding="utf-8"))
            metadata["depends"]["fabric-api"] = ">=0.155.4+26.1.2"
            metadata_file.write_text(json.dumps(metadata), encoding="utf-8")

            issues = validator.validate(root)

            self.assertTrue(any("Expected Fabric API dependency >=0.155.3+26.1.2" in issue for issue in issues))

    def test_rejects_missing_26_1_item_definition(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            (resources / "assets/ultramarine/items/item_658.json").unlink()
            issues = validator.validate(root)
            self.assertTrue(any("659" in issue for issue in issues))

    def test_rejects_pack_mcmeta_that_confuses_resource_and_data_formats(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            (resources / "pack.mcmeta").write_text(json.dumps({"pack": {"min_format": [84, 0], "max_format": [101, 1]}}), encoding="utf-8")
            self.assertTrue(any("shared pack.mcmeta" in issue for issue in validator.validate(root)))

    def test_rejects_unresolved_26_1_item_model(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            item = resources / "assets/ultramarine/items/item_000.json"
            item.write_text(json.dumps({"model": {"type": "minecraft:model", "model": "ultramarine:block/missing"}}), encoding="utf-8")
            self.assertTrue(any("Missing Ultramarine item model" in issue for issue in validator.validate(root)))

    def test_rejects_pre_26_plural_item_tag_path(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            plural = resources / "data/ultramarine/tags/items/marker.json"
            plural.parent.mkdir(parents=True)
            plural.write_text("{}", encoding="utf-8")
            self.assertTrue(any("plural" in issue.lower() for issue in validator.validate(root)))

    def test_rejects_trade_tags_that_replace_vanilla_offers(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            tag = resources / "data/minecraft/tags/villager_trade/mason/4.json"
            tag.write_text(json.dumps({"replace": True, "values": ["ultramarine:trade_00"]}), encoding="utf-8")
            self.assertTrue(any("must merge" in issue for issue in validator.validate(root)))

    def test_rejects_trade_tag_reference_without_offer_data(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            tag = resources / "data/ultramarine/tags/villager_trade/cook/1.json"
            tag.write_text(json.dumps({"values": ["ultramarine:missing_offer"]}), encoding="utf-8")
            self.assertTrue(any("missing custom trade" in issue for issue in validator.validate(root)))

    def test_rejects_trade_with_invalid_additional_wants(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            trade = resources / "data/ultramarine/villager_trade/trade_00.json"
            data = json.loads(trade.read_text(encoding="utf-8"))
            data["additional_wants"] = {"id": "minecraft:emerald", "count": 0}
            trade.write_text(json.dumps(data), encoding="utf-8")
            self.assertTrue(any("additional_wants.count" in issue for issue in validator.validate(root)))

    def test_farmer_bamboo_tea_basket_trade_keeps_its_additional_emerald_cost(self):
        trade = ROOT / "src/main/resources/data/ultramarine/villager_trade/farmer_bamboo_tea_basket.json"
        data = json.loads(trade.read_text(encoding="utf-8"))
        self.assertEqual(
            {"id": "minecraft:emerald", "count": 20},
            data.get("additional_wants"),
        )


if __name__ == "__main__":
    unittest.main()
