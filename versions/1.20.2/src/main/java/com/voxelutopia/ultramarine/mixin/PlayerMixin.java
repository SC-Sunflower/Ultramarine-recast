package com.voxelutopia.ultramarine.mixin;

import com.voxelutopia.ultramarine.event.PlayerEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void ultramarine$modifyBreakSpeed(BlockState state, CallbackInfoReturnable<Float> callback) {
        Player player = (Player) (Object) this;
        float speed = PlayerEvents.BREAK_SPEED.invoker().modifyBreakSpeed(
                player, state, player.blockPosition(), callback.getReturnValue());
        callback.setReturnValue(speed);
    }
}
