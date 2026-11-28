"""Black-box checks for release helpers; all writes stay in temporary fixtures."""
from __future__ import annotations

import importlib.util
import json
import shutil
import subprocess
import tempfile
import unittest
import zipfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("patcher", ROOT / "scripts/patch-porting-lib-120.py")
PATCHER = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(PATCHER)
POWERSHELL = shutil.which("pwsh") or shutil.which("powershell")


def write_jar(path, version="0.7.0.1fixed", minecraft="1.20.1", mod_id="ultramarine"):
    path.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(path, "w") as archive:
        archive.writestr("fabric.mod.json", json.dumps({"id": mod_id, "version": version, "depends": {"minecraft": minecraft}}))
        archive.writestr("payload.bin", b"preserved-payload")


class PatchTests(unittest.TestCase):
    def test_windows_replace_preserves_payload_and_is_idempotent(self):
        with tempfile.TemporaryDirectory() as temporary:
            jar = Path(temporary) / "module.jar"
            write_jar(jar, minecraft="old-target")
            before = jar.read_bytes()
            self.assertTrue(PATCHER.patch_jar(jar, "1.20.1", True))
            self.assertEqual(before, jar.read_bytes())
            self.assertTrue(PATCHER.patch_jar(jar, "1.20.1", False))
            with zipfile.ZipFile(jar) as archive:
                self.assertEqual(json.loads(archive.read("fabric.mod.json"))["depends"]["minecraft"], "1.20.1")
                self.assertEqual(archive.read("payload.bin"), b"preserved-payload")
                self.assertIsNone(archive.testzip())
            self.assertFalse(PATCHER.patch_jar(jar, "1.20.1", False))
            self.assertEqual(list(Path(temporary).glob("*.tmp")), [])


@unittest.skipUnless(POWERSHELL, "PowerShell is required for release-script tests")
class ReleaseTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.repo = Path(self.temporary.name) / "repo with spaces"
        shutil.copytree(ROOT / "scripts", self.repo / "scripts", ignore=shutil.ignore_patterns("__pycache__"))
        shutil.copy2(ROOT / "gradle.properties", self.repo / "gradle.properties")
        properties = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines() if "=" in line and not line.startswith("#"))
        self.version = properties["mod_version"]
        self.mc = properties["minecraft_version"]
        self.artifact = f"{properties['archives_base_name']}-fabric-{self.mc}-{self.version}.jar"

    def run_script(self, name, *arguments):
        return subprocess.run([POWERSHELL, "-NoProfile", "-NonInteractive", "-File", str(self.repo / "scripts" / name), *map(str, arguments)], capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=30)

    def test_publish_dry_run_writes_nothing(self):
        result = self.run_script("publish.ps1", "-DryRun")
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertFalse((self.repo / "release").exists())

    def test_publish_failure_propagates_and_invalid_target_rejected(self):
        result = self.run_script("publish.ps1")
        self.assertNotEqual(result.returncode, 0)
        self.assertFalse((self.repo / "release").exists())
        jar = self.repo / "build/libs" / self.artifact
        write_jar(jar, self.version, "1.19.2")
        result = self.run_script("publish.ps1")
        self.assertNotEqual(result.returncode, 0)
        self.assertFalse((self.repo / "release").exists())

    def test_publish_copies_current_binary_without_rewriting(self):
        jar = self.repo / "build/libs" / self.artifact
        write_jar(jar, self.version, self.mc)
        before = jar.read_bytes()
        result = self.run_script("publish.ps1")
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertEqual((self.repo / "release" / self.artifact).read_bytes(), before)
        self.assertEqual(jar.read_bytes(), before)

    def test_deployment_filters_loader_and_keeps_backup(self):
        write_jar(self.repo / "release" / self.artifact, self.version, self.mc)
        versions = self.repo / "fixtures/versions"
        for name, loader, mc in [("fabric", "fabric", self.mc), ("forge", "forge", self.mc), ("other-game", "fabric", "1.19.2")]:
            instance = versions / name
            (instance / "mods").mkdir(parents=True)
            (instance / f"{name}.json").write_text(json.dumps({"id": name, "inheritsFrom": mc, "mainClass": f"{loader}.Main"}))
            write_jar(instance / "mods/old.jar", "old", mc)
        dry_run = self.run_script("deploy-to-instances.ps1", "-VersionsDir", versions)
        self.assertEqual(dry_run.returncode, 0, dry_run.stdout + dry_run.stderr)
        self.assertTrue((versions / "fabric/mods/old.jar").exists())
        applied = self.run_script("deploy-to-instances.ps1", "-VersionsDir", versions, "-Apply")
        self.assertEqual(applied.returncode, 0, applied.stdout + applied.stderr)
        self.assertTrue((versions / "fabric/mods" / self.artifact).exists())
        self.assertFalse((versions / "fabric/mods/old.jar").exists())
        self.assertEqual(len(list((versions / "fabric/mods").glob(".ultramarine-backup-*/old.jar"))), 1)
        for name in ("forge", "other-game"):
            self.assertTrue((versions / f"{name}/mods/old.jar").exists())
            self.assertFalse((versions / f"{name}/mods" / self.artifact).exists())


if __name__ == "__main__":
    unittest.main()
