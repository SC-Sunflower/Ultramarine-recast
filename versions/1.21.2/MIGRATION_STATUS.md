# Migration inventory: Ultramarine 0.7 to Fabric 1.21.2

Target: Minecraft 1.21.2, Fabric, Java 21, mod version `0.7.0.2fixed`.

| Area | 1.21.2 adaptation | Verification boundary |
| --- | --- | --- |
| Registries | Keep the official `ultramarine` IDs and register through the local Fabric-compatible registry layer. | Compile-time and source checks do not prove that every runtime registry callback is applied. |
| Resources | Package the target's resource pack format 42. Keep singular 1.21 data directories and the 1.21.2-supported resource JSON schema. Removed 23 model `format_version` markers that declared 1.21.11. | `validate-source.py` checks JSON syntax, format markers, resource references, and singular data paths. A client startup checks resource loading. |
| Data packs | Target data pack format 57. Keep `recipe`, `advancement`, `loot_table`, and `tags` paths singular. | The format number is recorded from Mojang's 1.21.2 release notes. A client title-screen launch does not reload the mod's data pack into a world. |
| Components and serialization | Preserve the component-aware ItemStack and NBT handling already present in the readable source. | Production regression tests cover the existing storage and persistence paths. Old-world compatibility and save/reload remain untested. |
| Recipes and menus | Keep the 1.21 MapCodec/StreamCodec recipe registration and menu APIs from the readable baseline. | Compile and regression checks cover production methods. Recipe reload and GUI use in a world remain untested. |
| Networking and mixins | Retain Fabric networking and mixin declarations, then compile against exact Minecraft 1.21.2 mappings and libraries. | Compilation and metadata validation do not establish that every mixin applies during runtime. The report records startup diagnostics. |
| Rendering | Keep current block render registrations and resource references for 1.21.2. | Startup checks resource/model loading. In-world appearance and optional integration rendering remain untested. |
| Optional integrations | Keep REI and Jade as optional compile-only integrations. REI uses stable `17.0.807`. Modrinth lists Jade `16.0.0+fabric` for 1.21.2 as beta. | JAR validation checks that these integrations are suggested rather than required and are not embedded. Runtime integration behavior is untested. |
| Licensing | Preserve upstream notices, credits, BSD-3-Clause source terms, and CC BY-NC 4.0 asset terms. | Build and JAR checks verify required notice files are present. This is not a legal review of dependency terms. |

## Pinned toolchain

- Minecraft `1.21.2` with official Mojang mappings.
- Java toolchain and class-file release `21`.
- Fabric Loader `0.20.1`.
- Fabric API `0.106.1+1.21.2`.
- Fabric Loom `1.8.13` and Gradle `8.10.2`.
- REI API `17.0.807`, optional compile-only.
- Jade `16.0.0+fabric`, optional compile-only beta build.

No Porting Lib runtime is declared or bundled.
