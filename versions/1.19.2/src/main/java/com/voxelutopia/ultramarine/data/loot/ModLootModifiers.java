package com.voxelutopia.ultramarine.data.loot;

import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class ModLootModifiers {
    private static boolean registered;

    private ModLootModifiers() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        addChestLoot(BuiltInLootTables.DESERT_PYRAMID, "archaeology/trail_ruins_rare", 0.1F);
        addChestLoot(BuiltInLootTables.SIMPLE_DUNGEON, "archaeology/trail_ruins_common", 0.2F);
        addEntityTable(EntityType.FOX);
        addEntityTable(EntityType.GOAT);
        addEntityTable(EntityType.RABBIT);
        addEntityTable(EntityType.HOGLIN);
        addEntityTable(EntityType.RAVAGER);
    }

    private static void addEntityTable(EntityType<?> entityType) {
        ResourceLocation source = new ResourceLocation("ultramarine",
                entityType.getDefaultLootTable().getPath());
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, table, lootSource) -> {
            if (id.equals(entityType.getDefaultLootTable()) && lootSource.isBuiltin()) {
                table.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootTableReference.lootTableReference(source)));
            }
        });
    }

    private static void addChestLoot(ResourceLocation chest, String path, float chance) {
        ResourceLocation source = new ResourceLocation("ultramarine", path);
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, table, lootSource) -> {
            if (id.equals(chest) && lootSource.isBuiltin()) {
                table.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(chance))
                        .add(LootTableReference.lootTableReference(source)));
            }
        });
    }
}
