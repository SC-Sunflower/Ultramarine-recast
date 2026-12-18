package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class RailingRegressionChecks {
    private RailingRegressionChecks() {
    }

    public static int runWithoutTagLookups() {
        return checkFlatRailingShapes() + checkSlantShapes();
    }

    public static int run() {
        int checks = checkFlatRailingShapes();
        checks += checkSlantShapes();
        checks += checkSlantConnections();
        checks += checkDiagonalNeighborUpdates();
        return checks;
    }

    private static int checkFlatRailingShapes() {
        int checks = 0;
        for (RailingBlock railing : java.util.List.of((RailingBlock) BlockRegistry.WHITE_MARBLE_RAILING.get(),
                (RailingBlock) BlockRegistry.CARVED_WOODEN_RAILING.get())) {
            for (BlockState state : railing.getStateDefinition().getPossibleStates()) {
                if (state.getValue(RailingBlock.SHIFTED)) continue;
                VoxelShape normal = railing.getShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
                BlockState shifted = state.setValue(RailingBlock.SHIFTED, true);
                VoxelShape outline = railing.getShape(shifted, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
                VoxelShape collision = railing.getCollisionShape(shifted, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
                require(equalShape(outline, normal.move(0, -0.5, 0)), "shifted railing outline follows its model down half a block");
                require(equalShape(collision, outline), "shifted railing collision follows its outline");
                checks += 2;
            }
        }
        return checks;
    }

    private static int checkSlantShapes() {
        RailingSlant slant = (RailingSlant) BlockRegistry.WHITE_MARBLE_RAILING_SLANT.get();
        int checks = 0;
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState high = slant.defaultBlockState().setValue(RailingSlant.FACING, facing).setValue(RailingSlant.SHIFTED, true);
            BlockState low = high.setValue(RailingSlant.SHIFTED, false);
            VoxelShape highShape = slant.getShape(high, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
            VoxelShape lowShape = slant.getShape(low, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
            require(close(highShape.bounds().minY, 0) && close(highShape.bounds().maxY, 28.0 / 16), "high slant outline covers the visible post height");
            require(equalShape(lowShape, highShape.move(0, -0.5, 0)), "false shifted slant state uses the model lowered half a block");
            require(equalShape(slant.getCollisionShape(low, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()), lowShape), "slant collision follows its low model");
            checks += 3;
        }
        return checks;
    }

    private static int checkSlantConnections() {
        RailingBlock railing = (RailingBlock) BlockRegistry.WHITE_MARBLE_RAILING.get();
        RailingSlant slant = (RailingSlant) BlockRegistry.WHITE_MARBLE_RAILING_SLANT.get();
        int checks = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                for (boolean selfShifted : new boolean[]{false, true}) {
                    for (boolean slantShifted : new boolean[]{false, true}) {
                        for (int dy = -1; dy <= 1; dy++) {
                            BlockState slantState = slant.defaultBlockState().setValue(RailingSlant.FACING, facing).setValue(RailingSlant.SHIFTED, slantShifted);
                            BlockPos neighbor = BlockPos.ZERO.relative(direction).offset(0, dy, 0);
                            LevelAccessor level = levelWithStates(new HashMap<>(Map.of(neighbor, slantState)));
                            BlockState actual = railing.updateConnections(railing.defaultBlockState().setValue(RailingBlock.SHIFTED, selfShifted), level, BlockPos.ZERO);
                            boolean expected = dy == 0 && ((!selfShifted && !slantShifted && direction == facing.getOpposite())
                                    || (!selfShifted && slantShifted && direction == facing)
                                    || (selfShifted && !slantShifted && direction == facing))
                                    || dy == -1 && selfShifted && slantShifted && direction == facing.getOpposite();
                            require(actual.getValue(connectionProperty(direction)) == expected,
                                    "railing joins only matching slant endpoints: direction=" + direction + ", facing=" + facing
                                            + ", selfShifted=" + selfShifted + ", slantShifted=" + slantShifted + ", dy=" + dy);
                            checks++;
                        }
                    }
                }
            }
            BlockPos adjacent = BlockPos.ZERO.relative(direction);
            BlockState highSlant = slant.defaultBlockState().setValue(RailingSlant.FACING, direction.getOpposite()).setValue(RailingSlant.SHIFTED, true);
            Map<BlockPos, BlockState> stacked = new HashMap<>(Map.of(adjacent.below(), highSlant, adjacent, highSlant));
            BlockState actual = railing.updateConnections(railing.defaultBlockState().setValue(RailingBlock.SHIFTED, true), levelWithStates(stacked), BlockPos.ZERO);
            require(actual.getValue(connectionProperty(direction)), "a nonconnecting slant in the adjacent cell does not hide a matching endpoint below");
            checks++;
        }
        return checks;
    }

    private static int checkDiagonalNeighborUpdates() {
        RailingBlock railing = (RailingBlock) BlockRegistry.WHITE_MARBLE_RAILING.get();
        RailingSlant slant = (RailingSlant) BlockRegistry.WHITE_MARBLE_RAILING_SLANT.get();
        int checks = 0;
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos slantPos = BlockPos.ZERO;
            BlockPos railingPos = slantPos.relative(facing).above();
            BlockState highSlant = slant.defaultBlockState().setValue(RailingSlant.FACING, facing).setValue(RailingSlant.SHIFTED, true);
            BlockState flat = railing.defaultBlockState().setValue(RailingBlock.SHIFTED, true);
            Map<BlockPos, BlockState> states = new HashMap<>(Map.of(slantPos, highSlant, railingPos, flat));
            LevelAccessor level = levelWithStates(states);
            highSlant.updateIndirectNeighbourShapes(level, slantPos, Block.UPDATE_ALL);
            require(states.get(railingPos).getValue(connectionProperty(facing.getOpposite())), "placing a high slant updates the railing diagonally above");
            BlockState lowSlant = highSlant.setValue(RailingSlant.SHIFTED, false);
            states.put(slantPos, lowSlant);
            lowSlant.updateIndirectNeighbourShapes(level, slantPos, Block.UPDATE_ALL);
            require(!states.get(railingPos).getValue(connectionProperty(facing.getOpposite())), "lowering a slant clears its old diagonal connection");
            states.put(slantPos, highSlant);
            highSlant.updateIndirectNeighbourShapes(level, slantPos, Block.UPDATE_ALL);
            states.put(slantPos, Blocks.AIR.defaultBlockState());
            highSlant.updateIndirectNeighbourShapes(level, slantPos, Block.UPDATE_ALL);
            require(!states.get(railingPos).getValue(connectionProperty(facing.getOpposite())), "removing a slant clears its old diagonal connection");
            checks += 3;
        }
        return checks;
    }

    private static BooleanProperty connectionProperty(Direction direction) {
        return switch (direction) {
            case NORTH -> RailingBlock.NORTH;
            case EAST -> RailingBlock.EAST;
            case SOUTH -> RailingBlock.SOUTH;
            case WEST -> RailingBlock.WEST;
            default -> throw new IllegalArgumentException("Not horizontal: " + direction);
        };
    }

    private static LevelAccessor levelWithStates(Map<BlockPos, BlockState> states) {
        return (LevelAccessor) Proxy.newProxyInstance(RailingRegressionChecks.class.getClassLoader(), new Class<?>[]{LevelAccessor.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getBlockState" -> states.getOrDefault(args[0], Blocks.AIR.defaultBlockState());
                    case "getFluidState" -> Fluids.EMPTY.defaultFluidState();
                    case "isClientSide" -> false;
                    case "setBlock" -> {
                        states.put(((BlockPos) args[0]).immutable(), (BlockState) args[1]);
                        yield true;
                    }
                    default -> null;
                });
    }

    private static boolean equalShape(VoxelShape a, VoxelShape b) {
        return !Shapes.joinIsNotEmpty(a, b, BooleanOp.NOT_SAME);
    }

    private static boolean close(double a, double b) {
        return Math.abs(a - b) < 0.00001;
    }

}
