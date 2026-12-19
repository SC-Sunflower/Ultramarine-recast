package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.Vec3;
import com.voxelutopia.ultramarine.Assertions;

public final class ExtendedBlockHitRegressionChecks {
    private static int checks;

    private ExtendedBlockHitRegressionChecks() {
    }

    public static int run() {
        BlockState table = BlockRegistry.HIGH_TABLE_WITH_WHITE_TOP.get().defaultBlockState();
        Vec3 top = new Vec3(0.5, 2.0, 0.5);
        require(accepted(validate(table, top)), "real table top outside the anchor cell passes packet bounds");
        Vec3 impossible = new Vec3(0.5, 2.01, 0.5);
        require(!accepted(validate(table, impossible)), "a hit beyond the true table outline is rejected");
        require(!accepted(validate(table, new Vec3(0.01, 2.0, 0.01))), "empty space beside the outline is rejected");
        require(!accepted(validate(Blocks.STONE.defaultBlockState(), top)), "vanilla blocks retain vanilla packet bounds");
        require(!accepted(validate(table, new Vec3(Double.NaN, 2, 0.5))), "NaN hit coordinates are rejected");
        require(!accepted(validate(table, new Vec3(0.5, Double.POSITIVE_INFINITY, 0.5))), "infinite hit coordinates are rejected");
        Vec3 ordinary = new Vec3(0.5, 1.0, 0.5);
        require(validate(table, ordinary).equals(ordinary.subtract(Vec3.atCenterOf(BlockPos.ZERO))),
                "ordinary hit deltas are unchanged");
        try {
            require(java.util.Arrays.stream(Class.forName("net.minecraft.server.network.ServerGamePacketListenerImpl")
                            .getDeclaredMethods()).anyMatch(method -> method.getName().contains("ultramarine$validateExtendedHit")),
                    "the packet compatibility hook is actually applied to the vanilla server listener");
        } catch (ClassNotFoundException missing) {
            throw new AssertionError(missing);
        }
        checkShapeBounds();
        checkExtendedRays();
        checkReportedFurnitureRays();
        return checks;
    }

    private static void checkReportedFurnitureRays() {
        Block[] furniture = {
                BlockRegistry.STREETLIGHT_POLE.get(), BlockRegistry.RED_LANTERN_STREETLIGHT.get(),
                BlockRegistry.HANGING_RED_LANTERN_STREETLIGHT.get(), BlockRegistry.OCTAGONAL_PALACE_LANTERN.get(),
                BlockRegistry.STANDING_LAMP.get(), BlockRegistry.PAINTED_SCREEN.get(),
                BlockRegistry.LARGE_LANDSCAPE_PAINTING_SCREEN.get(), BlockRegistry.HIGH_TABLE_WITH_WHITE_TOP.get(),
                BlockRegistry.EBONY_CABINET.get(), BlockRegistry.CENSER_TABLE.get(), BlockRegistry.WOODEN_POLES.get(),
                BlockRegistry.TEAHOUSE_FLAG.get(), BlockRegistry.TALL_ROYAL_ROSEWOOD_WINDOW.get()
        };
        BlockPos anchor = new BlockPos(-14, -60, 1);
        for (Block block : furniture) {
            BlockState state = block.defaultBlockState();
            SparseBlocks world = new SparseBlocks(Map.of(anchor, state));
            var shape = state.getShape(world, anchor, CollisionContext.empty());
            AABB bounds = shape.bounds();
            AABB top = shape.toAabbs().stream().max(java.util.Comparator.comparingDouble(box -> box.maxY)).orElseThrow();
            Vec3 target = new Vec3(anchor.getX() + (top.minX + top.maxX) / 2,
                    anchor.getY() + top.maxY - (top.maxY - top.minY) / 4,
                    anchor.getZ() + (top.minZ + top.maxZ) / 2);
            for (Direction side : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP}) {
                Vec3 from = switch (side) {
                    case NORTH -> new Vec3(target.x, target.y, anchor.getZ() + bounds.minZ - 3);
                    case SOUTH -> new Vec3(target.x, target.y, anchor.getZ() + bounds.maxZ + 3);
                    case WEST -> new Vec3(anchor.getX() + bounds.minX - 3, target.y, target.z);
                    case EAST -> new Vec3(anchor.getX() + bounds.maxX + 3, target.y, target.z);
                    case UP -> new Vec3(target.x, anchor.getY() + bounds.maxY + 3, target.z);
                    default -> throw new AssertionError(side);
                };
                BlockHitResult hit = ray(world, from, target, ClipContext.Block.OUTLINE);
                String scenario = Registry.BLOCK.getKey(block) + " from " + side;
                require(hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(anchor),
                        "actual upper furniture ray resolves the original block: " + scenario);

                Vec3 delta = hit.getLocation().subtract(Vec3.atCenterOf(anchor));
                require(accepted(ExtendedBlockHit.validationDelta(state, world, anchor,
                                hit.getLocation(), delta, CollisionContext.empty())),
                        "the real furniture intersection passes the server packet bounds: " + scenario);
            }
        }
    }

    private static void checkShapeBounds() {
        int states = 0;
        double min = 0;
        double max = 1;
        for (var block : Registry.BLOCK) {
            if (!"ultramarine".equals(Registry.BLOCK.getKey(block).getNamespace())) continue;
            for (var state : block.getStateDefinition().getPossibleStates()) {
                for (var box : state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).toAabbs()) {
                    min = Math.min(min, Math.min(box.minX, Math.min(box.minY, box.minZ)));
                    max = Math.max(max, Math.max(box.maxX, Math.max(box.maxY, box.maxZ)));
                }
                states++;
            }
        }
        require(min >= -2 && max <= 3, "registered shapes fit the bounded two-cell anchor search");
        System.out.println("Checked " + states + " outline states; local coordinate range [" + min + ", " + max + "].");
    }

    private static void checkExtendedRays() {
        var table = BlockRegistry.HIGH_TABLE_WITH_WHITE_TOP.get().defaultBlockState();
        SparseBlocks world = new SparseBlocks(Map.of(BlockPos.ZERO, table));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Vec3 from = new Vec3(0.5 + direction.getStepX() * 3, 1.75, 0.5 + direction.getStepZ() * 3);
            BlockHitResult result = ray(world, from, new Vec3(0.5, 1.75, 0.5), ClipContext.Block.OUTLINE);
            require(result.getType() == HitResult.Type.BLOCK && result.getBlockPos().equals(BlockPos.ZERO),
                    "outline ray selects the upper table from " + direction);
        }
        BlockHitResult collision = ray(world, new Vec3(-3, 1.75, 0.5), new Vec3(0.5, 1.75, 0.5), ClipContext.Block.COLLIDER);
        require(collision.getType() == HitResult.Type.MISS, "collision rays retain vanilla traversal");
        BlockPos wallPos = new BlockPos(-1, 1, 0);
        world = new SparseBlocks(Map.of(BlockPos.ZERO, table, wallPos, Blocks.STONE.defaultBlockState()));
        require(ray(world, new Vec3(-3, 1.75, 0.5), new Vec3(0.5, 1.75, 0.5), ClipContext.Block.OUTLINE)
                        .getBlockPos().equals(wallPos), "a solid wall occludes extended decorative outlines");
        var hanging = BlockRegistry.HANGING_RED_LANTERN_STREETLIGHT.get().defaultBlockState();
        world = new SparseBlocks(Map.of(BlockPos.ZERO, hanging));
        require(ray(world, new Vec3(-2, -0.25, 0.5), new Vec3(0.5, -0.25, 0.5), ClipContext.Block.OUTLINE)
                        .getType() == HitResult.Type.BLOCK, "hanging lantern is selected from beside its lower body");
        require(ray(world, new Vec3(0.5, -2, 0.5), new Vec3(0.5, 1, 0.5), ClipContext.Block.OUTLINE)
                        .getBlockPos().equals(BlockPos.ZERO), "hanging lantern is selected from below");
    }

    private static BlockHitResult ray(BlockGetter world, Vec3 from, Vec3 to, ClipContext.Block type) {
        return world.clip(new ClipContext(from, to, type, ClipContext.Fluid.NONE, new CollisionTestEntity()));
    }

    private record SparseBlocks(Map<BlockPos, BlockState> states) implements BlockGetter {
        public BlockState getBlockState(BlockPos pos) { return states.getOrDefault(pos, Blocks.AIR.defaultBlockState()); }
        public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
        public BlockEntity getBlockEntity(BlockPos pos) { return null; }
        public int getHeight() { return 384; }
        public int getMinBuildHeight() { return -64; }
    }

    private static final class CollisionTestEntity extends Entity {
        @Override
        public net.minecraft.network.protocol.Packet<?> getAddEntityPacket() {
            throw new UnsupportedOperationException("Collision test entities are local to the test");
        }

        CollisionTestEntity() {
            super(EntityType.PIG, null);
        }

        @Override protected void defineSynchedData() { }
        @Override protected void readAdditionalSaveData(CompoundTag tag) { }
        @Override protected void addAdditionalSaveData(CompoundTag tag) { }
    }
    private static Vec3 validate(BlockState state, Vec3 hit) {
        return ExtendedBlockHit.validationDelta(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO,
                hit, hit.subtract(Vec3.atCenterOf(BlockPos.ZERO)), CollisionContext.empty());
    }

    private static boolean accepted(Vec3 delta) {
        return Math.abs(delta.x) < 1.0000001 && Math.abs(delta.y) < 1.0000001 && Math.abs(delta.z) < 1.0000001;
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
