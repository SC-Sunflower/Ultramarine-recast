package com.voxelutopia.ultramarine.world.block;

import com.mojang.serialization.MapCodec;
import com.voxelutopia.ultramarine.data.shape.BlockShapes;
import com.voxelutopia.ultramarine.data.shape.ShapeFunction;
import com.voxelutopia.ultramarine.event.CommonEventHandler;
import com.voxelutopia.ultramarine.world.block.state.ModBlockStateProperties;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class DecorativeBlock extends HorizontalDirectionalBlock implements BaseBlockPropertyHolder, DiagonallyPlaceable {
    public static final DirectionProperty HORIZONTAL_FACING_SHIFT = ModBlockStateProperties.HORIZONTAL_FACING_SHIFT;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final BaseBlockProperty property;
    private final ShapeFunction shapeFunction;
    @Nullable
    private ShapeFunction interactionShapeFunction;
    private final boolean diagonallyPlaceable;
    private final boolean directional;
    private final boolean noCollision;
    private final boolean luminous;
    private final boolean noFenceConnect;
    @Nullable
    private final Direction offsetDirection;
    protected StateDefinition<Block, BlockState> stateDefinition;

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        CommonEventHandler.afterBlockPlaced(level, pos, state);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        CommonEventHandler.beforeBlockBroken(level, pos, state);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return MapCodec.unit(this);
    }

    public DecorativeBlock(
        BaseBlockProperty property,
        ShapeFunction shapeFunction,
        boolean directional,
        boolean diagonallyPlaceable,
        boolean luminous,
        boolean noCollision,
        boolean noFenceConnect,
        @Nullable Direction offset
    ) {
        super(luminous ? property.properties.lightLevel(statex -> statex.hasProperty(LIT) && statex.getValue(LIT) ? 15 : 0) : property.properties);
        this.property = property;
        this.shapeFunction = shapeFunction;
        this.directional = directional;
        this.diagonallyPlaceable = diagonallyPlaceable;
        this.luminous = luminous;
        this.noCollision = noCollision;
        this.noFenceConnect = noFenceConnect;
        this.offsetDirection = offset;
        StateDefinition.Builder<Block, BlockState> stateDefinationBuilder = new StateDefinition.Builder<>(
            this
        );
        this.createBlockStateDefinition(stateDefinationBuilder);
        this.stateDefinition = stateDefinationBuilder.create(Block::defaultBlockState, BlockState::new);
        BlockState state = (BlockState)this.getStateDefinition().any();
        if (this.isDiagonallyPlaceable()) {
            state = (BlockState)state.setValue(DIAGONAL, false);
        }

        if (this.isDirectional()) {
            state = (BlockState)state.setValue(FACING, Direction.NORTH);
        }

        if (this.isDiagonallyPlaceable() && this.isDirectional()) {
            state = (BlockState)state.setValue(HORIZONTAL_FACING_SHIFT, Direction.NORTH);
        }

        if (this.isLuminous()) {
            state = (BlockState)state.setValue(LIT, true);
        }

        this.registerDefaultState(state);
    }

    public DecorativeBlock(DecorativeBlock.Builder builder) {
        this(
            builder.property,
            builder.shapeFunction,
            builder.directional,
            builder.diagonallyPlaceable,
            builder.luminous,
            builder.noCollision,
            builder.noFenceConnect,
            builder.offset
        );
        this.interactionShapeFunction = builder.interactionShapeFunction;
    }

    public static DecorativeBlock.Builder with(BaseBlockProperty property) {
        return new DecorativeBlock.Builder(property);
    }

    @Override
    public StateDefinition<Block, BlockState> getStateDefinition() {
        return this.stateDefinition;
    }

    @Override
    @NotNull
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        BlockState state = this.setDiagonalStateForPlacement(this.defaultBlockState(), pContext);
        if (this.isDirectional() && this.isDiagonallyPlaceable()) {
            Pair<Direction, Direction> directions = this.getMainAndShiftedDirections(pContext);
            state = (BlockState)((BlockState)((BlockState)state.setValue(FACING, (Direction)directions.getLeft()))
                    .setValue(HORIZONTAL_FACING_SHIFT, (Direction)directions.getRight()))
                .setValue(DIAGONAL, this.getDiagonalState(pContext));
        } else if (this.isDirectional() && !this.isDiagonallyPlaceable()) {
            state = (BlockState)state.setValue(FACING, pContext.getHorizontalDirection().getOpposite());
        } else if (!this.isDirectional() && this.isDiagonallyPlaceable()) {
            state = (BlockState)state.setValue(DIAGONAL, this.getDiagonalState(pContext));
        }

        if (this.isLuminous()) {
            state = (BlockState)state.setValue(LIT, true);
        }

        return state;
    }

    @Nullable
    public Direction getOffsetDirection() {
        return this.offsetDirection;
    }

    public static BlockPos placementOffset(BlockPos pos, @Nullable Direction offset) {
        return offset == null ? pos : pos.relative(offset);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        super.createBlockStateDefinition(pBuilder);
        if (this.isDirectional()) {
            pBuilder.add(new Property[]{FACING});
        }

        if (this.isDiagonallyPlaceable()) {
            pBuilder.add(new Property[]{DIAGONAL});
        }

        if (this.isDirectional() && this.isDiagonallyPlaceable()) {
            pBuilder.add(new Property[]{HORIZONTAL_FACING_SHIFT});
        }

        if (this.isLuminous()) {
            pBuilder.add(new Property[]{LIT});
        }
    }

    @Override
    public void onPlace(BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving) {
    }

    @Override
    public BlockState rotate(BlockState pState, Rotation pRot) {
        BlockState newState = pState;
        if (pState.getBlock() instanceof DecorativeBlock decorativeBlock && decorativeBlock.isDirectional()) {
            newState = (BlockState)pState.setValue(FACING, pRot.rotate((Direction)pState.getValue(FACING)));
            if (decorativeBlock.isDiagonallyPlaceable()) {
                newState = (BlockState)newState.setValue(HORIZONTAL_FACING_SHIFT, pRot.rotate((Direction)pState.getValue(HORIZONTAL_FACING_SHIFT)));
            }
        }

        return newState;
    }

    @Override
    public BlockState mirror(BlockState pState, Mirror pMirror) {
        BlockState newState = pState;
        if (pState.getBlock() instanceof DecorativeBlock decorativeBlock && decorativeBlock.isDirectional()) {
            Direction facing = (Direction)pState.getValue(FACING);
            newState = (BlockState)newState.setValue(FACING, pMirror.getRotation(facing).rotate(facing));
            if (decorativeBlock.isDiagonallyPlaceable()) {
                Direction shift = (Direction)pState.getValue(HORIZONTAL_FACING_SHIFT);
                newState = (BlockState)newState.setValue(HORIZONTAL_FACING_SHIFT, pMirror.getRotation(shift).rotate(shift));
            }
        }

        return newState;
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return this.interactionShapeFunction == null
                ? this.shapeFunction.apply(pState) : this.interactionShapeFunction.apply(pState);
    }

    @Override
    public VoxelShape getInteractionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return this.interactionShapeFunction == null
                ? super.getInteractionShape(pState, pLevel, pPos)
                : this.interactionShapeFunction.apply(pState);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return this.noCollision ? Shapes.empty() : (this.interactionShapeFunction == null
                ? this.getShape(pState, pLevel, pPos, pContext) : this.shapeFunction.apply(pState));
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }

    @Override
    public BaseBlockProperty getProperty() {
        return this.property;
    }

    @Override
    public boolean isDiagonallyPlaceable() {
        return this.diagonallyPlaceable;
    }

    public boolean isLuminous() {
        return this.luminous;
    }

    public boolean isDirectional() {
        return this.directional;
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState pState, BlockGetter pReader, BlockPos pPos) {
        return this.noFenceConnect ? BlockShapes.S16_H12.apply(pState) : super.getBlockSupportShape(pState, pReader, pPos);
    }

    @Override
    public float getShadeBrightness(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return 1.0F;
    }

    public abstract static class AbstractBuilder<T extends DecorativeBlock.AbstractBuilder<T>> {
        public abstract T self();
    }

    public static class Builder extends DecorativeBlock.AbstractBuilder<DecorativeBlock.Builder> {
        private final BaseBlockProperty property;
        private ShapeFunction shapeFunction = BlockShapes.S16_H16;
        private ShapeFunction interactionShapeFunction;
        private boolean diagonallyPlaceable;
        private boolean directional;
        private boolean luminous;
        private boolean noCollision;
        private boolean noFenceConnect;
        private Direction offset = null;

        public Builder(BaseBlockProperty property) {
            this.property = property.copy();
        }

        public DecorativeBlock.Builder shaped(VoxelShape shape) {
            return this.shaped(ShapeFunction.simpleShape(shape));
        }

        public DecorativeBlock.Builder shaped(ShapeFunction shapeFunction) {
            this.shapeFunction = shapeFunction;
            return this;
        }

        public DecorativeBlock.Builder interactionShaped(ShapeFunction shapeFunction) {
            this.interactionShapeFunction = shapeFunction;
            return this;
        }

        public DecorativeBlock.Builder diagonallyPlaceable() {
            this.diagonallyPlaceable = true;
            return this;
        }

        public DecorativeBlock.Builder directional() {
            this.directional = true;
            return this;
        }

        public DecorativeBlock.Builder luminous() {
            this.luminous = true;
            this.property.properties = this.property
                .properties
                .lightLevel(state -> state.hasProperty(DecorativeBlock.LIT) && state.getValue(DecorativeBlock.LIT) ? 15 : 0);
            return this;
        }

        public DecorativeBlock.Builder luminous(boolean luminous) {
            this.luminous = luminous;
            if (luminous) {
                this.property.properties = this.property
                    .properties
                    .lightLevel(state -> state.hasProperty(DecorativeBlock.LIT) && state.getValue(DecorativeBlock.LIT) ? 15 : 0);
            }

            return this;
        }

        public DecorativeBlock.Builder noCollision() {
            this.noCollision = true;
            return this;
        }

        public DecorativeBlock.Builder pushReaction(PushReaction reaction) {
            this.property.properties.pushReaction(reaction);
            return this;
        }

        public DecorativeBlock.Builder noOcclusion() {
            this.property.properties.noOcclusion();
            return this;
        }

        public DecorativeBlock.Builder noFenceConnect() {
            this.noFenceConnect = true;
            return this;
        }

        public DecorativeBlock.Builder placeOffset(Direction direction) {
            this.offset = direction;
            return this;
        }

        public DecorativeBlock build() {
            return new DecorativeBlock(this);
        }

        @Override
        public DecorativeBlock.Builder self() {
            return this;
        }
    }
}
