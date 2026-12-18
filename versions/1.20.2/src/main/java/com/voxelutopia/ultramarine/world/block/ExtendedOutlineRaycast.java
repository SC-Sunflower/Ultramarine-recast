package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.Ultramarine;

import com.voxelutopia.ultramarine.mixin.ClipContextAccessor;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ExtendedOutlineRaycast {
    private static final double MIN_DISTANCE = 1.0E-7;
    private static final int ANCHOR_RADIUS = 2;
    private static final double MAX_DISTANCE = 64.0;

    private ExtendedOutlineRaycast() {
    }

    public static BlockHitResult clip(BlockGetter level, ClipContext context, BlockHitResult original) {
        if (((ClipContextAccessor) context).ultramarine$getBlockMode() != ClipContext.Block.OUTLINE) {
            return original;
        }
        Vec3 from = context.getFrom();
        Vec3 end = original.getType() == HitResult.Type.MISS ? context.getTo() : original.getLocation();
        Vec3 difference = end.subtract(from);
        double distance = difference.length();
        if (!Double.isFinite(distance) || distance < MIN_DISTANCE) return original;
        if (distance > MAX_DISTANCE) end = from.add(difference.scale(MAX_DISTANCE / distance));
        Vec3 to = end;
        BlockHitResult[] closest = {original};
        double[] closestDistance = {from.distanceToSqr(original.getLocation())};
        LongOpenHashSet visited = new LongOpenHashSet();
        BlockGetter.traverseBlocks(from, to, context, (ray, cell) -> {
            for (BlockPos candidate : BlockPos.betweenClosed(cell.offset(-ANCHOR_RADIUS, -ANCHOR_RADIUS, -ANCHOR_RADIUS),
                    cell.offset(ANCHOR_RADIUS, ANCHOR_RADIUS, ANCHOR_RADIUS))) {
                if (!visited.add(candidate.asLong())) continue;
                var state = level.getBlockState(candidate);
                if (!Ultramarine.MOD_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace())) continue;
                var shape = ray.getBlockShape(state, level, candidate);
                if (shape.isEmpty()) continue;
                var bounds = shape.bounds();
                if (bounds.minX >= 0 && bounds.minY >= 0 && bounds.minZ >= 0
                        && bounds.maxX <= 1 && bounds.maxY <= 1 && bounds.maxZ <= 1) continue;
                BlockHitResult hit = level.clipWithInteractionOverride(from, to, candidate.immutable(), shape, state);
                if (hit != null) {
                    double squaredDistance = from.distanceToSqr(hit.getLocation());
                    if (squaredDistance < closestDistance[0]) {
                        closest[0] = hit;
                        closestDistance[0] = squaredDistance;
                    }
                }
            }
            return null;
        }, ray -> null);
        return closest[0];
    }
}
