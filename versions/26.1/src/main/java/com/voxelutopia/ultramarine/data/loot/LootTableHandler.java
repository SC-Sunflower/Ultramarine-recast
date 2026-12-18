package com.voxelutopia.ultramarine.data.loot;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;

public final class LootTableHandler {
    private LootTableHandler() {
    }

    public static void register() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (!source.isBuiltin()) {
                return;
            }

            if (isEntityLootTable(key, EntityType.GOAT)) {
                addDrop(tableBuilder, ItemRegistry.FUR.get(), 0.8F, 1, 2);
            } else if (isEntityLootTable(key, EntityType.FOX)) {
                addDrop(tableBuilder, ItemRegistry.FUR.get(), 0.6F, 1, 2);
            } else if (isEntityLootTable(key, EntityType.RABBIT)) {
                addDrop(tableBuilder, ItemRegistry.FUR.get(), 0.8F, 1, 1);
            } else if (isEntityLootTable(key, EntityType.HOGLIN)) {
                addDrop(tableBuilder, ItemRegistry.RAW_MEAT.get(), 0.8F, 1, 3);
            } else if (isEntityLootTable(key, EntityType.RAVAGER)) {
                addDrop(tableBuilder, ItemRegistry.RAW_MEAT.get(), 0.8F, 1, 2);
            }
        });
    }

    private static boolean isEntityLootTable(ResourceKey<LootTable> key, EntityType<?> entityType) {
        return key.equals(entityType.getDefaultLootTable());
    }

    private static void addDrop(LootTable.Builder tableBuilder, Item item, float chance, int minimum, int maximum) {
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(minimum, maximum)))
                        .when(LootItemRandomChanceCondition.randomChance(chance)));
        tableBuilder.withPool(pool);
    }
}
