package com.voxelutopia.ultramarine.mixin;

import com.voxelutopia.ultramarine.world.block.ExtendedOutlineRaycast;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockGetter.class)
public interface BlockGetterMixin {
    @Inject(method = "clip", at = @At("RETURN"), cancellable = true)
    private void ultramarine$pickExtendedOutline(ClipContext context, CallbackInfoReturnable<BlockHitResult> callback) {
        callback.setReturnValue(ExtendedOutlineRaycast.clip((BlockGetter) this, context, callback.getReturnValue()));
    }
}
