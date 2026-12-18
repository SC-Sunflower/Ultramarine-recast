package com.voxelutopia.ultramarine.world.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BaseBlock extends Block implements BaseBlockPropertyHolder {

    protected final BaseBlockProperty property;

    public BaseBlock(){
        this(BaseBlockProperty.stone());
    }

    public BaseBlock(BaseBlockProperty property){
        super(property.properties());
        this.property = property;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return Shapes.block();
    }

    @Override
    public BaseBlockProperty getProperty(){
        return property;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (this instanceof SnowRoofRidge ridge) {
            ridge.onNeighborChanged(state, level, pos, fromPos);
        }
    }

}
