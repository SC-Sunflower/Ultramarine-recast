package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.RandomSequences;
import com.voxelutopia.ultramarine.Assertions;

public final class ExtendedPlacementRegressionChecks {
    private static int checks;

    private ExtendedPlacementRegressionChecks() {
    }

    public static int run() {
        TestLevel level = TestLevel.create();
        level.states.put(BlockPos.ZERO, BlockRegistry.HIGH_TABLE_WITH_WHITE_TOP.get().defaultBlockState());
        BlockPlaceContext top = context(level, new Vec3(0.5, 2, 0.5), Direction.UP, new ItemStack(Items.STONE));
        require(top.getClickedPos().equals(new BlockPos(0, 2, 0)), "table top places the new block above the complete model");
        require(top.canPlace(), "an empty target above the table accepts placement");
        level.states.put(new BlockPos(0, 2, 0), Blocks.STONE.defaultBlockState());
        require(!top.canPlace(), "occupied extended targets reject placement");
        level.states.remove(new BlockPos(0, 2, 0));
        require(context(level, new Vec3(0.125, 1.75, 0.5), Direction.WEST, new ItemStack(Items.STONE))
                        .getClickedPos().equals(new BlockPos(-1, 1, 0)), "side placement preserves the selected upper cell height");
        level.states.put(BlockPos.ZERO, BlockRegistry.OCTAGONAL_PALACE_LANTERN.get().defaultBlockState());
        require(context(level, new Vec3(0.5, 25.0 / 16, 0.5), Direction.UP, new ItemStack(Items.STONE))
                        .getClickedPos().equals(new BlockPos(0, 2, 0)), "a noninteger lantern top places above its containing cell");
        level.states.put(BlockPos.ZERO, Blocks.STONE.defaultBlockState());
        require(context(level, new Vec3(0.5, 1, 0.5), Direction.UP, new ItemStack(Items.STONE))
                        .getClickedPos().equals(BlockPos.ZERO.above()), "ordinary full-block placement is unchanged");
        level.states.put(BlockPos.ZERO, BlockRegistry.BLUE_CARVED_WOOD.get().defaultBlockState());
        require(context(level, new Vec3(1, 1, 1), Direction.UP, new ItemStack(Items.STONE))
                        .getClickedPos().equals(BlockPos.ZERO.above()), "ordinary mod blocks preserve placement at face edges");
        level.states.clear();
        BlockPlaceContext replaceable = context(level, new Vec3(0.5, 1, 0.5), Direction.UP, new ItemStack(Items.STONE));
        require(replaceable.getClickedPos().equals(BlockPos.ZERO) && replaceable.replacingClickedOnBlock(),
                "replaceable clicked blocks keep the vanilla replacement rule");
        level.states.put(BlockPos.ZERO, BlockRegistry.HIGH_TABLE_WITH_WHITE_TOP.get().defaultBlockState());
        BlockItem screen = (BlockItem) BlockRegistry.PAINTED_SCREEN.get().asItem();
        BlockPlaceContext screenContext = context(level, new Vec3(0.5, 2, 0.5), Direction.UP, new ItemStack(screen));
        BlockPlaceContext offset = screen.updatePlacementContext(screenContext);
        require(offset.getClickedPos().equals(new BlockPos(0, 3, 0)), "decorative placement offsets apply exactly once after the extended target");
        level.states.put(new BlockPos(0, 3, 0), Blocks.STONE.defaultBlockState());
        require(!screen.updatePlacementContext(screenContext).canPlace(), "offset placement cannot overwrite an occupied final target");
        checkOctagonalLanternAboveSupport();
        checkOctagonalLanternUnderSupport();
        return checks;
    }

    private static void checkOctagonalLanternAboveSupport() {
        TestLevel level = TestLevel.create();
        level.states.put(BlockPos.ZERO, Blocks.STONE.defaultBlockState());
        BlockItem lantern = (BlockItem) BlockRegistry.OCTAGONAL_PALACE_LANTERN.get().asItem();
        BlockPlaceContext top = context(level, new Vec3(0.5, 1, 0.5), Direction.UP, new ItemStack(lantern));
        BlockPlaceContext placement = lantern.updatePlacementContext(top);
        require(placement.getClickedPos().equals(BlockPos.ZERO.above()),
                "clicking the top of a support places the octagonal palace lantern above it");
        require(placement.canPlace(), "an octagonal palace lantern can be placed above a solid support");
    }

    private static void checkOctagonalLanternUnderSupport() {
        TestLevel level = TestLevel.create();
        level.states.put(BlockPos.ZERO, Blocks.STONE.defaultBlockState());
        BlockItem lantern = (BlockItem) BlockRegistry.OCTAGONAL_PALACE_LANTERN.get().asItem();
        BlockPlaceContext underside = context(level, new Vec3(0.5, 0, 0.5), Direction.DOWN, new ItemStack(lantern));
        require(underside.getClickedPos().equals(BlockPos.ZERO.below()), "clicking a support underside first selects its adjacent cell");
        BlockPos expectedAnchor = BlockPos.ZERO.below();
        BlockPlaceContext emptyTarget = lantern.updatePlacementContext(underside);
        require(emptyTarget.getClickedPos().equals(expectedAnchor), "octagonal palace lantern stays in the adjacent cell below a support");
        require(emptyTarget.canPlace(), "octagonal palace lantern accepts an empty final anchor below its support");
        level.states.put(expectedAnchor, Blocks.STONE.defaultBlockState());
        BlockPlaceContext occupiedTarget = lantern.updatePlacementContext(underside);
        require(occupiedTarget.getClickedPos().equals(expectedAnchor), "an occupied octagonal lantern target does not move to another cell");
        require(!occupiedTarget.canPlace(), "octagonal palace lantern rejects a solid final anchor");
        require(level.getBlockState(expectedAnchor).is(Blocks.STONE)
                        && level.getBlockState(expectedAnchor.below()).isAir()
                        && level.getBlockState(expectedAnchor.above()).is(Blocks.STONE),
                "rejecting octagonal lantern placement preserves the solid target and neighboring cells");
    }

    private static BlockPlaceContext context(TestLevel level, Vec3 hit, Direction face, ItemStack stack) {
        return new TestContext(level, stack, new BlockHitResult(hit, face, BlockPos.ZERO, false));
    }

    private static final class TestContext extends BlockPlaceContext {
        TestContext(TestLevel level, ItemStack stack, BlockHitResult hit) {
            super(level, null, InteractionHand.MAIN_HAND, stack, hit);
        }
    }

    private static final class TestLevel extends ServerLevel {
        Map<BlockPos, BlockState> states;

        private TestLevel() {
            super(null, null, null, null, null, null, false, 0L, List.of(), false,
                    new RandomSequences(0L));
            throw new AssertionError("Use the isolated block-state fixture");
        }

        static TestLevel create() {
            try {
                var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                field.setAccessible(true);
                TestLevel level = (TestLevel) ((sun.misc.Unsafe) field.get(null)).allocateInstance(TestLevel.class);
                level.states = new HashMap<>();
                return level;
            } catch (ReflectiveOperationException failure) {
                throw new AssertionError(failure);
            }
        }

        @Override public BlockState getBlockState(BlockPos pos) { return states.getOrDefault(pos, Blocks.AIR.defaultBlockState()); }
        @Override public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
