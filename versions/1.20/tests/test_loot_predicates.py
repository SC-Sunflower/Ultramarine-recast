import json
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
LOOT = ROOT / "src" / "main" / "resources" / "data" / "ultramarine" / "loot_tables" / "blocks"


class LootPredicateTests(unittest.TestCase):
    def test_silk_touch_predicates_use_the_1_20_item_predicate_schema(self):
        found = 0
        for path in LOOT.rglob("*.json"):
            root = json.loads(path.read_text(encoding="utf-8"))
            for condition in self.walk_conditions(root):
                if condition.get("condition") != "minecraft:match_tool":
                    continue
                predicate = condition.get("predicate", {})
                if "minecraft:enchantments" in predicate.get("predicates", {}):
                    self.fail(f"{path}: Minecraft 1.20 does not support item sub-predicates")
                for enchantment in predicate.get("enchantments", []):
                    self.assertEqual("minecraft:silk_touch", enchantment.get("enchantment"), path)
                    found += 1
        self.assertEqual(25, found)

    @classmethod
    def walk_conditions(cls, value):
        if isinstance(value, dict):
            if "condition" in value:
                yield value
            for child in value.values():
                yield from cls.walk_conditions(child)
        elif isinstance(value, list):
            for child in value:
                yield from cls.walk_conditions(child)


if __name__ == "__main__":
    unittest.main()
