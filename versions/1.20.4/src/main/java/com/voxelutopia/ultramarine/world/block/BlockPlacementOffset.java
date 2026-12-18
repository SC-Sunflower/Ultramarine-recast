package com.voxelutopia.ultramarine.world.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class BlockPlacementOffset {
    private BlockPlacementOffset() {
    }

    public static BlockPos apply(BlockPos pos, @Nullable Direction offset) {
        return DecorativeBlock.placementOffset(pos, offset);
    }
}
