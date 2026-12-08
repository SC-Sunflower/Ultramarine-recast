# Migration inventory: official Ultramarine 0.7 to Fabric 1.21.0

Target: Minecraft 1.21.0, Fabric, Java 21, mod version 0.7.0.2fixed.

## Source and implementation boundary

This is a separate 1.21.0 target based on the current repository's readable 1.21.1 Fabric source and the official upstream 0.7 content baseline. Each API, metadata, mapping, and resource-format choice must be verified against Minecraft 1.21.0 and its Fabric artifacts.

## Compatibility areas to verify

| Area | Target work | Acceptance evidence |
| --- | --- | --- |
| Registry and initialization | Preserve registry IDs while adapting initializer and Fabric registration APIs to 1.21.0. | Clean compile, regression launch, and visible client initialization. |
| Blocks, items, entities, and menus | Retain block placement, block-entity state, item components, entity interactions, and menu data behavior. | Production-method regression checks and client title smoke test; record world-only checks as pending. |
| Recipes, advancements, tags, and loot | Use 1.21 singular resource directories and schema; keep Ultramarine IDs namespaced and avoid overriding minecraft:brick. | Source validator, JAR validator, and JSON resource checks. |
| Models, textures, and translations | Resolve all local references and verify resources against pack format 34. | Source validator plus client resource-load log; visual checks remain separately recorded. |
| Optional integrations | Keep REI and Jade suggested and compile-only. | JAR excludes both; runtime combinations remain unverified unless installed and tested. |

## Remaining gameplay checks

Disposable-world recipe use and kiln processing, menus and placement, loot and world generation, save/reload, old-save migration, dedicated server, multiplayer, mixin transformation, and optional REI/Jade runtime behavior require direct testing.

No existing world or save was opened. No EULA was accepted. No commit, push, or publication was performed.