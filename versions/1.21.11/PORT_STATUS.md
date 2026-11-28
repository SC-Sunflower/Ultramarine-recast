# Port status

Imported adaptation source from local fabric/1.21.11 commit 75754214bec5fa24eccd4c8267c59609afc6c635.

Updated: 2026-11-29, Asia/Shanghai. Minecraft Fabric 1.21.11; mod version `0.7.0.1fixed`.

Critical shared gameplay/storage/registration repairs have been migrated to this target's actual API. Java21 / Gradle9.4.1 exact-target `build`, `remapJar` and `remapSourcesJar` passed. The final validation ran 1,474 production geometry/transform assertions and 120 Fabric production assertions in an isolated world, including real chunk save/restart, transactions, corrupted inventories, kiln fuel/remainders, archaeology weights, actual sound namespace, loaded wool-template tag, the real carpet recipe, six actual profession trade outcomes in vanilla and experimental tables, correct wandering special-offer pool, and repeated same-JVM server-start stability.

Source resources passed 6,578 JSON and 33,896 internal model/texture reference checks. Exact main/source archives passed structural, metadata, mixin/AW, license/notice and ZIP validation, with SHA-256 matching Gradle receipts. Final evidence is `versions/1.21.11-final-verified.log`; artifact paths and hashes are recorded in `versions/late121-artifacts.json` at the repository root.

Client rendering and actual mouse interaction, multiplayer synchronization, REI/Jade combinations and migration of real old player worlds remain unverified. No GitHub push, platform publication or remote CI success is claimed. See the root `PORTS_LATE121_HANDOFF.md` and maintained validation/release documents for current project-wide status.
