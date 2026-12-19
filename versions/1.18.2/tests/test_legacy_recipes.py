import json
import unittest
from pathlib import Path


RESOURCES = Path(__file__).resolve().parents[1] / "src/main/resources"
DATA = RESOURCES / "data"
UPGRADE = "ultramarine:blue_and_white_porcelain_upgrade_smithing_template"


def resource(path):
    return json.loads(path.read_text(encoding="utf-8"))


class LegacyRecipes(unittest.TestCase):
    def test_two_slot_upgrade(self):
        recipe = resource(DATA / "ultramarine/recipes" / (UPGRADE.split(":")[1] + ".json"))
        self.assertEqual(recipe["result"]["item"], UPGRADE)
        inputs = [recipe["key"][key]["item"] for row in recipe["pattern"] for key in row if key != " "]
        self.assertIn("ultramarine:blue_and_white_porcelain_piece", inputs)
        for item in ("sword", "axe", "pickaxe", "shovel"):
            with self.subTest(item=item):
                name = f"blue_and_white_porcelain_{item}"
                value = resource(DATA / "ultramarine/recipes" / (name + ".json"))
                self.assertEqual(value["type"], "minecraft:smithing")
                self.assertNotIn("template", value)
                self.assertEqual(value["base"]["item"], f"minecraft:golden_{item}")
                self.assertEqual(value["addition"]["item"], UPGRADE)
                self.assertEqual(value["result"]["item"], f"ultramarine:{name}")

    def test_only_available_vanilla_materials(self):
        unavailable = ("minecraft:cherry_", "minecraft:bamboo_mosaic", "minecraft:smithing_transform",
                       "minecraft:archaeology", "minecraft:block/stripped_cherry_log", "minecraft:mangrove_", "minecraft:block/stripped_mangrove_log")
        for file in DATA.rglob("*.json"):
            content = file.read_text(encoding="utf-8")
            self.assertFalse(any(key in content for key in unavailable), str(file))
        for file in (RESOURCES / "assets/ultramarine/models").rglob("*.json"):
            content = file.read_text(encoding="utf-8")
            self.assertFalse(any(key in content for key in unavailable), str(file))

    def test_cobalt_condition(self):
        paths = sorted(DATA.rglob("cobalt_dust_compat.json"))
        self.assertEqual(len(paths), 2)
        for file in paths:
            with self.subTest(file=file):
                self.assertEqual(resource(file)["fabric:load_conditions"], [
                    {"condition": "fabric:item_tags_populated", "values": ["c:ingots/cobalt"]}
                ])
