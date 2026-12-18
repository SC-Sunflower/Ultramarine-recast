# Migration inventory: official Ultramarine 0.7 to Fabric 1.21.9

Upstream baseline: `upstream/main` at `3edd79a5781288976f39db5cd0a172ed171fa549`.
Target: Minecraft 1.21.9, Fabric, Java 21, mod version `0.7.0.2fixed`.

| Area | Porting decision | Verification boundary |
| --- | --- | --- |
| Registries | Keep official `ultramarine` IDs and all official 0.7 content declarations; register natively through Fabric-compatible registries. | Compare each actual ID set against official `data/registry` declarations after migration; run a Fabric launch. |
| Resources | Merge official authored and generated assets into canonical `src/main/resources`; keep `src/generated/resources` only as traceable input. Retain 1.21 singular directories and schemas. Exclude NeoForge-only metadata/data and reconcile old Fabric fixes against the actual 1.21.9 block states. Add 1.21.9 item definitions for every custom item model. Omit shared `pack.mcmeta` because resource/data formats are 69/88. | Source validation covers packaged JSON syntax, 1.21 paths, split pack formats, and local model, item-definition and texture refs. The regression client checks resource loading. |
| Loader lifecycle | Replace NeoForge `@Mod`, event buses and lifecycle hooks with Fabric common/client entrypoints. | Compile and initialize a client; run dedicated server after the operator accepts the EULA. |
| Recipes and menus | Keep official target codecs (`MapCodec` / `StreamCodec`), single-item inputs, registry-aware stacks, and recipe holder signatures while adapting serializers and menus to the 1.21.9 recipe API. | Run parser/menu regressions and inspect recipe registration in a disposable world. |
| Block entities/storage | Preserve official saved state and translate capabilities/item handlers to Fabric storage or local interfaces without losing sided rules. | Check kiln fuel extraction boundaries, save/reload cooking state, menu transfers, and old-save compatibility. |
| Worldgen/loot/events | Translate NeoForge biome modifiers, global loot modifiers, data maps, trade and event hooks to Fabric 1.21.9 APIs. | Verify loot probabilities, ore placement, trade merging, merchant spawn timing, snow conversion, and item expiry in a test world. |
| Client integrations | Keep REI and Jade optional entrypoints. Translate official recipe categories to REI. Do not package JEI. | Start once without REI/Jade and once with each integration installed. Verify screens and render layers in game. |
| Licenses | Keep code and asset licenses distinct, retain upstream notices/credits. | Validate the produced binary/source archives and include any third-party source materials required for distribution. |

## 1.21.9 resource note

Minecraft 1.21.9 uses resource pack format 69 and data pack format 88. Its data directories retain singular names such as `recipe`, `advancement`, `loot_table`, and `tags/item`. Item model selection uses `assets/<namespace>/items/<id>.json`, with `minecraft:item_model` as the component used to select an item definition. The older `custom_model_data` integer override convention is no longer the model-dispatch mechanism. The vanilla chain texture was renamed to `minecraft:block/iron_chain` and the wind-chime particle reference was updated accordingly.

