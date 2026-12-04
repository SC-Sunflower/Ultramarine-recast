package com.voxelutopia.ultramarine.world.item;

import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import com.voxelutopia.ultramarine.world.block.BlockPlacementOffset;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public class OffsetDecorativeBlockItem extends BlockItem {
    private final DecorativeBlock decorativeBlock;

    public OffsetDecorativeBlockItem(DecorativeBlock block, Item.Properties properties) {
        super(block, properties);
        this.decorativeBlock = block;
    }

    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        Direction offset = this.decorativeBlock.getOffsetDirection();
        if (offset == null) {
            return context;
        }

        BlockPos placementPos = BlockPlacementOffset.apply(context.getClickedPos(), offset);
        BlockPlaceContext shiftedContext = BlockPlaceContext.at(context, placementPos, offset.getOpposite());
        return new OffsetContext(shiftedContext, placementPos);
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        return context.getLevel().getBlockState(context.getClickedPos()).canBeReplaced(context)
                && super.canPlace(context, state);
    }

    private static final class OffsetContext extends BlockPlaceContext {
        private final BlockPos placementPos;

        private OffsetContext(BlockPlaceContext context, BlockPos placementPos) {
            super(context);
            this.placementPos = placementPos;
        }

        @Override
        public BlockPos getClickedPos() {
            return this.placementPos;
        }

        @Override
        public boolean canPlace() {
            BlockState state = this.getLevel().getBlockState(this.placementPos);
            return state.canBeReplaced(this);
        }
    }
}
