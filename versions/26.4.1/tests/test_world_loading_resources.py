import json
import re
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
RESOURCE_ROOT = ROOT / "src" / "main" / "resources"


class WorldLoadingResourceTests(unittest.TestCase):
    def test_from_block_items_have_translations_for_supported_locales(self):
        main = ROOT / "src" / "main"
        item_registry = (main / "java" / "com" / "voxelutopia" / "ultramarine" / "data" / "registry" / "ItemRegistry.java").read_text(encoding="utf-8")
        block_registry = (main / "java" / "com" / "voxelutopia" / "ultramarine" / "data" / "registry" / "BlockRegistry.java").read_text(encoding="utf-8")
        block_ids = dict(re.findall(
            r'public static final [^;=]+?\s+(\w+)\s*=\s*BLOCKS\.register\("([^"]+)"',
            block_registry,
        ))
        registered_blocks = {
            block_ids[block_name]
            for _, block_name in re.findall(
                r'public static final DeferredHolder<Item, Item> (\w+)\s*=\s*fromBlock\(BlockRegistry\.(\w+)',
                item_registry,
            )
        }

        for locale in ("zh_cn", "en_us"):
            language_path = main / "resources" / "assets" / "ultramarine" / "lang" / f"{locale}.json"
            translations = json.loads(language_path.read_text(encoding="utf-8"))
            missing = sorted(
                f"item.ultramarine.{item_id}"
                for item_id in registered_blocks
                if f"item.ultramarine.{item_id}" not in translations
                or not translations[f"item.ultramarine.{item_id}"]
            )
            self.assertEqual(0, len(missing), f"{locale} is missing fromBlock item names, e.g. {missing[:10]}")

    def test_item_translations_from_26_1_are_preserved_in_26_4_1(self):
        for locale in ("zh_cn", "en_us"):
            language_path = RESOURCE_ROOT / "assets" / "ultramarine" / "lang" / f"{locale}.json"
            translations = json.loads(language_path.read_text(encoding="utf-8"))
            previous_language_path = ROOT.parent / "26.1" / "src" / "main" / "resources" / "assets" / "ultramarine" / "lang" / f"{locale}.json"
            previous_translations = json.loads(previous_language_path.read_text(encoding="utf-8"))
            previous_items = {
                key: value
                for key, value in previous_translations.items()
                if key.startswith("item.ultramarine.")
            }
            missing = sorted(set(previous_items) - set(translations))
            self.assertEqual(0, len(missing), f"{locale} is missing 26.1 item names, e.g. {missing[:10]}")
            mismatches = sorted(
                key for key, value in previous_items.items()
                if translations[key] != value
            )
            self.assertFalse(mismatches, f"{locale} changed 26.1 item values: {mismatches[:10]}")

    def test_standing_lamp_item_has_translations_for_supported_locales(self):
        language_path = RESOURCE_ROOT / "assets" / "ultramarine" / "lang" / "zh_cn.json"
        translations = json.loads(language_path.read_text(encoding="utf-8"))
        self.assertEqual("立灯", translations.get("item.ultramarine.standing_lamp"))

        english_path = RESOURCE_ROOT / "assets" / "ultramarine" / "lang" / "en_us.json"
        english_translations = json.loads(english_path.read_text(encoding="utf-8"))
        self.assertEqual("Standing Lamp", english_translations.get("item.ultramarine.standing_lamp"))

    def test_wind_chime_uses_current_chain_item_id(self):
        recipe_path = RESOURCE_ROOT / "data" / "ultramarine" / "recipe" / "wind_chime.json"
        recipe = json.loads(recipe_path.read_text(encoding="utf-8"))
        self.assertEqual(recipe["key"]["C"], "minecraft:iron_chain")

    def test_patchouli_guide_recipe_is_conditioned_on_fabric_mod_presence(self):
        recipe_path = RESOURCE_ROOT / "data" / "ultramarine" / "recipe" / "tiangong_kaiwu.json"
        recipe = json.loads(recipe_path.read_text(encoding="utf-8"))
        conditions = recipe.get("fabric:load_conditions", [])
        self.assertIn(
            {"condition": "fabric:all_mods_loaded", "values": ["patchouli"]},
            conditions,
        )
        self.assertNotIn("neoforge:conditions", recipe)


if __name__ == "__main__":
    unittest.main()
