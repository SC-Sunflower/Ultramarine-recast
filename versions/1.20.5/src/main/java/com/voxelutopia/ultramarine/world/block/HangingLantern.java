package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.data.shape.RawVoxelShape;
import com.voxelutopia.ultramarine.data.shape.ShapeFunction;
import com.voxelutopia.ultramarine.world.block.state.ModBlockStateProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class HangingLantern extends DecorativeBlock {
    public static final IntegerProperty LANTERNS = ModBlockStateProperties.LANTERNS;
    private static final RawVoxelShape POLE_NORTH_RAW = new RawVoxelShape(7.0, -16.0, 1.0, 9.0, 32.0, 3.0);
    private static final RawVoxelShape POLE_HANGING_X_RAW = new RawVoxelShape(0.0, 28.0, 7.0, 16.0, 30.0, 9.0);
    private static final RawVoxelShape POLE_INTERACTION_NORTH_RAW = new RawVoxelShape(4.0, -16.0, -16.0, 12.0, 32.0, 3.0);
    private static final VoxelShape HANGING_INTERACTION = Block.box(4.0, -8.0, 4.0, 12.0, 30.0, 12.0);
    private static final VoxelShape POLE_NORTH = POLE_NORTH_RAW.copy().toVoxelShape();
    private static final VoxelShape POLE_WEST = POLE_NORTH_RAW.copy().rotateY(90.0F).toVoxelShape();
    private static final VoxelShape POLE_SOUTH = POLE_NORTH_RAW.copy().rotateY(180.0F).toVoxelShape();
    private static final VoxelShape POLE_EAST = POLE_NORTH_RAW.copy().rotateY(270.0F).toVoxelShape();
    private static final VoxelShape POLE_INTERACTION_NORTH = POLE_INTERACTION_NORTH_RAW.copy().toVoxelShape();
    private static final VoxelShape POLE_INTERACTION_WEST = POLE_INTERACTION_NORTH_RAW.copy().rotateY(90.0F).toVoxelShape();
    private static final VoxelShape POLE_INTERACTION_SOUTH = POLE_INTERACTION_NORTH_RAW.copy().rotateY(180.0F).toVoxelShape();
    private static final VoxelShape POLE_INTERACTION_EAST = POLE_INTERACTION_NORTH_RAW.copy().rotateY(270.0F).toVoxelShape();
    private static final VoxelShape POLE_HANGING_X = POLE_HANGING_X_RAW.copy().toVoxelShape();
    private static final VoxelShape POLE_HANGING_Z = POLE_HANGING_X_RAW.copy().rotateY(90.0F).toVoxelShape();
    private static final VoxelShape HANGING_INTERACTION_X = Shapes.or(HANGING_INTERACTION, POLE_HANGING_X);
    private static final VoxelShape HANGING_INTERACTION_Z = Shapes.or(HANGING_INTERACTION, POLE_HANGING_Z);
    public static final ShapeFunction POLE_ONLY = ShapeFunction.cardinalRotations(new RawVoxelShape(7.0, 0.0, 1.0, 9.0, 32.0, 3.0));
    private final HangingLantern.HangingLanternType type;

    public HangingLantern(HangingLantern.HangingLanternType type) {
        super(DecorativeBlock.with(BaseBlockProperty.WOOD).directional().luminous());
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(LANTERNS, 1));
        this.type = type;
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return this.getInteractionShape(pState, pLevel, pPos);
    }

    @Override
    public VoxelShape getInteractionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        switch (this.type) {
            case POLE:
                return switch ((Direction)pState.getValue(FACING)) {
                    case DOWN, UP, NORTH -> POLE_INTERACTION_NORTH;
                    case SOUTH -> POLE_INTERACTION_SOUTH;
                    case WEST -> POLE_INTERACTION_WEST;
                    case EAST -> POLE_INTERACTION_EAST;
                    default -> throw new IncompatibleClassChangeError();
                };
            default:
                return super.getInteractionShape(pState, pLevel, pPos);
            case HANGING:
                return switch ((Direction)pState.getValue(FACING)) {
                    case DOWN, UP, NORTH, SOUTH -> HANGING_INTERACTION_X;
                    case WEST, EAST -> HANGING_INTERACTION_Z;
                    default -> throw new IncompatibleClassChangeError();
                };
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        switch (this.type) {
            case POLE:
                return switch ((Direction)pState.getValue(FACING)) {
                    case DOWN, UP, NORTH -> POLE_NORTH;
                    case SOUTH -> POLE_SOUTH;
                    case WEST -> POLE_WEST;
                    case EAST -> POLE_EAST;
                    default -> throw new IncompatibleClassChangeError();
                };
            case HANGING:
                return switch ((Direction)pState.getValue(FACING)) {
                    case DOWN, UP, NORTH, SOUTH -> POLE_HANGING_X;
                    case WEST, EAST -> POLE_HANGING_Z;
                    default -> throw new IncompatibleClassChangeError();
                };
            default:
                return Shapes.empty();
        }
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack item, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        int lanterns = (Integer)pState.getValue(LANTERNS);
        if (item.is(ItemRegistry.SMALL_RED_LANTERN.get()) && lanterns < 3) {
            pLevel.setBlock(pPos, (BlockState)pState.setValue(LANTERNS, lanterns + 1), 3);
            if (!pPlayer.isCreative()) {
                item.shrink(1);
            }

            return ItemInteractionResult.sidedSuccess(pLevel.isClientSide());
        } else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
    }

    @NotNull
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        BlockState state = super.getStateForPlacement(pContext);
        return (BlockState)((BlockState)state.setValue(LIT, true)).setValue(LANTERNS, 1);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        super.createBlockStateDefinition(pBuilder);
        pBuilder.add(new Property[]{LANTERNS});
    }

    public enum HangingLanternType {
        POLE,
        HANGING;
    }
}
