package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.shape.RawVoxelShape;
import com.voxelutopia.ultramarine.data.shape.ShapeFunction;
import com.voxelutopia.ultramarine.world.block.state.ModBlockStateProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RailingSlant extends SideAxialBlock{

    public static final BooleanProperty SHIFTED = ModBlockStateProperties.SHIFTED;
    public RailingSlant(BaseBlockProperty property, int thickness) {
        super(property, makeShape(thickness), true);
        BlockState state = this.stateDefinition.any()
                .setValue(SHIFTED, Boolean.FALSE);
        this.registerDefaultState(state);
    }

    private static ShapeFunction makeShape(int thickness) {
        float poleInset = (16 - thickness) / 2f;
        float sideInset = (16 - thickness / 2f) / 2f;
        ShapeFunction highShape = ShapeFunction.or(
                ShapeFunction.cardinalRotations(new RawVoxelShape(poleInset, 0, 6, 16 - poleInset, 28, 10)),
                ShapeFunction.cardinalRotations(new RawVoxelShape(sideInset, 8, 0, 16 - sideInset, 23, 6)),
                ShapeFunction.cardinalRotations(new RawVoxelShape(sideInset, 0, 10, 16 - sideInset, 15, 16)));
        return ShapeFunction.of(state -> {
            VoxelShape shape = highShape.apply(state);

            return state.getValue(SHIFTED) ? shape : shape.move(0, -0.5, 0);
        });
    }

    @Override
    public void updateIndirectNeighbourShapes(BlockState state, LevelAccessor level, BlockPos pos, int flags, int recursionLeft) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction).above();
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.getBlock() instanceof RailingBlock railing) {
                Block.updateOrDestroy(neighbor, railing.updateConnections(neighbor, level, neighborPos),
                        level, neighborPos, flags, recursionLeft);
            }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        super.createBlockStateDefinition(pBuilder);
        pBuilder.add(SHIFTED);
    }

}
