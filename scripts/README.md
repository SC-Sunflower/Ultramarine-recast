# Release helpers

All commands derive the repository root from the script location. `mod_version`,
`minecraft_version`, and the archive base name come from `gradle.properties`.
These helpers package only the Minecraft version this checkout builds against;
they do not relabel one binary as a different supported game version.

Before the first build, fetch Porting Lib's extracted compile-time modules:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/fetch-porting-lib.ps1
```

Build with the Gradle wrapper, then prepare the release artifact:

```powershell
.\gradlew.bat build
powershell -ExecutionPolicy Bypass -File scripts/publish.ps1 -DryRun
powershell -ExecutionPolicy Bypass -File scripts/publish.ps1
```

`publish.ps1` creates an artifact in `release/`. It does not upload to GitHub or
write into a game instance. `make-versioned-jars.ps1` accepts `-SourceJar` and
`-ReleaseDir` when different build/output paths are needed. A dry run never
creates or overwrites release files.

Deployment is a separate command with an explicit launcher `versions` directory:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/deploy-to-instances.ps1 -VersionsDir 'C:\Games\Minecraft\versions'
powershell -ExecutionPolicy Bypass -File scripts/deploy-to-instances.ps1 -VersionsDir 'C:\Games\Minecraft\versions' -Apply
```

The first command is a dry run. The second deploys only to matching Fabric game
profiles that already contain a JAR whose `fabric.mod.json` mod id is
`ultramarine`. Forge, NeoForge, Quilt, unknown profiles, and other Minecraft
versions are skipped. The source JAR's id, version, and Minecraft dependency are
validated first. A temporary copy is verified by SHA-256 before replacement;
the previous JARs are retained in `.ultramarine-backup-*` inside the profile's
`mods` folder. On a replacement error, the script restores the moved JARs.

`fix-1.20-fatjar.ps1` is the legacy flat nested-module packaging helper. It
accepts `-RepoRoot`, `-FatJar`, `-LibDir`, and `-DryRun`, and preserves the exact
Minecraft target from this checkout rather than broadening compatibility.

`patch-porting-lib-120.py` is an opt-in maintenance tool for a dependency change
that has already been tested against a target version. It requires an explicit
`--minecraft` value, accepts `--libs-dir` and `--dry-run`, closes input archives
before replacing them on Windows, and validates each temporary JAR first.
It is not part of the standard build or release flow.

`git-push-all.ps1` pushes local Git branches only when run explicitly. Packaging
and deployment do not invoke it. Its `-Force` option can overwrite remote
history and should be used only when that operation is intended.
