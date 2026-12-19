import json
import unittest
from pathlib import Path


TAGS = Path(__file__).resolve().parents[1] / "src/main/resources/data/minecraft/tags/items"


class PorcelainToolTagTests(unittest.TestCase):
    def test_tools_extend_vanilla_tags(self):
        for tool in ("sword", "axe", "pickaxe", "shovel"):
            with self.subTest(tool=tool):
                path = TAGS / f"{tool}s.json"
                self.assertTrue(path.is_file(), str(path))
                tag = json.loads(path.read_text(encoding="utf-8"))
                self.assertIs(tag.get("replace", False), False)
                self.assertIsInstance(tag["values"], list)
                ids = [entry["id"] if isinstance(entry, dict) else entry for entry in tag["values"]]
                self.assertIn(f"ultramarine:blue_and_white_porcelain_{tool}", ids)


if __name__ == "__main__":
    unittest.main()
