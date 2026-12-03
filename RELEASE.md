# Release procedure — 0.7.0.2fixed

The requested product covers Minecraft 1.20–1.20.6, 1.21–1.21.11,
26.1/26.1.1/26.1.2, 26.2 and 26.3: 24 exact targets, Fabric only.
Check VERSION_SUPPORT.md for evidence per target; a source directory or old branch
is not a completed compatibility claim.

Build one exact target, inspect its main and source archives, then run the target's
production regression and isolated runtime/world checks. Keep all registry IDs,
save fields, licenses and credits. Test upgrades only on save copies. Retain the
previous binary and save backup together, and restore both when rolling back.
Minecraft worlds can become incompatible after upgrading game versions; this mod
does not make downgrading a world safe.

For the root 1.20.1 build, prepare Porting Lib, run Gradle build, validate the
canonical remapJar and build/release-inputs.json, then scripts/publish.ps1.
For the version projects use their exact build/validation instructions and
metadata. Never widen a dependency's game-version range merely to make Loader
accept an incompatible binary. Runtime-check and development JARs are not release
assets. All 24 exact 0.7.0.2fixed targets passed full builds, production regression
and archive validation; all 28 Python resource/tool tests passed. The 48 verified
main/source JARs and SHA256SUMS.txt are collected at
`release/verified-0.7.0.2fixed/`; the tracked size/hash index is
`versions/release-artifacts.json`. Build logs are at
`build/version-0.7.0.2fixed-validation/`. The earlier
`release/verified-0.7.0.1fixed/` and `build/rendering-fix-artifacts/` remain
historical 0.7.0.1fixed artifacts. Release files also include the version/dependency
matrix, notices and corresponding third-party source archives.

GitHub: publish the source tree, wrapper, build metadata, tests, docs and license
texts while retaining the upstream licenses and attribution. GitHub's definition
of "Your Content" excludes underlying content created by others; this fork does
not grant additional rights to upstream code or assets. Exclude
build/.gradle/run/logs/libs/release, saves, machine paths and tokens. Push a
reviewable branch and run CI before merging
or promoting a stable release. CI existence does not prove CI success. A
draft/preview must clearly state remaining runtime and manual coverage.

Modrinth and CurseForge: describe this as an unofficial modified fork; link the
upstream project and credits. State the code BSD license, asset CC BY-NC license
and separate library licenses. Preserve modifications and attribution notices.
Do not enable creator rewards, advertising revenue allocated to this project,
paid downloads or paid redistribution without permission covering that use.
Confirm the platform's necessary distribution grant is compatible with the
licenses. Do not fabricate a private permission statement. If a platform's license
selector cannot represent mixed licensing, use its custom-license option and
link NOTICE.md plus all license texts. Do not select BSD for the whole archive.

Use exact version tags and Fabric loader support; select only versions with
actual verification records. Do not publish sources or a test harness as an
installable mod. Provide corresponding library source download links/archives
for targets that bundle LGPL dependencies. Keep issues enabled and request a
minimal sanitized reproduction, exact dependency versions and copied-world steps.

The chosen string 0.7.0.2fixed is intentional and accepted by Loader as a string,
but it is not semantic versioning and emits a warning. Do not use SemVer range
comparisons to order this release. This limitation is disclosed rather than
silencing or rewriting the user-requested version.
