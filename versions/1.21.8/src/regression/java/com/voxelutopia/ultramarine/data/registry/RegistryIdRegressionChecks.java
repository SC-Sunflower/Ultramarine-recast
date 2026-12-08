package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class RegistryIdRegressionChecks {
    private RegistryIdRegressionChecks() {
    }

    public static int run() {
        Block kiln = BlockRegistry.BRICK_KILN.get();
        Item kilnItem = ItemRegistry.BRICK_KILN.get();
        require(BlockRegistry.BRICK_KILN.getKey().equals(
                        BuiltInRegistries.BLOCK.getResourceKey(kiln).orElseThrow()),
                "registered block keeps the deferred holder's registry key");
        require(ItemRegistry.BRICK_KILN.getKey().equals(
                        BuiltInRegistries.ITEM.getResourceKey(kilnItem).orElseThrow()),
                "registered item keeps the deferred holder's registry key");
        return 2;
    }

}
