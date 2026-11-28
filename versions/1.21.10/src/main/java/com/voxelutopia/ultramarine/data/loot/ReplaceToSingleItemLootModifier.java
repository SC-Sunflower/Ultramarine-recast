package com.voxelutopia.ultramarine.data.loot;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.storage.loot.LootTable;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * Loot table injections ported from Ultramarine 0.7 global loot modifiers (NeoForge 1.21.1).
 * NeoForge uses {@code neoforge:add_table} GLMs. Minecraft 1.20.6 removed the
 * {@code LootTableReference} entry class and Fabric API 0.100 changed
 * {@link LootTableEvents.Modify} to a three-argument callback, so the referenced sub-tables
 * are inlined here instead (same items, weights, chances and counts).
 */
public class ReplaceToSingleItemLootModifier {
    public static void register() {
        // Trail ruins archaeology loot (0.7)
        appendArchaeology(ResourceLocation.tryBuild("minecraft", "archaeology/trail_ruins_rare"), 0.1F, trailRuinsRare());
        appendArchaeology(ResourceLocation.tryBuild("minecraft", "archaeology/trail_ruins_common"), 0.2F, trailRuinsCommon());
        // Animal fur and raw meat drops (0.7)
        appendEntityDrop(ResourceLocation.tryBuild("minecraft", "entities/fox"), ItemRegistry.FUR, 0.6F, UniformGenerator.between(1.0F, 2.0F));
        appendEntityDrop(ResourceLocation.tryBuild("minecraft", "entities/goat"), ItemRegistry.FUR, 0.8F, UniformGenerator.between(1.0F, 2.0F));
        appendEntityDrop(ResourceLocation.tryBuild("minecraft", "entities/rabbit"), ItemRegistry.FUR, 0.8F, ConstantValue.exactly(1.0F));
        appendEntityDrop(ResourceLocation.tryBuild("minecraft", "entities/hoglin"), ItemRegistry.RAW_MEAT, 0.8F, UniformGenerator.between(1.0F, 3.0F));
        appendEntityDrop(ResourceLocation.tryBuild("minecraft", "entities/ravager"), ItemRegistry.RAW_MEAT, 0.8F, UniformGenerator.between(1.0F, 2.0F));
    }

    private static void appendEntityDrop(ResourceLocation target, ItemLike item, float chance, NumberProvider count) {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (key.location().equals(target)) {
                tableBuilder.pool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(chance))
                        .add(LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(count)))
                        .build());
            }
        });
    }

    private static void appendArchaeology(ResourceLocation target, float chance, Map<ItemLike, Integer> items) {
        LootTableEvents.REPLACE.register((key, original, source, registries) -> {
            if (!key.location().equals(target) || !source.isBuiltin()) return null;
            var ops = RegistryOps.create(JsonOps.INSTANCE, registries);
            JsonObject table = LootTable.DIRECT_CODEC.encodeStart(ops, original).getOrThrow().getAsJsonObject();
            JsonArray pools = table.getAsJsonArray("pools");
            if (pools == null || pools.size() != 1) return null;
            JsonArray entries = pools.get(0).getAsJsonObject().getAsJsonArray("entries");
            if (entries == null || entries.isEmpty()) return null;
            int vanillaWeight = 0;
            int multiplier = target.getPath().endsWith("_rare") ? 9 : 4;
            for (JsonElement entry : entries) {
                JsonObject item = entry.getAsJsonObject();
                int weight = item.has("weight") ? item.get("weight").getAsInt() : 1;
                vanillaWeight += weight;
                item.addProperty("weight", weight * multiplier);
            }
            JsonObject modEntry = new JsonObject();
            modEntry.addProperty("type", "minecraft:loot_table");
            modEntry.addProperty("value", "ultramarine:" + target.getPath());
            modEntry.addProperty("weight", vanillaWeight);
            entries.add(modEntry);
            // One pool and one result: W/(9W+W)=10% rare, W/(4W+W)=20% common.
            return LootTable.DIRECT_CODEC.parse(ops, table).getOrThrow();
        });
    }

    private static Map<ItemLike, Integer> trailRuinsRare() {
        Map<ItemLike, Integer> items = new LinkedHashMap<>();
        items.put(ItemRegistry.BLUE_AND_WHITE_PORCELAIN_PIECE, 20);
        items.put(ItemRegistry.RAW_HEMATITE, 20);
        items.put(ItemRegistry.RAW_COBALT, 20);
        items.put(ItemRegistry.TALL_BLUE_AND_WHITE_PORCELAIN_VASE, 10);
        items.put(ItemRegistry.BLUE_AND_WHITE_PORCELAIN_PLATE, 10);
        items.put(ItemRegistry.CLAY_DOLL_MALE, 10);
        items.put(ItemRegistry.CLAY_DOLL_FEMALE, 10);
        items.put(ItemRegistry.BAMBOO_SLIPS, 10);
        items.put(ItemRegistry.BOOK_STACK, 10);
        items.put(ItemRegistry.BLUE_BOOK, 10);
        items.put(ItemRegistry.JADE, 5);
        items.put(ItemRegistry.PAINTING_SCROLL, 5);
        items.put(ItemRegistry.BRONZE_CENSER, 5);
        items.put(ItemRegistry.KNIFE, 5);
        items.put(ItemRegistry.BOTTLE_GOURD, 5);
        items.put(ItemRegistry.JADE_PENDANT, 2);
        items.put(ItemRegistry.BLUE_AND_WHITE_PORCELAIN_VASE, 2);
        items.put(ItemRegistry.LARGE_BLUE_AND_WHITE_PORCELAIN_VASE, 2);
        items.put(ItemRegistry.SHORT_BLUE_AND_WHITE_PORCELAIN_POT, 2);
        items.put(ItemRegistry.TALL_BLUE_AND_WHITE_PORCELAIN_POT, 2);
        items.put(ItemRegistry.BLUE_AND_WHITE_PORCELAIN_BOWL, 2);
        items.put(ItemRegistry.IMPERIAL_JADE_SEAL, 1);
        items.put(ItemRegistry.BRONZE_DING, 1);
        return items;
    }

    private static Map<ItemLike, Integer> trailRuinsCommon() {
        Map<ItemLike, Integer> items = new LinkedHashMap<>();
        items.put(ItemRegistry.CYAN_BRICK, 8);
        items.put(ItemRegistry.BLACK_BRICK, 8);
        items.put(ItemRegistry.BROWNISH_RED_STONE_BRICK, 8);
        items.put(ItemRegistry.POLISHED_ROSEWOOD_PLANK, 8);
        items.put(ItemRegistry.POLISHED_EBONY_PLANK, 8);
        items.put(ItemRegistry.GRAY_ROOF_TILE, 4);
        items.put(ItemRegistry.YELLOW_ROOF_TILE, 4);
        items.put(ItemRegistry.GREEN_ROOF_TILE, 4);
        items.put(ItemRegistry.BLUE_ROOF_TILE, 4);
        items.put(ItemRegistry.CYAN_ROOF_TILE, 4);
        items.put(ItemRegistry.BLACK_ROOF_TILE, 4);
        items.put(ItemRegistry.BRONZE_INGOT, 2);
        items.put(ItemRegistry.COPPER_CASH_COIN, 2);
        items.put(ItemRegistry.SILK, 2);
        items.put(ItemRegistry.MAGNESITE, 2);
        items.put(ItemRegistry.BLUE_AND_WHITE_PORCELAIN_SHARDS, 2);
        items.put(ItemRegistry.PORCELAIN_PIECE, 2);
        items.put(ItemRegistry.SMALL_WHITE_PORCELAIN_VASE, 1);
        items.put(ItemRegistry.MEDIUM_WHITE_PORCELAIN_VASE, 1);
        items.put(ItemRegistry.LARGE_WHITE_PORCELAIN_VASE, 1);
        items.put(ItemRegistry.SMALL_GREEN_PORCELAIN_VASE, 1);
        items.put(ItemRegistry.MEDIUM_GREEN_PORCELAIN_VASE, 1);
        items.put(ItemRegistry.TALL_BLUE_PORCELAIN_VASE, 1);
        items.put(ItemRegistry.BLACK_PORCELAIN_PLATE, 1);
        return items;
    }
}
