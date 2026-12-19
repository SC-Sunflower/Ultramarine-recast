package com.voxelutopia.ultramarine.event;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class ChiselTableEventRegressionChecks {
    private ChiselTableEventRegressionChecks() {
    }

    public static int run() {
        BlockState assemblyInput = BlockRegistry.BRUSH_AND_INKSTONE.get().defaultBlockState()
                .setValue(DecorativeBlock.FACING, Direction.EAST);
        BlockState table = BlockRegistry.PORCELAIN_INLAID_TABLE.get().defaultBlockState();
        BlockState assembled = CommonEventHandler.assembledChiselTableState(assemblyInput, table);
        require(assembled != null && assembled.is(BlockRegistry.CHISEL_TABLE.get())
                        && assembled.getValue(DecorativeBlock.FACING) == Direction.EAST,
                "placing the brush above an inlaid table assembles a facing-preserving chisel table");

        BlockState brokenSupport = table.setValue(DecorativeBlock.FACING, Direction.WEST);
        BlockState restored = CommonEventHandler.restoredBrushState(brokenSupport,
                BlockRegistry.CHISEL_TABLE.get().defaultBlockState());
        require(restored != null && restored.is(BlockRegistry.BRUSH_AND_INKSTONE.get())
                        && restored.getValue(DecorativeBlock.FACING) == Direction.WEST,
                "breaking an inlaid table below a chisel table restores the facing-preserving brush");
        return 2;
    }

}
