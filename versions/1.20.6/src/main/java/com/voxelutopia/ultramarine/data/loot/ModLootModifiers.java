package com.voxelutopia.ultramarine.data.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class ModLootModifiers {
    private static final RegistryOps<JsonElement> LOOT_OPS = RegistryOps.create(
            JsonOps.INSTANCE,
            RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    private static boolean registered;

    private ModLootModifiers() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        replaceArchaeology("archaeology/trail_ruins_rare", 9);
        replaceArchaeology("archaeology/trail_ruins_common", 4);
        addEntityTable(EntityType.FOX);
        addEntityTable(EntityType.GOAT);
        addEntityTable(EntityType.RABBIT);
        addEntityTable(EntityType.HOGLIN);
        addEntityTable(EntityType.RAVAGER);
    }

    private static void addEntityTable(EntityType<?> entityType) {
        ResourceLocation source = new ResourceLocation("ultramarine", entityType.getDefaultLootTable().location().getPath());
        ResourceKey<LootTable> sourceKey = ResourceKey.create(Registries.LOOT_TABLE, source);
        LootTableEvents.MODIFY.register((key, table, lootSource) -> {
            if (key.equals(entityType.getDefaultLootTable()) && lootSource.isBuiltin()) {
                table.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(NestedLootTable.lootTableReference(sourceKey)));
            }
        });
    }

    private static void replaceArchaeology(String path, int vanillaWeightMultiplier) {
        ResourceKey<LootTable> target = ResourceKey.create(Registries.LOOT_TABLE, new ResourceLocation("minecraft", path));
        ResourceKey<LootTable> custom = ResourceKey.create(Registries.LOOT_TABLE, new ResourceLocation("ultramarine", path));
        LootTableEvents.REPLACE.register((key, original, source) -> {
            if (!key.equals(target) || !source.isBuiltin()) {
                return null;
            }

            JsonElement encoded = LootTable.DIRECT_CODEC.encodeStart(LOOT_OPS, original).result().orElse(null);
            if (encoded == null || !encoded.isJsonObject()) {
                return null;
            }
            JsonObject table = encoded.getAsJsonObject();
            JsonArray pools = table.getAsJsonArray("pools");
            if (pools == null || pools.size() != 1) {
                return null;
            }
            JsonArray entries = pools.get(0).getAsJsonObject().getAsJsonArray("entries");
            if (entries == null) {
                return null;
            }

            int vanillaWeight = 0;
            for (JsonElement entry : entries) {
                JsonObject weightedEntry = entry.getAsJsonObject();
                int weight = weightedEntry.has("weight") ? weightedEntry.get("weight").getAsInt() : 1;
                vanillaWeight += weight;
                weightedEntry.addProperty("weight", weight * vanillaWeightMultiplier);
            }
            JsonObject replacement = new JsonObject();
            replacement.addProperty("type", "minecraft:loot_table");
            replacement.addProperty("name", custom.location().toString());
            replacement.addProperty("weight", vanillaWeight);
            entries.add(replacement);
            return LootTable.DIRECT_CODEC.parse(LOOT_OPS, table).result().orElse(null);
        });
    }
}
