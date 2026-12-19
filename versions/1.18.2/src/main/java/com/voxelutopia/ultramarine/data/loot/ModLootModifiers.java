package com.voxelutopia.ultramarine.data.loot;

import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootPool;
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
        addChestLoot("desert_pyramid", "trail_ruins_rare", 0.10F);
        addChestLoot("simple_dungeon", "trail_ruins_common", 0.20F);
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

    private static void addChestLoot(String chest, String ruinsTable, float chance) {
        ResourceLocation target = new ResourceLocation("minecraft", "chests/" + chest);
        ResourceLocation source = new ResourceLocation("ultramarine", "archaeology/" + ruinsTable);
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, table, lootSource) -> {
            if (id.equals(target) && lootSource.isBuiltin()) {
                table.withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(chance))
                        .add(LootTableReference.lootTableReference(source)));
            }
        });
    }
}
