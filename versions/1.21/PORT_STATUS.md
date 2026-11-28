# Minecraft 1.21 — 0.7.0.1fixed

Exact Fabric build using the 1.21 official API family, Java 21 and Fabric API 0.102.0+1.21. Production method regression: 1,522 PASS. Fabric loaded runtime: 38 PASS after server start. Isolated EULA-authorized world: CREATE and final RESTART 7 PASS, including loaded wool-template/recipe/sound/tab checks, repeated trade application guard, kiln and bottle-gourd persistence.

The client was separately checked through the root 1.20.1 client only; this target still needs a target-specific client/rendering pass, optional integration combinations, multiplayer and real old-save migration.
