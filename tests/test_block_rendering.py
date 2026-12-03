"""Check decorative stair resources against their world-space geometry."""
from __future__ import annotations

import itertools
import json
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
PROJECTS = tuple(dict.fromkeys(
    target["project"]
    for target in json.loads((ROOT / "versions/targets.json").read_text(encoding="utf-8"))["targets"]
))
STAIRS = (
    "red_carved_wooden_stairs",
    "blue_carved_wooden_stairs",
    "blue_carved_wooden_bracket_stairs",
    "cyan_carved_wooden_stairs",
    "green_carved_wooden_stairs",
    "gilded_dark_oak_stairs",
)
DIRECTIONS = ("north", "east", "south", "west")
SHAPES = ("straight", "inner_left", "inner_right", "outer_left", "outer_right")
FACES = ("north", "south", "east", "west", "up", "down")
SAMPLES = tuple(itertools.product((4, 12), repeat=3))


def resources(project):
    return ROOT / project / "src/main/resources/assets/ultramarine"


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


def resolve_model(directory, reference):
    namespace, name = reference.split(":", 1)
    if namespace != "ultramarine":
        raise AssertionError(f"Unexpected model namespace: {reference}")
    model = read_json(directory / "models" / f"{name}.json")
    inherited = resolve_model(directory, model["parent"]) if "parent" in model else {}
    merged = inherited | model
    merged["textures"] = inherited.get("textures", {}) | model.get("textures", {})
    return merged


def rotated(point, variant):
    x, y, z = point
    for _ in range((variant.get("x", 0) % 360) // 90):
        y, z = z, 16 - y
    for _ in range((variant.get("y", 0) % 360) // 90):
        x, z = 16 - z, x
    return x, y, z


def model_cells(model, variant):
    cells = set()
    for element in model["elements"]:
        if "rotation" in element:
            raise AssertionError("Stair cuboids must have axis-aligned geometry")
        low, high = element["from"], element["to"]
        if any(value not in (0, 8, 16) for value in low + high):
            raise AssertionError(f"Stair cuboid falls outside the half-block grid: {element}")
        if any(a >= b for a, b in zip(low, high)):
            raise AssertionError(f"Empty stair cuboid: {element}")
        for sample in SAMPLES:
            if all(a < coordinate < b for coordinate, a, b in zip(sample, low, high)):
                cells.add(rotated(sample, variant))
    return cells


def expected_cells(facing, half, shape):
    cells = set()
    for x, y, z in SAMPLES:
        base = y < 8 if half == "bottom" else y > 8
        forward = {"north": z < 8, "east": x > 8, "south": z > 8, "west": x < 8}[facing]
        left = {"north": x < 8, "east": z < 8, "south": x > 8, "west": z > 8}[facing]
        side = left if shape.endswith("left") else not left
        upper = forward
        if shape.startswith("inner"):
            upper = forward or side
        elif shape.startswith("outer"):
            upper = forward and side
        if base or upper:
            cells.add((x, y, z))
    return cells


def face_area(element, face):
    sizes = [b - a for a, b in zip(element["from"], element["to"])]
    axes = {"north": (0, 1), "south": (0, 1), "west": (2, 1),
            "east": (2, 1), "up": (0, 2), "down": (0, 2)}[face]
    return sizes[axes[0]] * sizes[axes[1]]


class DecorativeStairRenderingTests(unittest.TestCase):
    def assert_no_issues(self, issues):
        self.assertEqual(len(issues), 0, "\n".join(issues[:12]) + (f"\nTotal: {len(issues)}" if issues else ""))

    def test_every_corner_state_has_a_model(self):
        """A missing inner/outer variant must fail before it becomes an invisible block."""
        required = {
            f"facing={facing},half={half},shape={shape}"
            for facing, half, shape in itertools.product(DIRECTIONS, ("bottom", "top"), SHAPES)
        }
        issues = []
        for project, stair in itertools.product(PROJECTS, STAIRS):
            variants = read_json(resources(project) / "blockstates" / f"{stair}.json")["variants"]
            if set(variants) != required:
                issues.append(f"{project}/{stair}: expected 40 stair states; missing {len(required - set(variants))}")
        self.assert_no_issues(issues)

    def test_models_match_collision_geometry_for_every_orientation(self):
        """Wrong corner handedness or inverted rotations must not desynchronize the mesh."""
        issues = []
        for project, stair in itertools.product(PROJECTS, STAIRS):
            directory = resources(project)
            variants = read_json(directory / "blockstates" / f"{stair}.json")["variants"]
            for key, variant in variants.items():
                state = dict(part.split("=") for part in key.split(","))
                model = resolve_model(directory, variant["model"])
                actual = model_cells(model, variant)
                expected = expected_cells(state["facing"], state["half"], state.get("shape", "straight"))
                if actual != expected:
                    issues.append(f"{project}/{stair}/{key}: mesh does not match stair collision")
        self.assert_no_issues(issues)

    def test_straight_states_keep_existing_texture_orientation(self):
        """Adding corner states must retain the straight model and its original rotations."""
        rotations = {
            ("east", "bottom"): {"y": -90},
            ("east", "top"): {"x": 180, "y": 90},
            ("north", "bottom"): {"y": 180},
            ("north", "top"): {"x": 180, "y": 360},
            ("south", "bottom"): {},
            ("south", "top"): {"x": 180, "y": 180},
            ("west", "bottom"): {"y": 90},
            ("west", "top"): {"x": 180, "y": 270},
        }
        issues = []
        for project, stair in itertools.product(PROJECTS, STAIRS):
            variants = read_json(resources(project) / "blockstates" / f"{stair}.json")["variants"]
            for (facing, half), rotation in rotations.items():
                key = f"facing={facing},half={half}"
                variant = variants.get(key + ",shape=straight", variants.get(key))
                if variant != {"model": f"ultramarine:block/{stair}", **rotation}:
                    issues.append(f"{project}/{stair}/{key}: straight texture orientation changed")
        self.assert_no_issues(issues)

    def test_corner_faces_keep_atlas_scale_and_resolve_textures(self):
        """Corner cuboids must crop the existing atlas instead of stretching it or losing faces."""
        issues = []
        for project, stair in itertools.product(PROJECTS, STAIRS):
            directory = resources(project)
            original = resolve_model(directory, f"ultramarine:block/{stair}")
            upper = original["elements"][1]
            for suffix in ("inner", "outer"):
                path = directory / "models/block" / f"{stair}_{suffix}.json"
                if not path.exists():
                    issues.append(f"{project}/{stair}_{suffix}: missing corner model")
                    continue
                model = resolve_model(directory, f"ultramarine:block/{stair}_{suffix}")
                for element in model["elements"]:
                    if set(element["faces"]) != set(FACES):
                        issues.append(f"{project}/{stair}_{suffix}: cuboid has missing faces")
                    for face, data in element["faces"].items():
                        uv = data["uv"]
                        texture = data["texture"]
                        while texture.startswith("#"):
                            texture = model["textures"][texture[1:]]
                        namespace, name = texture.split(":", 1)
                        if namespace != "ultramarine" or not (directory / "textures" / f"{name}.png").is_file():
                            issues.append(f"{project}/{stair}_{suffix}: missing texture {texture}")
                        if element["from"][1] != 8:
                            continue
                        source_uv = upper["faces"][face]["uv"]
                        source_area = abs((source_uv[2] - source_uv[0]) * (source_uv[3] - source_uv[1]))
                        uv_area = abs((uv[2] - uv[0]) * (uv[3] - uv[1]))
                        if uv_area / face_area(element, face) != source_area / face_area(upper, face):
                            issues.append(f"{project}/{stair}_{suffix}/{face}: atlas texels were stretched")
                        if not all(0 <= coordinate <= 16 for coordinate in uv):
                            issues.append(f"{project}/{stair}_{suffix}/{face}: atlas coordinates out of range")
        self.assert_no_issues(issues)

    def test_outer_corner_retains_the_cropped_atlas_regions(self):
        """The outer quarter must retain the same carved motifs on each of its six faces."""
        ordinary = {"north": (1, 9.5), "south": (11.5, 1), "east": (9.5, 7.75),
                    "west": (5.25, 10), "up": (9.5, 3.25), "down": (9.5, 5.5)}
        gilded = {"north": (9.5, 1), "south": (3, 9.5), "east": (5.25, 10),
                  "west": (1, 11.75), "up": (9.5, 5.25), "down": (9.5, 9.5)}
        issues = []
        for project, stair in itertools.product(PROJECTS, STAIRS):
            directory = resources(project)
            model = resolve_model(directory, f"ultramarine:block/{stair}_outer")
            quarter = next(element for element in model["elements"] if element["from"][1] == 8)
            expected = gilded if stair == "gilded_dark_oak_stairs" else ordinary
            for face, midpoint in expected.items():
                u0, v0, u1, v1 = quarter["faces"][face]["uv"]
                if ((u0 + u1) / 2, (v0 + v1) / 2) != midpoint:
                    issues.append(f"{project}/{stair}_outer/{face}: cropped motif changed")
        self.assert_no_issues(issues)


if __name__ == "__main__":
    unittest.main()
