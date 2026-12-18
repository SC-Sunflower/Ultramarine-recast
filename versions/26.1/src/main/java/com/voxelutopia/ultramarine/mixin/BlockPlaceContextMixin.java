package com.voxelutopia.ultramarine.mixin;

import com.voxelutopia.ultramarine.world.block.ExtendedBlockHit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockPlaceContext.class)
public abstract class BlockPlaceContextMixin {
    @Redirect(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/BlockHitResult;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;relative(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;"), require = 1)
    private BlockPos ultramarine$placeBesideExtendedSurface(BlockPos pos, Direction face, Level level,
                                                          Player player, InteractionHand hand, ItemStack stack, BlockHitResult hit) {
        return ExtendedBlockHit.placementTarget(level.getBlockState(pos), level, pos, hit.getLocation(), face,
                player == null ? CollisionContext.empty() : CollisionContext.of(player));
    }
}
