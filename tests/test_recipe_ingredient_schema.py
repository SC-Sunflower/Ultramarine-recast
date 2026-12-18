"""Guards recipe ingredients against the pre-1.21.2 object codec format."""
from __future__ import annotations

import json
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
VERSIONS = tuple(f"1.21.{minor}" for minor in range(2, 12))
SCALAR_INGREDIENT_FIELDS = {
    "ingredient",
    "primary_ingredient",
    "secondary_ingredient",
    "material",
    "template",
    "base",
    "addition",
}
LIST_INGREDIENT_FIELDS = {"ingredients", "colors"}


def assert_vanilla_ingredient(test: unittest.TestCase, value, context: str) -> None:
    """Minecraft 1.21.2+ encodes an Ingredient as a string or string alternatives."""
    if isinstance(value, str):
        return
    test.assertIsInstance(value, list, context)
    test.assertTrue(value, context)
    for alternative in value:
        test.assertIsInstance(alternative, str, context)


class RecipeIngredientSchemaTests(unittest.TestCase):
    def visit_recipe(self, document, context: str, errors: list[str]) -> None:
        def check(value, location: str) -> None:
            try:
                assert_vanilla_ingredient(self, value, location)
            except AssertionError as error:
                errors.append(f"{location}: {error}")

        if isinstance(document, dict):
            for field, value in document.items():
                if field in SCALAR_INGREDIENT_FIELDS:
                    check(value, f"{context}: {field}")
                elif field in LIST_INGREDIENT_FIELDS:
                    if not isinstance(value, list):
                        errors.append(f"{context}: {field} must be a list")
                    else:
                        for index, ingredient in enumerate(value):
                            check(ingredient, f"{context}: {field}[{index}]")
                elif field == "key":
                    if not isinstance(value, dict):
                        errors.append(f"{context}: key must be an object")
                    else:
                        for symbol, ingredient in value.items():
                            check(ingredient, f"{context}: key[{symbol!r}]")
                self.visit_recipe(value, context, errors)
        elif isinstance(document, list):
            for value in document:
                self.visit_recipe(value, context, errors)

    def test_target_version_recipe_ingredients_match_vanilla_schema(self):
        for version in VERSIONS:
            recipe_root = ROOT / "versions" / version / "src/main/resources/data/ultramarine/recipe"
            self.assertTrue(recipe_root.is_dir(), f"Missing recipe resources for {version}")
            recipes = sorted(recipe_root.rglob("*.json"))
            self.assertTrue(recipes, f"No recipe JSON files for {version}")
            errors = []
            for path in recipes:
                document = json.loads(path.read_text(encoding="utf-8-sig"))
                self.visit_recipe(document, str(path), errors)
            self.assertFalse(errors, f"{version} has legacy ingredient JSON:\n" + "\n".join(errors[:12]))

    def test_ingredient_objects_are_rejected_but_itemstack_results_remain_objects(self):
        for legacy in ({"item": "minecraft:oak_log"}, {"tag": "minecraft:oak_logs"}):
            with self.subTest(legacy=legacy), self.assertRaises(AssertionError):
                assert_vanilla_ingredient(self, legacy, "legacy fixture")

        result = {"id": "minecraft:oak_planks", "count": 4}
        recipe = {"ingredient": "#minecraft:oak_logs", "result": result}
        self.visit_recipe(recipe, "result fixture", [])
        self.assertEqual(recipe["result"], result)


if __name__ == "__main__":
    unittest.main()
