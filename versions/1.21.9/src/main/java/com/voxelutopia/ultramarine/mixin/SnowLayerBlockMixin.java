package com.voxelutopia.ultramarine.mixin;

import com.voxelutopia.ultramarine.world.block.SnowRoofRidge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SnowLayerBlock.class)
public abstract class SnowLayerBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void ultramarine$absorbSnowOnRoofRidge(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        BlockState below = level.getBlockState(pos.below());
        if (below.getBlock() instanceof SnowRoofRidge ridge && below.getValue(SnowRoofRidge.SNOW_LAYERS) < 15) {
            ridge.handleSnow(below, level, pos.below());
            level.setBlockAndUpdate(pos, SnowRoofRidge.consumeOneSnowLayer(state));
            ci.cancel();
        }
    }
}
