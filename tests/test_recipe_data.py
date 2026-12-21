"""Recipe outputs and resource contracts across the independent Fabric ports."""
import json
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
VERSIONS = ROOT / "versions"
DATA = {
    tuple(map(int, project.name.split("."))): project / "src/main/resources/data"
    for project in VERSIONS.iterdir()
    if (project / "src/main/resources/data").is_dir()
}


def read(path):
    return json.loads(path.read_bytes())


def recipes(version):
    return DATA[version] / "ultramarine" / ("recipes" if version < (1, 21) else "recipe")


class RecipeDataTests(unittest.TestCase):
    def test_legacy_woodworking_counts_match_upstream(self):
        upstream = ROOT / "src/generated/resources/data/ultramarine/recipe"
        expected = {}
        for path in upstream.glob("*.json"):
            recipe = read(path)
            if recipe["type"] == "ultramarine:woodworking" and recipe["result"].get("count", 1) > 1:
                expected[path.name] = recipe["result"]
        self.assertEqual(len(expected), 32)
        for version in DATA:
            if version >= (1, 21):
                continue
            for name, output in expected.items():
                path = recipes(version) / name
                recipe = read(path)
                self.assertEqual(recipe["type"], "ultramarine:woodworking", path)
                result = recipe["result"]
                if version < (1, 20, 2):
                    self.assertEqual(result, output["id"], path)
                    self.assertEqual(recipe.get("count"), output["count"], path)
                elif version < (1, 20, 5):
                    self.assertEqual(result, {"item": output["id"], "count": output["count"]}, path)
                else:
                    self.assertEqual(result, output, path)

    def test_green_ivy_uses_green_ivy_and_wind_chime_uses_matching_chain(self):
        for version in DATA:
            chain = "minecraft:iron_chain" if version >= (1, 21, 9) else "minecraft:chain"
            for name, key, item in (("large_green_ivy", "I", "ultramarine:small_green_ivy"),
                                    ("wind_chime", "C", chain)):
                path = recipes(version) / f"{name}.json"
                ingredient = {"item": item} if version < (1, 21, 2) else item
                self.assertEqual(read(path)["key"][key], ingredient, path)

    def test_patchouli_guide_book_requires_patchouli_on_fabric(self):
        for version in DATA:
            path = recipes(version) / "tiangong_kaiwu.json"
            recipe = read(path)
            self.assertNotIn("neoforge:conditions", recipe, path)
            self.assertIn({"condition": "fabric:all_mods_loaded", "values": ["patchouli"]},
                          recipe["fabric:load_conditions"], path)

    def test_cobalt_compatibility_requires_ingots_for_both_recipe_and_unlock(self):
        for version, data in DATA.items():
            if version == (1, 18, 2):
                condition = {"condition": "fabric:item_tags_populated", "values": ["c:ingots/cobalt"]}
            else:
                condition = {"condition": "fabric:tags_populated", "registry": "minecraft:item",
                             "values": ["c:ingots/cobalt"]}
            folder = "advancements" if version < (1, 21) else "advancement"
            for directory in (recipes(version), data / "ultramarine" / folder / "recipes/misc"):
                path = directory / "cobalt_dust_compat.json"
                self.assertIn(condition, read(path).get("fabric:load_conditions", []), path)

    def test_porcelain_repair_material_is_in_a_tag_array(self):
        for version, data in DATA.items():
            if (1, 21, 4) <= version < (26,):
                path = data / "ultramarine/tags/item/repairs/blue_and_white_porcelain.json"
                self.assertEqual(read(path)["values"], ["ultramarine:blue_and_white_porcelain_piece"], path)

    def test_26_2_and_26_3_use_distinct_recipe_unlock_keys(self):
        for version, key in (((26, 2), "recipe"), ((26, 3), "recipes")):
            directory = DATA[version] / "ultramarine/advancement/recipes"
            paths = list(directory.rglob("*.json"))
            self.assertTrue(paths, directory)
            for path in paths:
                advancement = read(path)
                criterion = advancement["criteria"]["has_the_recipe"]
                self.assertEqual(criterion["trigger"], "minecraft:recipe_unlocked", path)
                self.assertEqual([criterion["conditions"].get(key)], advancement["rewards"]["recipes"], path)


if __name__ == "__main__":
    unittest.main()
