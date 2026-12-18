package com.voxelutopia.ultramarine.world.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class ExtendedBlockHit {
    private static final double EPSILON = 1.0E-7;
    private static final double VALIDATION_LIMIT = 0.9999999;
    private ExtendedBlockHit() {
    }

    public static Vec3 validationDelta(BlockState state, BlockGetter level, BlockPos pos,
                                       Vec3 hit, Vec3 delta, CollisionContext context) {
        if (Math.abs(delta.x) < 1.0000001 && Math.abs(delta.y) < 1.0000001 && Math.abs(delta.z) < 1.0000001) {
            return delta;
        }
        if (!containsHit(state, level, pos, hit, context)) {
            return delta;
        }

        return new Vec3(clamp(delta.x), clamp(delta.y), clamp(delta.z));
    }

    public static boolean containsHit(BlockState state, BlockGetter level, BlockPos pos,
                                      Vec3 hit, CollisionContext context) {
        if (!"ultramarine".equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace())
                || !Double.isFinite(hit.x) || !Double.isFinite(hit.y) || !Double.isFinite(hit.z)) {
            return false;
        }
        double x = hit.x - pos.getX();
        double y = hit.y - pos.getY();
        double z = hit.z - pos.getZ();
        for (AABB box : state.getShape(level, pos, context).toAabbs()) {
            if (x >= box.minX - EPSILON && x <= box.maxX + EPSILON
                    && y >= box.minY - EPSILON && y <= box.maxY + EPSILON
                    && z >= box.minZ - EPSILON && z <= box.maxZ + EPSILON) {
                return true;
            }
        }
        return false;
    }

    public static BlockPos placementTarget(BlockState state, BlockGetter level, BlockPos pos,
                                           Vec3 hit, Direction face, CollisionContext context) {
        if (hit.x >= pos.getX() - EPSILON && hit.x <= pos.getX() + 1 + EPSILON
                && hit.y >= pos.getY() - EPSILON && hit.y <= pos.getY() + 1 + EPSILON
                && hit.z >= pos.getZ() - EPSILON && hit.z <= pos.getZ() + 1 + EPSILON) {
            return pos.relative(face);
        }
        if (!containsHit(state, level, pos, hit, context)) return pos.relative(face);

        BlockPos surfaceCell = BlockPos.containing(hit.x - face.getStepX() * EPSILON,
                hit.y - face.getStepY() * EPSILON, hit.z - face.getStepZ() * EPSILON);
        return surfaceCell.relative(face);
    }

    private static double clamp(double value) {
        return Math.max(-VALIDATION_LIMIT, Math.min(VALIDATION_LIMIT, value));
    }
}
