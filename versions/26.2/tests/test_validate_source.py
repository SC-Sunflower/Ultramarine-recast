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
    def test_optional_cobalt_recipe_and_unlock_require_a_common_ingot_tag(self):
        data = ROOT / "src/main/resources/data/ultramarine"
        for directory in ("recipe", "advancement/recipes/misc"):
            path = data / directory / "cobalt_dust_compat.json"
            document = json.loads(path.read_bytes())
            self.assertIn(
                {"condition": "fabric:tags_populated", "registry": "minecraft:item", "values": ["c:ingots/cobalt"]},
                document.get("fabric:load_conditions", []),
                path,
            )

    def test_targets_minecraft_26_2_and_its_resource_counts(self):
        self.assertEqual("26.2", validator.EXPECTED_MC)
        self.assertEqual(25, validator.EXPECTED_JAVA)
        self.assertEqual(659, validator.EXPECTED_ITEM_DEFINITIONS)
        self.assertEqual(">=0.161.0+26.2", validator.EXPECTED_FABRIC_API_MIN)

    def test_rejects_vanilla_brick_recipe_override(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            recipe = resources / "data/minecraft/recipe/brick.json"
            recipe.parent.mkdir(parents=True)
            recipe.write_text(json.dumps({"type": "minecraft:crafting_shapeless"}), encoding="utf-8")

            issues = validator.validate(root)

            self.assertTrue(any("data/minecraft/recipe/brick.json" in issue.replace("\\", "/") for issue in issues))

    def test_rejects_vanilla_brick_advancement_override(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            advancement = resources / "data/minecraft/advancement/recipes/misc/brick.json"
            advancement.parent.mkdir(parents=True)
            advancement.write_text(json.dumps({"criteria": {}}), encoding="utf-8")

            issues = validator.validate(root)

            self.assertTrue(any("data/minecraft/advancement/recipes/misc/brick.json" in issue.replace("\\", "/") for issue in issues))

    def make_project(self, root):
        resources = root / "src" / "main" / "resources"
        items = resources / "assets" / "ultramarine" / "items"
        models = resources / "assets" / "ultramarine" / "models" / "item"
        blocks = resources / "assets" / "ultramarine" / "models" / "block"
        recipes = resources / "data" / "ultramarine" / "recipe"
        advancements = resources / "data" / "ultramarine" / "advancement" / "recipes"
        loot = resources / "data" / "ultramarine" / "loot_table" / "blocks"
        configured_features = resources / "data" / "ultramarine" / "worldgen" / "configured_feature"
        placed = resources / "data" / "ultramarine" / "worldgen" / "placed_feature"
        items.mkdir(parents=True)
        models.mkdir(parents=True)
        blocks.mkdir(parents=True)
        recipes.mkdir(parents=True)
        advancements.mkdir(parents=True)
        loot.mkdir(parents=True)
        configured_features.mkdir(parents=True)
        placed.mkdir(parents=True)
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
        (advancements / "recipe.json").write_text(json.dumps({
            "criteria": {
                "has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "minecraft:stone"}]}},
                "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": "ultramarine:recipe"}},
            }
        }), encoding="utf-8")
        (loot / "abacus.json").write_text(json.dumps({"pools": [{"entries": [{
            "type": "minecraft:item", "name": "ultramarine:abacus",
            "conditions": [{"condition": "minecraft:block_state_property", "block": "ultramarine:abacus"}],
            "functions": [{"function": "minecraft:set_count", "count": 1}],
        }]}]}), encoding="utf-8")
        (configured_features / "ore.json").write_text(json.dumps({"type": "minecraft:ore", "config": {"size": 3, "targets": [{"state": {"Name": "ultramarine:abacus"}, "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"}}], "discard_chance_on_air_exposure": 0.0}}), encoding="utf-8")
        (placed / "ore_placed.json").write_text(json.dumps({"feature": "ultramarine:ore", "placement": [{"type": "minecraft:biome"}]}), encoding="utf-8")
        metadata = {
            "id": "ultramarine", "version": "${mod_version}",
            "depends": {"minecraft": "26.2", "java": ">=25", "fabricloader": ">=0.20.1", "fabric-api": ">=${fabric_api_version}"},
        }
        (resources / "fabric.mod.json").write_text(json.dumps(metadata), encoding="utf-8")
        (root / "gradle.properties").write_text(
            "minecraft_version=26.2\nmod_version=0.7.0.2fixed\nfabric_api_version=0.161.0+26.2\njava_version=25\njava_toolchain=25\n",
            encoding="utf-8",
        )
        trades = resources / "data" / "ultramarine" / "villager_trade"
        trades.mkdir(parents=True)
        trade_names = [f"trade_{index:02d}" for index in range(validator.EXPECTED_TRADES)]
        trade_layout = {
            "cook/1": 5, "cook/2": 4, "cook/3": 5, "cook/4": 7, "cook/5": 3,
            "mason/4": 2, "mason/5": 1, "toolsmith/4": 1, "toolsmith/5": 1,
            "farmer/3": 3, "farmer/4": 1, "librarian/4": 1, "librarian/5": 1,
            "cleric/5": 1, "wandering_trader/uncommon": 5,
        }
        trade_ids = {}
        index = 0
        for group, count in trade_layout.items():
            profession, level = group.split("/", 1)
            custom_profession = profession == "cook"
            namespace = "ultramarine" if custom_profession else "minecraft"
            values = []
            for _ in range(count):
                name = trade_names[index]
                index += 1
                if profession == "wandering_trader":
                    relative_id = f"{profession}/{name}"
                    trade_path = resources / "data" / "ultramarine" / "villager_trade" / profession / f"{name}.json"
                else:
                    relative_id = f"{profession}/{level}/{name}"
                    trade_path = resources / "data" / "ultramarine" / "villager_trade" / profession / level / f"{name}.json"
                trade_path.parent.mkdir(parents=True, exist_ok=True)
                trade_path.write_text(json.dumps({
                    "wants": {"id": "minecraft:emerald", "count": 2},
                    "gives": {"id": "ultramarine:item_000"},
                    "max_uses": 4, "reputation_discount": 0.05, "xp": 3,
                }), encoding="utf-8")
                values.append(f"ultramarine:{relative_id}")
                trade_ids[name] = relative_id
            tag = resources / "data" / namespace / "tags" / "villager_trade" / profession / f"level_{level}.json"
            if profession == "wandering_trader":
                tag = resources / "data/minecraft/tags/villager_trade/wandering_trader/uncommon.json"
            tag.parent.mkdir(parents=True, exist_ok=True)
            tag.write_text(json.dumps({"values": values}), encoding="utf-8")
        for level in range(1, validator.EXPECTED_COOK_TRADE_SETS + 1):
            trade_set = resources / "data/ultramarine/trade_set/cook" / f"level_{level}.json"
            trade_set.parent.mkdir(parents=True, exist_ok=True)
            trade_set.write_text(json.dumps({
                "amount": 2.0, "random_sequence": f"ultramarine:trade_set/cook/level_{level}",
                "trades": f"#ultramarine:cook/level_{level}",
            }), encoding="utf-8")
        return resources

    def test_accepts_java25_mod_with_complete_26_2_item_definitions(self):
        with tempfile.TemporaryDirectory() as tmp:
            resources = self.make_project(Path(tmp))
            self.assertEqual([], validator.validate(Path(tmp)))
            self.assertFalse((resources / "pack.mcmeta").exists())

    def test_rejects_missing_26_2_item_definition(self):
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

    def test_rejects_unresolved_26_2_item_model(self):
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
            trade = resources / "data/ultramarine/villager_trade/cook/1/trade_00.json"
            data = json.loads(trade.read_text(encoding="utf-8"))
            data["additional_wants"] = {"id": "minecraft:emerald", "count": 0}
            trade.write_text(json.dumps(data), encoding="utf-8")
            self.assertTrue(any("additional_wants.count" in issue for issue in validator.validate(root)))

    def test_farmer_bamboo_tea_basket_trade_keeps_its_additional_emerald_cost(self):
        trade = ROOT / "src/main/resources/data/ultramarine/villager_trade/farmer/4/farmer_bamboo_tea_basket.json"
        data = json.loads(trade.read_text(encoding="utf-8"))
        self.assertEqual(
            {"id": "minecraft:emerald", "count": 20},
            data.get("additional_wants"),
        )

    def test_rejects_26_3_recipe_unlocked_key(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            advancement = resources / "data/ultramarine/advancement/recipes/recipe.json"
            data = json.loads(advancement.read_text(encoding="utf-8"))
            data["criteria"]["has_the_recipe"]["conditions"] = {"recipes": "ultramarine:recipe"}
            advancement.write_text(json.dumps(data), encoding="utf-8")
            self.assertTrue(any("recipe_unlocked" in issue for issue in validator.validate(root)))

    def test_rejects_legacy_array_item_predicate(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            advancement = resources / "data/ultramarine/advancement/recipes/recipe.json"
            data = json.loads(advancement.read_text(encoding="utf-8"))
            data["criteria"]["has_item"]["conditions"]["items"][0]["items"] = ["minecraft:stone"]
            advancement.write_text(json.dumps(data), encoding="utf-8")
            self.assertTrue(any("ItemPredicate" in issue for issue in validator.validate(root)))

    def test_rejects_26_3_loot_condition_and_modifier(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            loot = resources / "data/ultramarine/loot_table/blocks/abacus.json"
            data = json.loads(loot.read_text(encoding="utf-8"))
            data["pools"][0]["entries"][0] = {
                "type": "minecraft:item", "name": "ultramarine:abacus",
                "condition": {"type": "minecraft:match_block", "blocks": "ultramarine:abacus"},
                "modifier": [{"type": "minecraft:set_count", "count": 1}],
            }
            loot.write_text(json.dumps(data), encoding="utf-8")
            issues = validator.validate(root)
            self.assertTrue(any("conditions" in issue and "abacus.json" in issue for issue in issues))
            self.assertTrue(any("functions" in issue and "abacus.json" in issue for issue in issues))

    def test_rejects_incomplete_loot_conversions(self):
        for entry in (
            {"type": "minecraft:item", "condition": "minecraft:tool/can_silk_touch"},
            {"conditions": {"condition": "minecraft:match_tool"}},
            {"conditions": [{"type": "minecraft:match_tool"}]},
            {"functions": [{"type": "minecraft:set_count", "count": 2}]},
            {"conditions": [{"condition": "minecraft:inverted", "term": {"type": "minecraft:match_tool"}}]},
            {"conditions": [{"condition": "minecraft:block_state_property", "blocks": "ultramarine:abacus"}]},
            {"conditions": [{"condition": "minecraft:match_block", "blocks": "ultramarine:abacus"}]},
        ):
            with self.subTest(entry=entry):
                issues = []
                validator._validate_loot_schema("fixture.json", {"pools": [{"entries": [entry]}]}, issues)
                self.assertTrue(issues, entry)

    def test_26_2_block_and_entity_loot_uses_valid_conditions_and_functions(self):
        directory = ROOT / "src/main/resources/data/ultramarine/loot_table"
        for relative in ("blocks/painting_scroll.json", "blocks/jade_ore.json", "blocks/bamboo_mat_slab.json",
                         "blocks/blue_and_white_porcelain_bowl.json", "entities/fox.json"):
            path = directory / relative
            issues = []
            validator._validate_loot_schema(path, json.loads(path.read_bytes()), issues)
            self.assertEqual([], issues, path)

    def test_rejects_configured_feature_without_required_config(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            feature = resources / "data/ultramarine/worldgen/configured_feature/ore.json"
            feature.write_text(json.dumps({
                "type": "minecraft:ore", "size": 3,
                "targets": [{"state": "ultramarine:abacus", "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"}}],
            }), encoding="utf-8")
            issues = validator.validate(root)
            self.assertTrue(any("config object" in issue for issue in issues))

    def test_rejects_unresolved_26_2_placed_feature_reference(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            resources = self.make_project(root)
            placed = resources / "data/ultramarine/worldgen/placed_feature/ore_placed.json"
            data = json.loads(placed.read_text(encoding="utf-8"))
            data["feature"] = "ultramarine:missing_ore"
            placed.write_text(json.dumps(data), encoding="utf-8")
            self.assertTrue(any("placed feature references missing" in issue for issue in validator.validate(root)))


if __name__ == "__main__":
    unittest.main()
