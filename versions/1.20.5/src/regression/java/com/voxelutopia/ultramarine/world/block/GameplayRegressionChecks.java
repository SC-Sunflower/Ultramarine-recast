package com.voxelutopia.ultramarine.world.block;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;

import java.lang.reflect.Proxy;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.List;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class GameplayRegressionChecks {
    private GameplayRegressionChecks() {
    }

    public static int run() {
        int checks = 0;
        checks += checkPlacementOffsets();
        checks += checkSnowTransfersOneLayer();
        checks += checkBottleGourdPathfinding();
        checks += checkConsumableActionsAreServerOnly();
        checks += checkCenserUsesBothParticleIntervals();
        checks += checkStreetlightInteractionShape();
        checks += checkStreetlightPoleInteractionShape();
        checks += checkRailingShiftRecalculationHook();
        checks += checkRailingConnectionsAfterShift();
        checks += checkDecorativeStairsRemainStraightOnly();
        return checks;
    }

    private static int checkPlacementOffsets() {
        BlockPos target = new BlockPos(4, 10, -3);
        require(DecorativeBlock.placementOffset(target, Direction.UP).equals(target.above()),
                "upward block placement offsets move to the block above the target");
        require(DecorativeBlock.placementOffset(target, Direction.DOWN).equals(target.below()),
                "downward block placement offsets move to the block below the target");
        require(DecorativeBlock.placementOffset(target, null).equals(target),
                "blocks without a placement offset keep the original target position");
        return 3;
    }

    private static int checkSnowTransfersOneLayer() {
        BlockState fourLayers = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 4);
        BlockState remainder = SnowRoofRidge.consumeOneSnowLayer(fourLayers);
        require(remainder.getValue(SnowLayerBlock.LAYERS) == 3, "roof ridge consumes one snow layer");

        BlockState lastLayerRemainder = SnowRoofRidge.consumeOneSnowLayer(
                Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1));
        require(lastLayerRemainder.isAir(), "last snow layer is removed after transfer");
        return 2;
    }

    private static int checkBottleGourdPathfinding() {
        int pathChecks = 0;
        for (var gourdState : BlockRegistry.BOTTLE_GOURD.get().getStateDefinition().getPossibleStates()) {
            for (var pathType : PathComputationType.values()) {
                require(!gourdState.isPathfindable(pathType), "gourd collision must be avoided by pathfinding");
                pathChecks++;
            }
        }
        return pathChecks;
    }

    private static int checkConsumableActionsAreServerOnly() {
        require(!ConsumableDecorativeBlock.shouldRunConsumeActions(true),
                "consumable decorative blocks skip client-side side effects");
        require(ConsumableDecorativeBlock.shouldRunConsumeActions(false),
                "consumable decorative blocks run server-side effects");
        return 2;
    }

    private static int checkCenserUsesBothParticleIntervals() {
        RandomSource random = RandomSource.create(0L);
        boolean sawTwoTicks = false;
        boolean sawThreeTicks = false;
        for (int i = 0; i < 64; i++) {
            int interval = Censer.particleInterval(random);
            require(interval == 2 || interval == 3, "censer particle interval stays in its intended range");
            sawTwoTicks |= interval == 2;
            sawThreeTicks |= interval == 3;
        }
        require(sawTwoTicks && sawThreeTicks, "censer particle interval varies between both tick values");
        return 66;
    }

    private static int checkStreetlightInteractionShape() {
        HangingLantern pole = new HangingLantern(HangingLantern.HangingLanternType.POLE);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState state = pole.defaultBlockState().setValue(HangingLantern.FACING, facing);
            require(contains(pole.getShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()),
                            pole.getInteractionShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO)),
                    "red lantern streetlight interaction shape covers its visible model when facing " + facing);
        }

        HangingLantern hanging = new HangingLantern(HangingLantern.HangingLanternType.HANGING);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState state = hanging.defaultBlockState().setValue(HangingLantern.FACING, facing);
            require(contains(hanging.getShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()),
                            hanging.getInteractionShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO)),
                    "hanging red lantern streetlight interaction shape covers its visible model when facing " + facing);
        }
        return 8;
    }

    private static boolean contains(VoxelShape outer, VoxelShape inner) {
        if (outer.toAabbs().isEmpty() || inner.toAabbs().isEmpty()) {
            return false;
        }
        var a = outer.bounds();
        var b = inner.bounds();
        return a.minX <= b.minX && a.minY <= b.minY && a.minZ <= b.minZ
                && a.maxX >= b.maxX && a.maxY >= b.maxY && a.maxZ >= b.maxZ;
    }

    private static int checkStreetlightPoleInteractionShape() {
        DecorativeBlock pole = (DecorativeBlock) BlockRegistry.STREETLIGHT_POLE.get();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState state = pole.defaultBlockState().setValue(DecorativeBlock.FACING, facing);
            VoxelShape interaction = pole.getInteractionShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            VoxelShape outline = pole.getShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
            VoxelShape collision = pole.getCollisionShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
            require(!interaction.toAabbs().isEmpty(), "streetlight pole interaction shape is not empty");
            require(outline.bounds().getXsize() >= 0.5 && outline.bounds().getZsize() >= 0.5,
                    "streetlight pole has a broad interaction shape in every horizontal direction");
            require(contains(outline, interaction),
                    "streetlight pole outline covers its broad interaction shape in every horizontal direction");
            require(Math.abs(collision.bounds().getXsize() - interaction.bounds().getXsize()) > 0.001
                            && Math.abs(collision.bounds().getZsize() - interaction.bounds().getZsize()) > 0.001
                            && collision.bounds().getXsize() <= 0.126 && collision.bounds().getZsize() <= 0.126,
                    "streetlight pole keeps its narrow collision shape: collision=" + collision.bounds()
                            + ", interaction=" + interaction.bounds());
        }
        return 16;
    }

    private static int checkRailingShiftRecalculationHook() {
        try {
            Method method = RailingBlock.class.getDeclaredMethod(
                    "updateConnections", BlockState.class, LevelAccessor.class, BlockPos.class);
            require(method.getReturnType() == BlockState.class,
                    "railing shift recalculation returns a block state");
        } catch (NoSuchMethodException missing) {
            throw new AssertionError("railing exposes a shift connection recalculation hook", missing);
        }
        return 1;
    }

    private static int checkRailingConnectionsAfterShift() {
        RailingBlock railing = new RailingBlock(BaseBlockProperty.wood(), RailingBlock.WOODEN_SHAPES);
        BlockPos pos = BlockPos.ZERO;
        Map<BlockPos, BlockState> neighbors = Map.of(
                pos.north(), railing.defaultBlockState(),
                pos.east(), railing.defaultBlockState(),
                pos.south(), railing.defaultBlockState(),
                pos.west(), railing.defaultBlockState());
        LevelAccessor level = levelWithStates(neighbors);
        BlockState connected = railing.updateConnections(railing.defaultBlockState(), level, pos);
        require(connected.getValue(RailingBlock.NORTH) && connected.getValue(RailingBlock.EAST)
                        && connected.getValue(RailingBlock.SOUTH) && connected.getValue(RailingBlock.WEST),
                "railing recalculates all four adjacent railing connections");
        require(connected.getValue(RailingBlock.UP),
                "railing keeps the top pole when all four sides are connected");

        LevelAccessor straightLevel = levelWithStates(Map.of(
                pos.north(), railing.defaultBlockState(),
                pos.south(), railing.defaultBlockState()));
        BlockState straight = railing.updateConnections(railing.defaultBlockState(), straightLevel, pos);
        require(!straight.getValue(RailingBlock.UP),
                "railing removes the top pole for a straight two-sided connection");

        BlockState shifted = connected.setValue(RailingBlock.SHIFTED, true);
        BlockState shiftedConnected = railing.updateConnections(shifted, level, pos);
        require(shiftedConnected.getValue(RailingBlock.NORTH) && shiftedConnected.getValue(RailingBlock.EAST)
                        && shiftedConnected.getValue(RailingBlock.SOUTH) && shiftedConnected.getValue(RailingBlock.WEST),
                "railing retains adjacent connections after shift recalculation");
        return 4;
    }

    private static int checkDecorativeStairsRemainStraightOnly() {
        List<Block> stairs = List.of(BlockRegistry.RED_CARVED_WOODEN_STAIRS.get(), BlockRegistry.BLUE_CARVED_WOODEN_STAIRS.get(),
                BlockRegistry.BLUE_CARVED_WOODEN_BRACKET_STAIRS.get(), BlockRegistry.CYAN_CARVED_WOODEN_STAIRS.get(),
                BlockRegistry.GREEN_CARVED_WOODEN_STAIRS.get(), BlockRegistry.GILDED_DARK_OAK_STAIRS.get());
        for (Block stair : stairs) {
            require(stair instanceof StraightStairBlock, "decorative stairs retain the upstream straight-only implementation");
            require(!stair.defaultBlockState().hasProperty(StairBlock.SHAPE),
                    "decorative stairs do not expose the vanilla corner-merge property");
        }
        return stairs.size() * 2;
    }

    private static LevelAccessor levelWithStates(Map<BlockPos, BlockState> states) {
        return (LevelAccessor) Proxy.newProxyInstance(
                GameplayRegressionChecks.class.getClassLoader(),
                new Class<?>[]{LevelAccessor.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getBlockState" -> states.getOrDefault(args[0], Blocks.AIR.defaultBlockState());
                    case "getFluidState" -> Fluids.EMPTY.defaultFluidState();
                    case "isClientSide" -> false;
                    default -> null;
                });
    }

}
