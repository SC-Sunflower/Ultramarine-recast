import importlib.util
import io
import json
import tempfile
import unittest
import zipfile
from pathlib import Path


REPOSITORY_ROOT = Path(__file__).resolve().parents[1]
VALIDATOR_PATH = REPOSITORY_ROOT / "scripts" / "validate-jar.py"
SOURCES_JAR_PATH = REPOSITORY_ROOT / "build" / "libs" / "ultramarine-recast-fabric-1.20-0.7.0.2fixed-sources.jar"
SPEC = importlib.util.spec_from_file_location("validate_jar", VALIDATOR_PATH)
VALIDATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(VALIDATOR)


def make_zip(entries):
    buffer = io.BytesIO()
    with zipfile.ZipFile(buffer, "w", compression=zipfile.ZIP_DEFLATED) as archive:
        for name, content in entries.items():
            archive.writestr(name, content)
    return buffer.getvalue()


class ValidateJarTests(unittest.TestCase):
    def setUp(self):
        self.temp_dir = tempfile.TemporaryDirectory()
        self.jar_path = Path(self.temp_dir.name) / "ultramarine.jar"
        self.metadata = {
            "schemaVersion": 1,
            "id": "ultramarine",
            "version": "0.7.0.2fixed",
            "depends": {
                "minecraft": "1.20",
                "java": ">=17",
                "fabricloader": ">=0.15.7",
                "fabric-api": ">=0.83.0+1.20",
            },
            "jars": [],
            "mixins": ["ultramarine.mixins.json"],
        }
        self.entries = {
            "fabric.mod.json": json.dumps(self.metadata),
            "LICENSE": "license",
            "LICENSE-UPSTREAM": "upstream license",
            "NOTICE.md": "notice",
            "THIRD_PARTY_NOTICES.md": "third-party notices",
            "licenses/MIXINEXTRAS-LICENSE.txt": "mixin extras license",
            "ultramarine.mixins.json": json.dumps({"refmap": "ultramarine.refmap.json"}),
            "ultramarine.refmap.json": json.dumps({"mappings": {}}),
            
        }

    def tearDown(self):
        self.temp_dir.cleanup()

    def test_sources_jar_does_not_advertise_unprocessed_mod_metadata(self):
        if not SOURCES_JAR_PATH.is_file():
            self.skipTest("build the project before checking the sources JAR")

        with zipfile.ZipFile(SOURCES_JAR_PATH) as sources_jar:
            self.assertFalse(
                "fabric.mod.json" in sources_jar.namelist(),
                "sources JAR must not contain the unprocessed runtime mod descriptor",
            )

    def write_jar(self, entries=None):
        entries = dict(self.entries if entries is None else entries)
        entries["fabric.mod.json"] = json.dumps(self.metadata)
        with zipfile.ZipFile(self.jar_path, "w", compression=zipfile.ZIP_DEFLATED) as archive:
            for name, content in entries.items():
                archive.writestr(name, content)
        return self.jar_path

    def test_rejects_vanilla_white_candle_overrides(self):
        for entry in ("data/minecraft/recipes/white_candle.json",
                      "data/minecraft/advancements/recipes/decorations/white_candle.json"):
            with self.subTest(entry=entry):
                self.write_jar({**self.entries, entry: "{}"})
                self.assertTrue(any(entry in error for error in VALIDATOR.validate_jar(self.jar_path)))

    def test_valid_release_jar_passes(self):
        self.write_jar()

        self.assertEqual(VALIDATOR.validate_jar(self.jar_path), [])

    def test_wrong_mod_version_is_rejected(self):
        self.metadata["version"] = "0.7.0"
        self.write_jar()

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("version" in error.lower() for error in errors))

    def test_wrong_mod_id_is_rejected(self):
        self.metadata["id"] = "ultramarine_other"
        self.write_jar()

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("id" in error.lower() for error in errors))

    def test_wrong_minecraft_version_is_rejected(self):
        self.metadata["depends"]["minecraft"] = "1.21.1"
        self.write_jar()

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("minecraft" in error.lower() for error in errors))

    def test_optional_integrations_are_not_required_or_embedded(self):
        self.metadata["depends"]["jade"] = "*"
        entries = dict(self.entries)
        entries["META-INF/jars/rei-fabric.jar"] = make_zip({"x": "y"})
        self.write_jar(entries)

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("jade" in error.lower() for error in errors))
        self.assertTrue(any("rei" in error.lower() for error in errors))

    def test_java_17_is_required(self):
        self.metadata["depends"]["java"] = ">=16"
        self.write_jar()

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("java" in error.lower() for error in errors))

    def test_required_license_and_notice_files_are_checked(self):
        entries = dict(self.entries)
        del entries["THIRD_PARTY_NOTICES.md"]
        self.write_jar(entries)

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("third_party_notices.md" in error.lower() for error in errors))

    def test_mixinextras_license_is_required_and_inactive_porting_lib_license_is_rejected(self):
        entries = dict(self.entries)
        del entries["licenses/MIXINEXTRAS-LICENSE.txt"]
        entries["licenses/PORTING-LIB-LICENSE.txt"] = "legacy license"
        self.write_jar(entries)

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("mixinextras" in error.lower() for error in errors))
        self.assertTrue(any("unexpected license" in error.lower() for error in errors))

    def test_unknown_license_file_is_rejected(self):
        entries = dict(self.entries)
        entries["licenses/UNRECOGNIZED-LICENSE.txt"] = "license"
        self.write_jar(entries)

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("unexpected license" in error.lower() for error in errors))

    def test_porting_lib_must_not_be_embedded(self):
        entries = dict(self.entries)
        entries["META-INF/jars/porting_lib-2.3.8+1.20.1.jar"] = make_zip(
            {"fabric.mod.json": json.dumps({"id": "porting_lib", "version": "2.3.8+1.20.1"})}
        )
        self.write_jar(entries)

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("must not embed porting lib" in error.lower() for error in errors))

    def test_invalid_outer_archive_is_rejected(self):
        self.jar_path.write_bytes(b"not a zip archive")

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("zip" in error.lower() for error in errors))

    def test_declared_mixin_refmap_must_be_bundled(self):
        entries = dict(self.entries)
        del entries["ultramarine.refmap.json"]
        self.write_jar(entries)

        errors = VALIDATOR.validate_jar(self.jar_path)

        self.assertTrue(any("ultramarine.refmap.json" in error.lower() for error in errors))


if __name__ == "__main__":
    unittest.main()
