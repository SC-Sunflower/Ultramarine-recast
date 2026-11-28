# Minecraft version investigation

Date: 2026-11-29 (Asia/Shanghai). The requested release targets are the following 24 official releases, checked against the [Mojang manifest](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json). A target listed here is a requirement, not a support claim.

`1.20`, `1.20.1`, `1.20.2`, `1.20.3`, `1.20.4`, `1.20.5`, `1.20.6`, `1.21`, `1.21.1`, `1.21.2`, `1.21.3`, `1.21.4`, `1.21.5`, `1.21.6`, `1.21.7`, `1.21.8`, `1.21.9`, `1.21.10`, `1.21.11`, `26.1`, `26.1.1`, `26.1.2`, `26.2`, `26.3`

1.20 through 1.20.4 use Java 17; 1.20.5 through 1.21.11 use Java 21; 26.x use Java 25. Those runtime generations come from the per-version Mojang metadata.

The old repository contains 18 source branches, with actual per-generation code adaptations and historical build records. Several targets had shared previous binaries: 1.20/1.20.1, 1.21/1.21.1, 1.21.2/1.21.3, 26.1/26.1.1/26.1.2. Those old binaries do not contain all current repairs and do not prove this release's compatibility. 1.21.8 was a temporary downgrade configuration and lacks an independent old source branch.

The modern source includes real no-remap Loom, Identifier, Java 25 and data-driven API migrations. It also contained untracked REI compile jars and global constructor mixins injecting a common dummy ID. The current modern repair replaces these with downloadable versioned Modrinth Maven dependencies and scoped block factories which assign the true key before construction. See PORTS_26_HANDOFF.md for actual build/runtime results.

The 26.1 family's REI 26.1.819+fabric and Fabric API 0.155.3+26.1.2 are explicitly published by their official Modrinth projects for 26.1, 26.1.1 and 26.1.2; target-specific compilation is still required. API listings were fetched from https://api.modrinth.com/v2/project/rei/version and https://api.modrinth.com/v2/project/fabric-api/version.

Porting Lib's 2.3.8+1.20.1 compatibility must not be widened to fabricate 1.20 support. Fabric Loader selects candidates for nested dependencies, so nested and standalone copies do not inherently justify adding breaks. Dependencies retain their own licenses; code BSD and resource CC BY-NC do not relicense dependency code.

The required release version 0.7.0.1fixed is accepted by Fabric's generic version parser, but is not strict semantic versioning. Do not rely on semantic range ordering for it.
