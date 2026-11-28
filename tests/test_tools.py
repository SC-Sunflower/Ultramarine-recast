"""Black-box release checks. All writes stay in isolated temporary fixtures."""
from __future__ import annotations

import hashlib
import importlib.util
import io
import json
import os
import shutil
import subprocess
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("patcher", ROOT / "scripts/patch-porting-lib-120.py")
PATCHER = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(PATCHER)


def jar_bytes(entries):
    stream = io.BytesIO()
    with zipfile.ZipFile(stream, "w", compression=zipfile.ZIP_STORED) as archive:
        for name, payload in entries.items():
            archive.writestr(name, payload)
    return stream.getvalue()


def write_jar(path, version="old", minecraft="1.20.1", mod_id="ultramarine"):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(jar_bytes({"fabric.mod.json": json.dumps({"id": mod_id, "version": version, "depends": {"minecraft": minecraft}}), "payload.bin": b"preserved-payload"}))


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


class ReleaseChecks:
    # These are structural fixture archives, not runnable Minecraft mod binaries.
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.repo = Path(self.temporary.name) / "repo with spaces"
        shutil.copytree(ROOT / "scripts", self.repo / "scripts", ignore=shutil.ignore_patterns("__pycache__"))
        for name in ("gradle.properties", "LICENSE", "LICENSE-UPSTREAM"):
            shutil.copy2(ROOT / name, self.repo / name)
        properties = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines() if "=" in line and not line.startswith("#"))
        self.version = properties["mod_version"]
        self.mc = properties["minecraft_version"]
        self.artifact = f"{properties['archives_base_name']}-fabric-{self.mc}-{self.version}.jar"
        self.jar = self.repo / "build/libs" / self.artifact
        self.dependency_name = f"META-INF/jars/porting_lib-{properties['porting_lib_version']}.jar"
        child_name = "META-INF/jars/required-module.jar"
        child = jar_bytes({"fabric.mod.json": json.dumps({"id": "required_module", "version": "1"})})
        dependency = jar_bytes({"fabric.mod.json": json.dumps({"id": "porting_lib", "version": properties["porting_lib_version"], "jars": [{"file": child_name}]}), child_name: child})
        (self.repo / "scripts/release-dependencies.json").write_text(json.dumps({"porting_lib_version": properties["porting_lib_version"], "file": self.dependency_name, "sha512": hashlib.sha512(dependency).hexdigest()}))
        self.metadata = {"id": "ultramarine", "version": self.version, "depends": {"minecraft": self.mc}, "entrypoints": {"main": ["example.Main"], "client": ["example.Client"]}, "mixins": ["example.mixins.json"], "accessWidener": "example.accesswidener", "icon": "icon.png", "jars": [{"file": self.dependency_name}]}
        self.entries = {"fabric.mod.json": json.dumps(self.metadata), "example/Main.class": b"\xca\xfe\xba\xbe structural-fixture-main", "example/Client.class": b"\xca\xfe\xba\xbe structural-fixture-client", "example/Mixin.class": b"\xca\xfe\xba\xbe structural-fixture-mixin", "example.mixins.json": json.dumps({"package": "example", "mixins": ["Mixin"]}), "example.accesswidener": "accessWidener v2 intermediary\n", "icon.png": b"fixture-icon", "LICENSE_ultramarine": (self.repo / "LICENSE").read_bytes(), "LICENSE-UPSTREAM_ultramarine": (self.repo / "LICENSE-UPSTREAM").read_bytes(), self.dependency_name: dependency}

    def run_script(self, name, *arguments):
        env = os.environ.copy()
        env["PATH"] = str(Path(sys.executable).parent) + os.pathsep + env.get("PATH", "")
        return subprocess.run([self.powershell, "-NoProfile", "-NonInteractive", "-File", str(self.repo / "scripts" / name), *map(str, arguments)], cwd=self.temporary.name, env=env, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=30)

    def build_fixture(self):
        self.jar.parent.mkdir(parents=True, exist_ok=True)
        self.jar.write_bytes(jar_bytes(self.entries))
        self.write_receipt()

    def write_receipt(self):
        (self.repo / "build/release-inputs.json").write_text(json.dumps({"schemaVersion": 1, "producer": "remapJar", "minecraftVersion": self.mc, "modVersion": self.version, "artifact": {"path": "build/libs/" + self.artifact, "sha256": hashlib.sha256(self.jar.read_bytes()).hexdigest()}}))

    def assert_rejected(self, expected):
        # A previous release must survive invalid input, byte for byte.
        destination = self.repo / "release" / self.artifact
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_bytes(b"previous-release")
        result = self.run_script("publish.ps1")
        self.assertNotEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn(expected, result.stdout + result.stderr)
        self.assertEqual(destination.read_bytes(), b"previous-release")
        self.assertEqual(list(destination.parent.glob("*.tmp")), [])

    def test_publish_dry_run_writes_nothing(self):
        result = self.run_script("publish.ps1", "-DryRun")
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn("No files were written", result.stdout)
        self.assertFalse((self.repo / "release").exists())

    def test_publish_failure_reports_missing_build(self):
        result = self.run_script("publish.ps1")
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Built jar not found", result.stdout + result.stderr)
        self.assertFalse((self.repo / "release").exists())

    def test_publish_copies_current_binary_without_rewriting(self):
        self.build_fixture()
        before = self.jar.read_bytes()
        dry_run = self.run_script("publish.ps1", "-DryRun")
        self.assertEqual(dry_run.returncode, 0, dry_run.stdout + dry_run.stderr)
        self.assertFalse((self.repo / "release").exists())
        result = self.run_script("publish.ps1")
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertEqual((self.repo / "release" / self.artifact).read_bytes(), before)
        self.assertEqual(self.jar.read_bytes(), before)
        # A second invocation exercises replacement of an existing release.
        repeated = self.run_script("publish.ps1")
        self.assertEqual(repeated.returncode, 0, repeated.stdout + repeated.stderr)
        self.assertEqual((self.repo / "release" / self.artifact).read_bytes(), before)

    def test_metadata_only_jar_rejected(self):
        self.entries = {"fabric.mod.json": json.dumps(self.metadata)}
        self.build_fixture()
        self.assert_rejected("Declared nested dependency missing")

    def test_missing_entrypoint_mixin_aw_and_license_rejected(self):
        for name, message in (("example/Main.class", "Entrypoint class missing"), ("example/Mixin.class", "Mixin class missing"), ("example.accesswidener", "Access widener missing"), ("LICENSE-UPSTREAM_ultramarine", "License missing")):
            with self.subTest(entry=name):
                payload = self.entries.pop(name)
                self.build_fixture()
                self.assert_rejected(message)
                self.entries[name] = payload

    def test_missing_and_replaced_nested_dependency_rejected(self):
        payload = self.entries.pop(self.dependency_name)
        self.build_fixture()
        self.assert_rejected("Declared nested dependency missing")
        self.entries[self.dependency_name] = payload
        with zipfile.ZipFile(io.BytesIO(payload)) as archive:
            altered = {name: archive.read(name) for name in archive.namelist()}
        nested_metadata = json.loads(altered["fabric.mod.json"])
        nested_metadata["jars"] = []
        altered["fabric.mod.json"] = json.dumps(nested_metadata)
        altered.pop("META-INF/jars/required-module.jar")
        self.entries[self.dependency_name] = jar_bytes(altered)
        self.build_fixture()
        self.assert_rejected("differs from the pinned upstream distribution")

    def test_wrong_target_and_corrupt_zip_rejected(self):
        self.metadata["depends"]["minecraft"] = "1.19.2"
        self.entries["fabric.mod.json"] = json.dumps(self.metadata)
        self.build_fixture()
        self.assert_rejected("Minecraft target does not match")
        self.metadata["depends"]["minecraft"] = self.mc
        self.entries["fabric.mod.json"] = json.dumps(self.metadata)
        self.build_fixture()
        # Corrupt an uncompressed entry while retaining the central directory.
        data = self.jar.read_bytes().replace(b"structural-fixture-main", b"structural-fixture-MAIN", 1)
        self.jar.write_bytes(data)
        self.write_receipt()
        self.assert_rejected("CRC")
        self.jar.write_bytes(b"not a zip")
        self.write_receipt()
        self.assert_rejected("not a zip")

    def test_build_receipt_required_and_hash_checked(self):
        self.build_fixture()
        receipt = self.repo / "build/release-inputs.json"
        receipt.unlink()
        self.assert_rejected("build receipt missing")
        self.write_receipt()
        with self.jar.open("ab") as handle:
            handle.write(b"changed")
        self.assert_rejected("receipt SHA-256 mismatch")

    def test_case_colliding_license_rejected(self):
        self.entries["LICENSE_Ultramarine"] = b"colliding"
        self.build_fixture()
        self.assert_rejected("Case-insensitive ZIP path collision")

    def test_git_push_requires_explicit_selection_and_rewrite_acknowledgement(self):
        result = self.run_script("git-push-all.ps1")
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Explicitly select", result.stdout + result.stderr)
        result = self.run_script("git-push-all.ps1", "-Branch", "main", "-Force")
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("ConfirmRemoteHistoryRewrite", result.stdout + result.stderr)

    def test_deployment_filters_loader_and_keeps_backup(self):
        self.build_fixture()
        release = self.repo / "release" / self.artifact
        release.parent.mkdir(parents=True)
        release.write_bytes(self.jar.read_bytes())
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


@unittest.skipUnless(shutil.which("powershell"), "Windows PowerShell 5.1 is unavailable")
class WindowsPowerShellTests(ReleaseChecks, unittest.TestCase):
    powershell = shutil.which("powershell")


@unittest.skipUnless(shutil.which("pwsh"), "PowerShell 7 is unavailable")
class PowerShell7Tests(ReleaseChecks, unittest.TestCase):
    powershell = shutil.which("pwsh")


if __name__ == "__main__":
    unittest.main()
