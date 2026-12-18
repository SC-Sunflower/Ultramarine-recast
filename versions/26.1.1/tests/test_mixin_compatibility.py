import json
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]


class MixinCompatibilityTests(unittest.TestCase):
    def test_server_hit_validation_uses_a_composable_operation_wrapper(self):
        source = (ROOT / "src/main/java/com/voxelutopia/ultramarine/mixin/ServerGamePacketListenerImplMixin.java").read_text(encoding="utf-8")

        self.assertIn("@WrapOperation", source)
        self.assertIn("original.call(location, center)", source)
        self.assertNotIn("@Redirect(", source)

    def test_mixinextras_is_declared_and_available_at_runtime(self):
        metadata = json.loads((ROOT / "src/main/resources/fabric.mod.json").read_text(encoding="utf-8"))
        build = (ROOT / "build.gradle").read_text(encoding="utf-8")

        self.assertEqual(">=0.5.5", metadata["depends"].get("mixinextras"))
        self.assertIn("io.github.llamalad7:mixinextras-fabric:0.5.5", build)


if __name__ == "__main__":
    unittest.main()
