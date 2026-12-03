package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.world.block.state.StackableBlockType;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Production transform checks in an isolated JVM; not a world or multiplayer test. */
public final class ModernRegressionChecks {
    private static int checks;
    public static void main(String[] args) throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var frozen = MappedRegistry.class.getDeclaredField("frozen");
        frozen.setAccessible(true);
        frozen.setBoolean(BuiltInRegistries.BLOCK, false);
        var holders = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
        holders.setAccessible(true);
        holders.set(BuiltInRegistries.BLOCK, new java.util.IdentityHashMap<>());
        checks += RenderingRegressionChecks.run();
        checkLongTableTransforms();
        checkDecorativeTransforms();
        checkHalfBlockCollision();
        checkDirectionalSlabTransforms();
        checkPlacementAngles();
        checkRoofShapes();
        System.out.println("PASS: " + checks + " modern production transform assertions (no world started)");
    }
    private static void checkLongTableTransforms() {
        LongTableBlock table = (LongTableBlock)BlockConstruction.create("test_table", () -> new LongTableBlock(BaseBlockProperty.WOOD.copy()));
        for (BlockState state : table.getStateDefinition().getPossibleStates()) {
            for (Rotation rotation : Rotation.values()) {
                BlockState actual = table.rotate(state, rotation);
                for (Direction end : Direction.Plane.HORIZONTAL) {
                    require(connected(actual, rotation.rotate(end)) == connected(state, end), "table rotation " + state + " / " + rotation);
                }
            }
            for (Mirror mirror : Mirror.values()) {
                BlockState actual = table.mirror(state, mirror);
                require(table.mirror(actual, mirror).equals(state), "table mirror involution");
                for (Direction end : Direction.Plane.HORIZONTAL) {
                    require(connected(actual, mirror.mirror(end)) == connected(state, end), "table mirror " + state + " / " + mirror);
                }
            }
        }
    }

    private static boolean connected(BlockState state, Direction direction) {
        if (state.getValue(LongTableBlock.AXIS) != direction.getAxis()) return false;
        boolean left = direction == Direction.EAST || direction == Direction.NORTH;
        return state.getValue(left ? LongTableBlock.LEFT : LongTableBlock.RIGHT);
    }

    private static void checkDecorativeTransforms() {
        DecorativeBlock block = (DecorativeBlock)BlockConstruction.create("test_decorative", () -> new DecorativeBlock.Builder(BaseBlockProperty.WOOD).directional().diagonallyPlaceable().build());
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            for (Mirror mirror : Mirror.values()) {
                BlockState transformed = block.mirror(state, mirror);
                require(transformed.getValue(DecorativeBlock.FACING) == mirror.mirror(state.getValue(DecorativeBlock.FACING)), "decorative facing");
                require(transformed.getValue(DecorativeBlock.HORIZONTAL_FACING_SHIFT) == mirror.mirror(state.getValue(DecorativeBlock.HORIZONTAL_FACING_SHIFT)), "decorative shift");
                require(block.mirror(transformed, mirror).equals(state), "decorative mirror involution");
            }
        }
    }

    private static void checkHalfBlockCollision() {
        StackableHalfBlock block = (StackableHalfBlock)BlockConstruction.create("test_half", () -> new StackableHalfBlock(BaseBlockProperty.WOOD.copy()));
        for (StackableBlockType type : StackableBlockType.values()) {
            BlockState state = block.defaultBlockState().setValue(StackableHalfBlock.TYPE, type);
            double height = block.getCollisionShape(state, null, BlockPos.ZERO, CollisionContext.empty()).max(Direction.Axis.Y);
            require(height == (type == StackableBlockType.SINGLE ? 0.5 : 1.0), "half block collision height");
        }
    }

    private static void checkDirectionalSlabTransforms() {
        BaseHorizontalDirectionalSlab slab = (BaseHorizontalDirectionalSlab)BlockConstruction.create("test_slab", () -> new BaseHorizontalDirectionalSlab(BaseBlockProperty.TILE.copy()));
        for (BlockState state : slab.getStateDefinition().getPossibleStates()) {
            for (Rotation rotation : Rotation.values()) {
                BlockState actual = slab.rotate(state, rotation);
                require(actual.getValue(BaseHorizontalDirectionalSlab.FACING) == rotation.rotate(state.getValue(BaseHorizontalDirectionalSlab.FACING)), "ridge slab facing rotation");
                require(actual.getValue(BaseHorizontalDirectionalSlab.TYPE) == state.getValue(BaseHorizontalDirectionalSlab.TYPE), "ridge slab layer preserved");
                require(actual.getValue(BaseHorizontalDirectionalSlab.WATERLOGGED) == state.getValue(BaseHorizontalDirectionalSlab.WATERLOGGED), "ridge slab water preserved");
            }
            for (Mirror mirror : Mirror.values()) {
                BlockState actual = slab.mirror(state, mirror);
                require(actual.getValue(BaseHorizontalDirectionalSlab.FACING) == mirror.mirror(state.getValue(BaseHorizontalDirectionalSlab.FACING)), "ridge slab facing mirror");
                require(slab.mirror(actual, mirror).equals(state), "ridge slab double mirror restores state");
                require(actual.getValue(BaseHorizontalDirectionalSlab.TYPE) == state.getValue(BaseHorizontalDirectionalSlab.TYPE), "ridge slab mirror layer preserved");
                require(actual.getValue(BaseHorizontalDirectionalSlab.WATERLOGGED) == state.getValue(BaseHorizontalDirectionalSlab.WATERLOGGED), "ridge slab mirror water preserved");
            }
        }
    }

    private static void checkPlacementAngles() {
        for (int octant = 0; octant < 8; octant++) {
            float center = octant * 45.0F;
            for (int turn = -4; turn <= 4; turn++) {
                require(DiagonallyPlaceable.octaRotation(center + turn * 360.0F) == octant, "multi-turn placement direction");
                require(DiagonallyPlaceable.octaRotation(center - 22.5F + turn * 360.0F) == octant, "lower octant boundary");
                require(DiagonallyPlaceable.octaRotation(center + 22.5F + turn * 360.0F) == ((octant + 1) & 7), "upper octant boundary");
                require(DiagonallyPlaceable.octaRotation(center + 22.49F + turn * 360.0F) == octant, "inside octant boundary");
            }
        }
    }

    private static void checkRoofShapes() {
        for (RoofTiles.RoofTileType type : RoofTiles.RoofTileType.values()) {
            RoofTiles tile = (RoofTiles)BlockConstruction.create("test_roof_" + type, () -> new RoofTiles(DyeColor.BLACK, type));
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                for (boolean shifted : new boolean[]{false, true}) {
                    BlockState state = tile.defaultBlockState().setValue(RoofTiles.FACING, facing).setValue(RoofTiles.SHIFTED, shifted);
                    var first = tile.getShape(state, null, BlockPos.ZERO, CollisionContext.empty());
                    require(first == tile.getShape(state, null, BlockPos.ZERO, CollisionContext.empty()), "roof shape reused");
                    require(first.min(Direction.Axis.Y) == (shifted ? -0.5 : 0.0), "roof shape base height");
                    require(first.max(Direction.Axis.Y) == (type == RoofTiles.RoofTileType.STAIRS ? 1.0 : 0.5) - (shifted ? 0.5 : 0.0), "roof shape upper height");
                }
            }
        }
    }


    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
