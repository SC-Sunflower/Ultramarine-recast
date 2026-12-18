import json
import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
SCRIPT = ROOT / "scripts" / "fetch-porting-lib.ps1"
EXPECTED_VERSION = "2.3.8+1.20.1"
EXPECTED_SHA512 = (
    "876034c3f14f6f6af7fb8f81517b9dcde1d95205ad902a116d9431c66211b411"
    "c96353bd2b08b77f43e0cf0161240780f4b945291f20d734edbd3ae9d943aeb9"
)


def get_powershell():
    executable = shutil.which("pwsh") or shutil.which("powershell") or shutil.which("powershell.exe")
    if executable is None:
        raise unittest.SkipTest("PowerShell is required to run the dependency preparation tests.")
    return executable


class FetchPortingLibTests(unittest.TestCase):
    def make_repository(self, version=EXPECTED_VERSION, sha512=EXPECTED_SHA512):
        root = Path(self.temporary_directory.name)
        (root / "scripts").mkdir()
        (root / "gradle.properties").write_text(
            f"porting_lib_version={version}\n", encoding="utf-8"
        )
        lock = {
            "porting_lib_version": EXPECTED_VERSION,
            "modrinth_filename": "porting_lib-2.3.8+1.20.1.jar",
            "required_nested_file": "META-INF/jars/porting_lib_core-2.3.8+1.20.1.jar",
            "sha512": sha512,
            "source": "https://api.modrinth.com/v2/version/c8mvvgoR",
        }
        (root / "scripts" / "release-dependencies.json").write_text(
            json.dumps(lock), encoding="utf-8"
        )
        return root

    def setUp(self):
        self.temporary_directory = tempfile.TemporaryDirectory()

    def tearDown(self):
        self.temporary_directory.cleanup()

    def run_script(self, repository):
        return subprocess.run(
            [
                get_powershell(),
                "-NoProfile",
                "-ExecutionPolicy",
                "Bypass",
                "-File",
                str(SCRIPT),
                "-RepoRoot",
                str(repository),
            ],
            capture_output=True,
            text=True,
            encoding="utf-8",
            errors="replace",
            check=False,
        )

    def test_rejects_project_version_that_differs_from_dependency_lock(self):
        repository = self.make_repository(version="2.3.8+1.20.2")

        result = self.run_script(repository)

        self.assertNotEqual(result.returncode, 0)
        self.assertIn("supports only", (result.stdout or "") + (result.stderr or ""))

    def test_rejects_malformed_sha512_before_touching_existing_output(self):
        repository = self.make_repository(sha512="not-a-sha512")
        target = repository / "libs" / "porting-lib"
        target.mkdir(parents=True)
        sentinel = target / "unrelated.txt"
        sentinel.write_text("keep this file", encoding="utf-8")

        result = self.run_script(repository)

        self.assertNotEqual(result.returncode, 0)
        self.assertIn(
            "sha512", ((result.stdout or "") + (result.stderr or "")).lower()
        )
        self.assertEqual(sentinel.read_text(encoding="utf-8"), "keep this file")
        self.assertEqual(sorted(path.name for path in target.iterdir()), ["unrelated.txt"])

    @unittest.skipUnless(
        os.environ.get("RUN_MODRINTH_INTEGRATION") == "1",
        "Set RUN_MODRINTH_INTEGRATION=1 to download the locked dependency.",
    )
    def test_downloads_nested_modules_and_preserves_unrelated_output_files(self):
        repository = self.make_repository()
        target = repository / "libs" / "porting-lib"
        target.mkdir(parents=True)
        sentinel = target / "unrelated.txt"
        sentinel.write_text("keep this file", encoding="utf-8")

        result = self.run_script(repository)

        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        modules = list(target.glob("*.jar"))
        self.assertEqual(len(modules), 39)
        self.assertEqual(sentinel.read_text(encoding="utf-8"), "keep this file")


if __name__ == "__main__":
    unittest.main()
