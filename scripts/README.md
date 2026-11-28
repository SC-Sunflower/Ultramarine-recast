# Build and release helpers

Supported shells are Windows PowerShell 5.1 and PowerShell 7. Python 3.9+ must be
available as `python` or `python3` for archive validation. All scripts derive the
repository root from their own location unless `-RepoRoot` is provided; they can
be invoked from another directory and from paths containing spaces.

`mod_version`, `minecraft_version`, and archive names come from
`gradle.properties`. One build targets the exact Minecraft version declared in
that checkout. These helpers never create compatibility by relabelling a binary.

## Standard build and packaging

From the repository root on Windows:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/fetch-porting-lib.ps1
.\gradlew.bat build
python -m unittest discover -s tests -v
powershell -ExecutionPolicy Bypass -File scripts/publish.ps1 -DryRun
powershell -ExecutionPolicy Bypass -File scripts/publish.ps1
```

On Linux, use PowerShell 7 for the dependency preparation/packaging commands,
`bash ./gradlew build` for Gradle, and `python3` for Python commands.

Dependency preparation compares the download against both Modrinth's SHA-512 and
`scripts/release-dependencies.json`. The extracted 39 compile modules are generated
files in `libs/porting-lib`; the original aggregate archive is embedded without
metadata changes. Updating Porting Lib requires reviewing and updating the lock.

`publish.ps1` prepares `release/`; it does not upload to GitHub or a mod platform.
The packaging script accepts `-ReleaseDir`. `-SourceJar` must resolve to the
canonical `build/libs/<archive-name>.jar` produced by Gradle `remapJar`.
`build/release-inputs.json` must match its path, version, target and SHA-256. Run
the documented Gradle build to regenerate that receipt after changes. The receipt
is local build bookkeeping; it is not a digital signature or proof of game tests.

Before copying, `validate-release.py` checks every ZIP entry's CRC, unsafe or
case-colliding paths, declared entrypoint and Mixin classes, Mixin/refmap resources,
intermediary Access Widener, exact mod/version/Minecraft metadata, license bytes,
icon, recursive nested dependency declarations and the pinned original Porting
Lib bytes. A `.class` header check establishes structure only. Actual game loading
and gameplay need separate runtime verification.

Invalid input fails before release output is created or overwritten. Valid input
is copied to a temporary sibling, verified by SHA-256 and then installed. A dry
run never writes release files. If no build exists, its output explicitly says
that the expected build input has not been created; this is a plan, not validation.

The shared structural validator is also available directly:

```powershell
python scripts/validate-release.py --jar build/libs/<archive-name>.jar --require-receipt
python scripts/validate-source.py --jar build/libs/<archive-name>.jar
```

The test suite runs the same black-box scenarios in each installed shell.
Isolated fixture archives cover missing builds, missing receipts, tampering,
metadata-only packages, entrypoint/Mixin/AW/license omissions, wrong targets,
missing and replaced nested dependencies, ZIP CRC corruption, case collisions,
copy hash equality and preservation of an existing release on failure. Fixtures
are structural test data; they are not runnable mod builds.

## Optional maintainer tools (outside the standard release flow)

`deploy-to-instances.ps1` requires an explicit launcher versions directory. It
previews by default; `-Apply` installs only into matching Fabric profiles already
containing this mod. It validates the release archive, stages and verifies a copy,
and retains old JARs under `.ultramarine-backup-*`. Replacement failure restores
the previous files. Always use a test instance or a copied save first.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/deploy-to-instances.ps1 -VersionsDir 'C:\Games\Minecraft\versions'
powershell -ExecutionPolicy Bypass -File scripts/deploy-to-instances.ps1 -VersionsDir 'C:\Games\Minecraft\versions' -Apply
```

`fix-1.20-fatjar.ps1` is a legacy archive rewriting experiment. It requires
`-AllowLegacyRewrite` to write. `patch-porting-lib-120.py` is an opt-in dependency
metadata experiment requiring `--minecraft`. Neither is part of building or
publishing. Changing a dependency's metadata does not establish compatibility.
Such output fails the standard release receipt or pinned dependency checks.

`git-push-all.ps1` is an optional Git maintenance helper. It requires explicit
`-Branch <name>` or `-AllBranches` selection and only previews unless `-Apply` is
passed. History replacement uses `--force-with-lease` and additionally requires
`-ConfirmRemoteHistoryRewrite`; obtain the repository owner's authorization first.
Build, package and deployment scripts never invoke Git pushes.
