package com.voxelutopia.ultramarine.data.loot;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents.Modify;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootPool.Builder;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

/**
 * Loot table injections ported from Ultramarine 0.7 global loot modifiers (NeoForge 1.21.1).
 * Animal drops append a pool. Archaeology uses a weighted entry in its single
 * existing pool because brushable blocks keep only the first generated stack.
 */
public class ReplaceToSingleItemLootModifier {
   private static final Gson LOOT_GSON = Deserializers.createLootTableSerializer().create();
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
         (Modify) (resourceManager, lootManager, id, tableBuilder, source) -> {
            if (id.equals(new ResourceLocation(targetNamespace, targetPath))) {
               Builder poolBuilder = LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F))
                  .add(LootTableReference.lootTableReference(new ResourceLocation(sourceNamespace, sourcePath)));
               tableBuilder.pool(poolBuilder.build());
            }
         }
      );
   }

   private static void replaceArchaeology(String path, int vanillaWeightMultiplier) {
      ResourceLocation target = new ResourceLocation("minecraft", path);
      LootTableEvents.REPLACE.register((resourceManager, lootManager, id, original, source) -> {
         if (!id.equals(target) || !source.isBuiltin()) {
            return null;
         }
         JsonObject table = LOOT_GSON.toJsonTree(original).getAsJsonObject();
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
         modEntry.addProperty("name", "ultramarine:" + path);
         modEntry.addProperty("weight", vanillaWeight);
         entries.add(modEntry);
         // W/(9W+W)=10% (rare), W/(4W+W)=20% (common).
         return LOOT_GSON.fromJson(table, LootTable.class);
      });
   }
}
