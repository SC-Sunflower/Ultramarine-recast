package com.voxelutopia.ultramarine.data.loot;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;

public final class LootTableHandler {
    private LootTableHandler() {
    }

    public static void register() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (!source.isBuiltin()) {
                return;
            }

            if (isEntityLootTable(key, "goat")) {
                addDrop(tableBuilder, ItemRegistry.FUR.get(), 0.8F, 1, 2);
            } else if (isEntityLootTable(key, "fox")) {
                addDrop(tableBuilder, ItemRegistry.FUR.get(), 0.6F, 1, 2);
            } else if (isEntityLootTable(key, "rabbit")) {
                addDrop(tableBuilder, ItemRegistry.FUR.get(), 0.8F, 1, 1);
            } else if (isEntityLootTable(key, "hoglin")) {
                addDrop(tableBuilder, ItemRegistry.RAW_MEAT.get(), 0.8F, 1, 3);
            } else if (isEntityLootTable(key, "ravager")) {
                addDrop(tableBuilder, ItemRegistry.RAW_MEAT.get(), 0.8F, 1, 2);
            }
        });
    }

    private static boolean isEntityLootTable(ResourceKey<LootTable> key, String entityId) {
        return key.identifier().equals(Identifier.withDefaultNamespace("entities/" + entityId));
    }

    private static void addDrop(LootTable.Builder tableBuilder, Item item, float chance, int minimum, int maximum) {
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(Holder.direct(new ConstantValue(1)))
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(Holder.direct(new UniformGenerator(
                                Holder.direct(new ConstantValue(minimum)),
                                Holder.direct(new ConstantValue(maximum))
                        ))))
                        .when(LootItemRandomChanceCondition.randomChance(chance)));
        tableBuilder.withPool(pool);
    }
}
