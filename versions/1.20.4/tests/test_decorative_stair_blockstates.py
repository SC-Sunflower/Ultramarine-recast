import itertools
import json
import re
import unittest
from pathlib import Path


REPOSITORY = Path(__file__).resolve().parents[3]
VERSIONS = ("1.20.1", "1.20.4", "1.20.5", "1.21.1", "26.1", "26.3")
DECORATIVE_STAIRS = (
    "red_carved_wooden_stairs",
    "blue_carved_wooden_stairs",
    "blue_carved_wooden_bracket_stairs",
    "cyan_carved_wooden_stairs",
    "green_carved_wooden_stairs",
    "gilded_dark_oak_stairs",
)
FACING = ("east", "north", "south", "west")
HALF = ("bottom", "top")
ORIGINAL_STAIR_VARIANTS = {
    "facing=east,half=bottom": {"y": -90},
    "facing=east,half=top": {"x": 180, "y": 90},
    "facing=north,half=bottom": {"y": 180},
    "facing=north,half=top": {"x": 180, "y": 360},
    "facing=south,half=bottom": {},
    "facing=south,half=top": {"x": 180, "y": 180},
    "facing=west,half=bottom": {"y": 90},
    "facing=west,half=top": {"x": 180, "y": 270},
}


class DecorativeStairBlockstateTests(unittest.TestCase):
    def test_stair_registrations_do_not_enable_vanilla_corner_merging(self):
        expected_states = set(ORIGINAL_STAIR_VARIANTS)
        for version in VERSIONS:
            source = (
                REPOSITORY
                / "versions"
                / version
                / "src/main/java/com/voxelutopia/ultramarine/data/registry/BlockRegistry.java"
            ).read_text(encoding="utf-8")
            for stair in DECORATIVE_STAIRS:
                registration = re.search(rf"{stair.upper()}\s*=.*?;", source, re.DOTALL)
                with self.subTest(version=version, stair=stair):
                    self.assertIsNotNone(registration)
                    self.assertIn("new StraightStairBlock(", registration.group(0))

                    resource_roots = [
                        REPOSITORY / "versions" / version / "src" / source_dir / "resources"
                        for source_dir in ("main", "generated")
                    ]
                    state_files = [
                        root / "assets/ultramarine/blockstates" / f"{stair}.json"
                        for root in resource_roots
                        if (root / "assets/ultramarine/blockstates" / f"{stair}.json").is_file()
                    ]
                    self.assertTrue(state_files)
                    for state_file in state_files:
                        variants = json.loads(state_file.read_text(encoding="utf-8"))["variants"]
                        with self.subTest(version=version, stair=stair, file=state_file):
                            self.assertEqual(set(variants), expected_states)
                            for state, rotations in ORIGINAL_STAIR_VARIANTS.items():
                                self.assertEqual(variants[state]["model"], f"ultramarine:block/{stair}")
                                self.assertEqual(
                                    {key: value for key, value in variants[state].items() if key != "model"},
                                    rotations,
                                )

    def test_decorative_stair_textures_use_the_cutout_render_layer(self):
        for version in VERSIONS[:4]:
            for stair in DECORATIVE_STAIRS:
                registry_name = stair.upper()
                with self.subTest(version=version, stair=stair):
                    if version == "26.1":
                        model_path = (
                            REPOSITORY
                            / "versions"
                            / version
                            / "src/main/resources/assets/ultramarine/models/block"
                            / f"{stair}.json"
                        )
                        self.assertEqual(
                            json.loads(model_path.read_text(encoding="utf-8-sig")).get("render_type"),
                            "cutout",
                        )
                    else:
                        client_handler = (
                            REPOSITORY
                            / "versions"
                            / version
                            / "src/main/java/com/voxelutopia/ultramarine/client/event/ModClientRenderEventHandler.java"
                        ).read_text(encoding="utf-8")
                        self.assertRegex(
                            client_handler,
                            rf"putBlock\(BlockRegistry\.{registry_name}\.get\(\), RenderType\.cutout\(\)\)",
                        )

    def test_roof_ridge_stairs_remain_straight_only(self):
        expected_variants = {
            f"facing={facing},half={half}"
            for facing, half in itertools.product(FACING, HALF)
        }
        for version in VERSIONS:
            root = REPOSITORY / "versions" / version / "src/main/resources"
            for stair in ("black_main_roof_ridge_stairs", "yellow_main_roof_ridge_stairs"):
                path = root / "assets/ultramarine/blockstates" / f"{stair}.json"
                with self.subTest(version=version, stair=stair):
                    variants = json.loads(path.read_text(encoding="utf-8"))["variants"]
                    self.assertEqual(set(variants), expected_variants)


if __name__ == "__main__":
    unittest.main()
