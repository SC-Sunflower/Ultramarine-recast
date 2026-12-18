# Migration inventory: official Ultramarine 0.7 to Fabric 1.21.1

Upstream baseline: `upstream/main` at `3edd79a5781288976f39db5cd0a172ed171fa549`.
Target: Minecraft 1.21.1, Fabric, Java 21, mod version `0.7.0.2fixed`.

| Area | Porting decision | Verification boundary |
| --- | --- | --- |
| Registries | Keep official `ultramarine` IDs and all official 0.7 content declarations; register natively through Fabric-compatible registries. | Compare each actual ID set against official `data/registry` declarations after migration; run a Fabric launch. |
| Resources | Merge official authored and generated assets into canonical `src/main/resources`; keep `src/generated/resources` only as traceable input. Retain 1.21 singular directories and schemas. Exclude NeoForge-only metadata/data and reconcile old Fabric fixes against the actual 1.21 block states. | Source validation covers packaged JSON syntax, 1.21 paths, pack format 34, and local model/texture refs. The launch smoke test checks blockstate loading. |
| Loader lifecycle | Replace NeoForge `@Mod`, event buses and lifecycle hooks with Fabric common/client entrypoints. | Compile and initialize a client; run dedicated server after the operator accepts the EULA. |
| Recipes and menus | Keep official 1.21 codecs (`MapCodec` / `StreamCodec`), `SingleRecipeInput`, registry-aware stacks, and recipe holder signatures while adapting serializers and menus. | Run parser/menu regressions and inspect recipe registration in a disposable world. |
| Block entities/storage | Preserve official saved state and translate capabilities/item handlers to Fabric storage or local interfaces without losing sided rules. | Check kiln fuel extraction boundaries, save/reload cooking state, menu transfers, and old-save compatibility. |
| Worldgen/loot/events | Translate NeoForge biome modifiers, global loot modifiers, data maps, trade and event hooks to Fabric 1.21.1 APIs. | Verify loot probabilities, ore placement, trade merging, merchant spawn timing, snow conversion, and item expiry in a test world. |
| Client integrations | Keep REI and Jade optional entrypoints. Translate official recipe categories to REI. Do not package JEI. | Start once without REI/Jade and once with each integration installed. Verify screens and render layers in game. |
| Licenses | Keep code and asset licenses distinct, retain upstream notices/credits. | Validate the produced binary/source archives and include any third-party source materials required for distribution. |

## 1.21.1 resource note

Minecraft 1.21.1 uses resource pack format 34. Its data directories retain singular names such as `recipe`, `advancement`, `loot_table`, and `tags/item`; do not apply the 1.20.1 plural-directory conversion from the sibling version.
