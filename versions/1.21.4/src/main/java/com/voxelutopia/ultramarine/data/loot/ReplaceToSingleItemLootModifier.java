package com.voxelutopia.ultramarine.data.loot;

import com.mojang.serialization.JsonOps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents.Modify;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootPool.Builder;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.RegistryAccess;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

/**
 * Loot table injections ported from Ultramarine 0.7 global loot modifiers (NeoForge 1.21.1).
 * Animal drops append a pool. Archaeology uses a weighted entry in its single
 * existing pool because brushable blocks keep only the first generated stack.
 */
public class ReplaceToSingleItemLootModifier {
   public static void register() {
      // Trail ruins archaeology loot (0.7)
      replaceArchaeology("archaeology/trail_ruins_rare", 9);
      replaceArchaeology("archaeology/trail_ruins_common", 4);
      // Animal fur and raw meat drops (0.7)
      addTable("minecraft", "entities/fox", "ultramarine", "entities/fox");
      addTable("minecraft", "entities/goat", "ultramarine", "entities/goat");
      addTable("minecraft", "entities/rabbit", "ultramarine", "entities/rabbit");
      addTable("minecraft", "entities/hoglin", "ultramarine", "entities/hoglin");
      addTable("minecraft", "entities/ravager", "ultramarine", "entities/ravager");
   }

   private static void addTable(String targetNamespace, String targetPath, String sourceNamespace, String sourcePath) {
      LootTableEvents.MODIFY.register(
         (Modify) (key, tableBuilder, source) -> {
            if (key.location().equals(ResourceLocation.fromNamespaceAndPath(targetNamespace, targetPath))) {
               Builder poolBuilder = LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(NestedLootTable.lootTableReference(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(sourceNamespace, sourcePath))));
               tableBuilder.pool(poolBuilder.build());
            }
         }
      );
   }

   private static void replaceArchaeology(String path, int vanillaWeightMultiplier) {
      ResourceLocation target = ResourceLocation.fromNamespaceAndPath("minecraft", path);
      LootTableEvents.REPLACE.register((key, original, source) -> {
         if (!key.location().equals(target) || !source.isBuiltin()) {
            return null;
         }
         JsonObject table = LootTable.DIRECT_CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)), original).getOrThrow(IllegalStateException::new).getAsJsonObject();
         JsonArray pools = table.getAsJsonArray("pools");
         // The supported 1.20.1 tables contain exactly one one-roll pool.
         // Leave custom data-pack tables in control of their own distribution.
         if (pools == null || pools.size() != 1) {
            return null;
         }
         JsonArray entries = pools.get(0).getAsJsonObject().getAsJsonArray("entries");
         int vanillaWeight = 0;
         for (JsonElement entry : entries) {
            JsonObject item = entry.getAsJsonObject();
            int weight = item.has("weight") ? item.get("weight").getAsInt() : 1;
            vanillaWeight += weight;
            item.addProperty("weight", weight * vanillaWeightMultiplier);
         }
         JsonObject modEntry = new JsonObject();
         modEntry.addProperty("type", "minecraft:loot_table");
         // Inline the unchanged bundled subtable because this API callback lacks a
         // lookup for dynamic loot-table registry keys.
         String resource = "/data/ultramarine/loot_table/" + path + ".json";
         try (var input = ReplaceToSingleItemLootModifier.class.getResourceAsStream(resource)) {
            if (input == null) throw new IllegalStateException("Missing bundled loot table: " + resource);
            modEntry.add("value", JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)));
         } catch (java.io.IOException exception) {
            throw new IllegalStateException("Cannot read bundled loot table: " + resource, exception);
         }
         modEntry.addProperty("weight", vanillaWeight);
         entries.add(modEntry);
         // W/(9W+W)=10% (rare), W/(4W+W)=20% (common).
         return LootTable.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)), table).getOrThrow(IllegalStateException::new);
      });
   }
}
