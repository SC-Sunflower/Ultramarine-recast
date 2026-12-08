package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public final class BlockRegistryRegressionChecks {
    private BlockRegistryRegressionChecks() {
    }

    public static int run() {
        int checks = 0;
        for (DeferredHolder<?, ?> holder : BlockRegistry.BLOCKS.getEntries()) {
            var block = holder.get();
            var registeredId = BuiltInRegistries.BLOCK.getKey((Block) block);
            if (!holder.getId().equals(registeredId)) {
                throw new AssertionError("Block properties lost their registry id for " + holder.getId());
            }
            checks++;
        }
        return checks;
    }
}
