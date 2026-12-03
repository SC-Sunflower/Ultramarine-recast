package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Checks registered block behavior against small, in-memory neighborhoods. */
final class RenderingRegressionChecks {
    private static int checks;
    private static final BlockPos ORIGIN = BlockPos.ZERO;
    private static final Method UPDATE_SHAPE = findMethod(BlockState.class, "updateShape");
    private static final Method SHOULD_RENDER_FACE = findMethod(Block.class, "shouldRenderFace");

    static int run() {
        checks = 0;
        allowRegisteredFixtures();
        Block[] stairs = {
                BlockRegistry.RED_CARVED_WOODEN_STAIRS,
                BlockRegistry.BLUE_CARVED_WOODEN_STAIRS,
                BlockRegistry.BLUE_CARVED_WOODEN_BRACKET_STAIRS,
                BlockRegistry.CYAN_CARVED_WOODEN_STAIRS,
                BlockRegistry.GREEN_CARVED_WOODEN_STAIRS,
                BlockRegistry.GILDED_DARK_OAK_STAIRS
        };
        for (int index = 0; index < stairs.length; index++) {
            checkCorners(stairs[index], stairs[(index + 1) % stairs.length]);
        }
        checkRidgeRemainsStraight(BlockRegistry.BLACK_MAIN_ROOF_RIDGE_STAIRS);
        checkRidgeRemainsStraight(BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_STAIRS);
        checkSupportingStoneFace(BlockRegistry.WHITE_SKY_LANTERN);
        checkSupportingStoneFace(BlockRegistry.RED_SKY_LANTERN);
        checkSupportingStoneFace(BlockRegistry.YELLOW_SKY_LANTERN);
        checkSupportingStoneFace(BlockRegistry.WOODWORKING_WORKBENCH);
        return checks;
    }

    private static void allowRegisteredFixtures() {
        try {
            var frozen = MappedRegistry.class.getDeclaredField("frozen");
            frozen.setAccessible(true);
            var holders = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            holders.setAccessible(true);
            // The isolated JVM also initializes real registrations referenced by
            // block constructors. No persisted registry or game world is touched.
            frozen.setBoolean(BuiltInRegistries.ITEM, false);
            holders.set(BuiltInRegistries.ITEM, new IdentityHashMap<>());
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to initialize registered block fixtures", exception);
        }
    }

    private static void checkCorners(Block block, Block neighborBlock) {
        BlockState initial = block.defaultBlockState();
        require(initial.hasProperty(StairBlock.SHAPE), block + " supports connected corner shapes");
        for (BlockState state : block.getStateDefinition().getPossibleStates()) state.initCache();
        require(block.getExplosionResistance() == 3.0F, block + " retains wood blast resistance");
        require(initial.getDestroySpeed(new Neighborhood().access, ORIGIN) == 2.0F, block + " retains wood breaking hardness");
        for (Half half : Half.values()) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                for (boolean waterlogged : new boolean[]{false, true}) {
                    BlockState center = stair(block, facing, half, waterlogged);
                    checkCorner(center, neighborBlock, facing, facing.getCounterClockWise(), StairsShape.OUTER_LEFT, 0.625);
                    checkCorner(center, neighborBlock, facing, facing.getClockWise(), StairsShape.OUTER_RIGHT, 0.625);
                    checkCorner(center, neighborBlock, facing.getOpposite(), facing.getCounterClockWise(), StairsShape.INNER_LEFT, 0.875);
                    checkCorner(center, neighborBlock, facing.getOpposite(), facing.getClockWise(), StairsShape.INNER_RIGHT, 0.875);

                    Neighborhood oppositeHalf = new Neighborhood();
                    oppositeHalf.put(ORIGIN.relative(facing), stair(neighborBlock, facing.getCounterClockWise(),
                            half == Half.BOTTOM ? Half.TOP : Half.BOTTOM, false));
                    require(updated(center, facing, oppositeHalf).getValue(StairBlock.SHAPE) == StairsShape.STRAIGHT,
                            block + " ignores a perpendicular neighbor in the opposite half");
                }
            }
        }
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            checkTransforms(block, state);
        }
    }

    private static void checkCorner(BlockState center, Block neighborBlock, Direction neighborSide,
                                    Direction neighborFacing, StairsShape expected, double expectedVolume) {
        Neighborhood level = new Neighborhood();
        BlockState neighbor = stair(neighborBlock, neighborFacing, center.getValue(StairBlock.HALF), false);
        level.put(ORIGIN.relative(neighborSide), neighbor);

        // Placement and neighbor updates must agree on the real vanilla resolver.
        // A BlockPlaceContext requires a Level; use its exact corner resolver here
        // so these checks never need to construct a client/server world.
        require(placementShape(center, level) == expected, center.getBlock() + " placement corner " + expected);
        BlockState corner = updated(center, neighborSide, level);
        require(corner.getValue(StairBlock.SHAPE) == expected, center.getBlock() + " neighbor creates " + expected);
        require(corner.getValue(StairBlock.HALF) == center.getValue(StairBlock.HALF), "corner preserves upper/lower half");
        require(corner.getValue(StairBlock.WATERLOGGED) == center.getValue(StairBlock.WATERLOGGED), "corner preserves waterlogging");
        require(corner.getFluidState().is(Fluids.WATER) == center.getValue(StairBlock.WATERLOGGED), "corner retains source water");
        checkVolume(corner, level, expectedVolume, "connected corner");
        if (center.getValue(StairBlock.WATERLOGGED)) {
            require(level.scheduledFluidTicks > 0, "waterlogged stair schedules fluid updates");
        }

        boolean outer = expected == StairsShape.OUTER_LEFT || expected == StairsShape.OUTER_RIGHT;
        BlockPos blockingSide = ORIGIN.relative(outer ? neighborFacing.getOpposite() : neighborFacing);
        level.put(blockingSide, center);
        require(updated(center, neighborSide, level).getValue(StairBlock.SHAPE) == StairsShape.STRAIGHT,
                "a continuing side stair prevents a false corner");
        level.remove(blockingSide);
        level.remove(ORIGIN.relative(neighborSide));
        BlockState restored = updated(corner, neighborSide, level);
        require(restored.getValue(StairBlock.SHAPE) == StairsShape.STRAIGHT, "removing corner neighbor restores straight stair");
        checkVolume(restored, level, 0.75, "restored straight stair");
    }

    private static void checkTransforms(Block block, BlockState state) {
        for (Rotation rotation : Rotation.values()) {
            BlockState result = state.rotate(rotation);
            require(result.getValue(StairBlock.FACING) == rotation.rotate(state.getValue(StairBlock.FACING)), "stair rotation facing");
            require(result.getValue(StairBlock.SHAPE) == state.getValue(StairBlock.SHAPE), "stair rotation preserves corner handedness");
            require(result.getValue(StairBlock.HALF) == state.getValue(StairBlock.HALF), "stair rotation preserves half");
            require(result.getValue(StairBlock.WATERLOGGED) == state.getValue(StairBlock.WATERLOGGED), "stair rotation preserves water");
        }
        for (Mirror mirror : Mirror.values()) {
            BlockState result = state.mirror(mirror);
            require(result.mirror(mirror).equals(state), block + " double mirror restores corner state");
            require(result.getValue(StairBlock.HALF) == state.getValue(StairBlock.HALF), "stair mirror preserves half");
            require(result.getValue(StairBlock.WATERLOGGED) == state.getValue(StairBlock.WATERLOGGED), "stair mirror preserves water");
        }
        if (state.getValue(StairBlock.FACING) == Direction.NORTH
                && state.getValue(StairBlock.SHAPE) == StairsShape.OUTER_LEFT) {
            BlockState mirrored = state.mirror(Mirror.LEFT_RIGHT);
            require(mirrored.getValue(StairBlock.FACING) == Direction.SOUTH
                    && mirrored.getValue(StairBlock.SHAPE) == StairsShape.OUTER_RIGHT,
                    "north outer-left stair mirrors to south outer-right");
        }
    }

    private static void checkRidgeRemainsStraight(Block ridge) {
        for (Half half : Half.values()) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState center = ridge.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, half);
                Neighborhood level = new Neighborhood();
                for (Direction side : new Direction[]{facing, facing.getOpposite()}) {
                    level.put(ORIGIN.relative(side), stair(BlockRegistry.RED_CARVED_WOODEN_STAIRS,
                            facing.getCounterClockWise(), half, false));
                    BlockState result = updated(center, side, level);
                    require(!result.hasProperty(StairBlock.SHAPE)
                                    || result.getValue(StairBlock.SHAPE) == StairsShape.STRAIGHT,
                            ridge + " retains its fixed straight ridge geometry");
                    checkVolume(result, level, 0.75, "fixed main roof ridge");
                    level.remove(ORIGIN.relative(side));
                }
            }
        }
    }

    private static void checkSupportingStoneFace(Block decoration) {
        Neighborhood level = new Neighborhood();
        BlockState stone = Blocks.STONE.defaultBlockState();
        for (BlockState decorationState : decoration.getStateDefinition().getPossibleStates()) {
            decorationState.initCache();
            level.put(ORIGIN.above(), decorationState);
            Object[] arguments = SHOULD_RENDER_FACE.getParameterCount() == 3
                    ? new Object[]{stone, decorationState, Direction.UP}
                    : new Object[]{stone, level.access, ORIGIN, Direction.UP, ORIGIN.above()};
            require((boolean) invoke(SHOULD_RENDER_FACE, null, arguments), decoration + " keeps the supporting stone top visible");
            require(!decorationState.canOcclude(), decoration + " does not occlude neighboring blocks");
        }
        level.put(ORIGIN.above(), stone);
        Object[] solidArguments = SHOULD_RENDER_FACE.getParameterCount() == 3
                ? new Object[]{stone, stone, Direction.UP}
                : new Object[]{stone, level.access, ORIGIN, Direction.UP, ORIGIN.above()};
        require(!(boolean) invoke(SHOULD_RENDER_FACE, null, solidArguments), "solid stone control still culls its shared face");
    }

    private static BlockState stair(Block block, Direction facing, Half half, boolean waterlogged) {
        return block.defaultBlockState().setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half).setValue(StairBlock.WATERLOGGED, waterlogged);
    }

    private static StairsShape placementShape(BlockState state, Neighborhood level) {
        try {
            Method resolver = StairBlock.class.getDeclaredMethod("getStairsShape", BlockState.class, BlockGetter.class, BlockPos.class);
            resolver.setAccessible(true);
            return (StairsShape) invoke(resolver, null, state, level.access, ORIGIN);
        } catch (NoSuchMethodException exception) {
            throw new IllegalStateException("Unable to find the placement corner resolver", exception);
        }
    }

    private static BlockState updated(BlockState state, Direction side, Neighborhood level) {
        BlockPos neighbor = ORIGIN.relative(side);
        if (UPDATE_SHAPE.getParameterCount() == 5) {
            return (BlockState) invoke(UPDATE_SHAPE, state, side, level.at(neighbor), level.access, ORIGIN, neighbor);
        }
        return (BlockState) invoke(UPDATE_SHAPE, state, level.access, level.access, ORIGIN, side,
                neighbor, level.at(neighbor), RandomSource.create(0L));
    }

    private static void checkVolume(BlockState state, Neighborhood level, double expected, String label) {
        VoxelShape outline = state.getShape(level.access, ORIGIN, CollisionContext.empty());
        VoxelShape collision = state.getCollisionShape(level.access, ORIGIN, CollisionContext.empty());
        require(Math.abs(volume(outline) - expected) < 1.0E-12, state.getBlock() + " " + label + " outline volume");
        require(Math.abs(volume(collision) - expected) < 1.0E-12, state.getBlock() + " " + label + " collision volume");
    }

    private static double volume(VoxelShape shape) {
        return shape.toAabbs().stream().mapToDouble(box -> (box.maxX - box.minX)
                * (box.maxY - box.minY) * (box.maxZ - box.minZ)).sum();
    }

    private static Method findMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)) return method;
        }
        throw new IllegalStateException("Missing Minecraft behavior method " + name);
    }

    private static Object invoke(Method method, Object target, Object... arguments) {
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof Error error) throw error;
            if (cause instanceof RuntimeException runtime) throw runtime;
            throw new IllegalStateException("Minecraft behavior check failed", cause);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to invoke Minecraft behavior method", exception);
        }
    }

    private static final class Neighborhood {
        private final Map<BlockPos, BlockState> blocks = new HashMap<>();
        private int scheduledFluidTicks;
        private final LevelAccessor access = (LevelAccessor) Proxy.newProxyInstance(
                RenderingRegressionChecks.class.getClassLoader(), new Class<?>[]{LevelAccessor.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getBlockState" -> at((BlockPos) arguments[0]);
                    case "getFluidState" -> at((BlockPos) arguments[0]).getFluidState();
                    case "scheduleTick" -> { scheduledFluidTicks++; yield null; }
                    case "toString" -> "in-memory block neighborhood";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == arguments[0];
                    default -> throw new UnsupportedOperationException("Unexpected neighborhood operation: " + method);
                });

        private BlockState at(BlockPos position) {
            return blocks.getOrDefault(position, Blocks.AIR.defaultBlockState());
        }

        private void put(BlockPos position, BlockState state) {
            blocks.put(position, state);
        }

        private void remove(BlockPos position) {
            blocks.remove(position);
        }
    }

    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
