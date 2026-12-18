"""Recipe and item-predicate formats used before Minecraft 1.20.5."""
import json
import unittest
from pathlib import Path


VERSIONS = ("1.20", "1.20.1", "1.20.2", "1.20.3", "1.20.4")
ROOT = Path(__file__).resolve().parents[1] / "versions"
DATA = [ROOT / version / "src/main/resources/data/ultramarine" for version in VERSIONS]
RECIPE_TYPES = {"minecraft:stonecutting", "minecraft:smelting", "minecraft:blasting", "minecraft:smoking"}
RESOURCE_ID = r"^(?:[a-z0-9_.-]+:)?[a-z0-9_./-]+$"


class LegacyRecipeDataTests(unittest.TestCase):
    def test_stonecutting_and_cooking_results(self):
        for data in DATA:
            seen = set()
            for path in (data / "recipes").rglob("*.json"):
                recipe = json.loads(path.read_bytes())
                kind = recipe["type"]
                if kind not in RECIPE_TYPES:
                    continue
                seen.add(kind)
                self.assertIsInstance(recipe["result"], str, path)
                self.assertRegex(recipe["result"], RESOURCE_ID, path)
                if kind == "minecraft:stonecutting":
                    self.assertIs(type(recipe["count"]), int, path)
                    self.assertGreater(recipe["count"], 0, path)
            self.assertEqual(seen, RECIPE_TYPES, data)

    def test_stonecutting_retains_multiple_outputs(self):
        for data in DATA:
            for name, expected in (("black_brick_slab_from_stonecutting", 2), ("short_glazed_queti", 4)):
                path = data / "recipes" / f"{name}.json"
                self.assertEqual(json.loads(path.read_bytes()).get("count"), expected, path)

    def test_recipe_unlocks_use_item_arrays_or_tag_ids(self):
        for data in DATA:
            seen = set()
            for path in (data / "advancements/recipes").rglob("*.json"):
                advancement = json.loads(path.read_bytes())
                for criterion in advancement["criteria"].values():
                    if criterion["trigger"] != "minecraft:inventory_changed":
                        continue
                    for predicate in criterion["conditions"]["items"]:
                        if "tag" in predicate:
                            seen.add("tag")
                            self.assertRegex(predicate["tag"], RESOURCE_ID, path)
                        if "items" in predicate:
                            seen.add("items")
                            self.assertIsInstance(predicate["items"], list, path)
                            self.assertTrue(predicate["items"], path)
                            for item in predicate["items"]:
                                self.assertRegex(item, RESOURCE_ID, path)
            self.assertEqual(seen, {"items", "tag"}, data)

    def test_painting_scroll_requires_shears_to_unpack(self):
        for data in DATA:
            path = data / "loot_tables/blocks/painting_scroll.json"
            table = json.loads(path.read_bytes())
            scroll = table["pools"][0]["entries"][0]["children"][0]
            self.assertEqual(scroll["name"], "ultramarine:painting_scroll", path)
            condition = scroll["conditions"][0]
            self.assertEqual(condition["condition"], "minecraft:inverted", path)
            self.assertEqual(condition["term"]["condition"], "minecraft:match_tool", path)
            self.assertEqual(condition["term"]["predicate"]["items"], ["minecraft:shears"], path)


if __name__ == "__main__":
    unittest.main()
