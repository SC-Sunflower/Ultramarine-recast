import json
from pathlib import Path
import unittest


PROJECT = Path(__file__).resolve().parents[1]
ASSETS = PROJECT / "src" / "main" / "resources" / "assets" / "ultramarine"


class ItemTranslationTests(unittest.TestCase):
    def test_item_models_have_english_and_chinese_names(self):
        item_models = ASSETS / "models" / "item"
        english = json.loads((ASSETS / "lang" / "en_us.json").read_text(encoding="utf-8"))
        chinese = json.loads((ASSETS / "lang" / "zh_cn.json").read_text(encoding="utf-8"))
        missing = {"en_us": [], "zh_cn": []}

        for model in item_models.rglob("*.json"):
            item_id = model.relative_to(item_models).with_suffix("").as_posix().replace("/", ".")
            key = f"item.ultramarine.{item_id}"
            if key not in english:
                missing["en_us"].append(key)
            if key not in chinese:
                missing["zh_cn"].append(key)

        self.assertEqual({"en_us": [], "zh_cn": []}, missing)


if __name__ == "__main__":
    unittest.main()
