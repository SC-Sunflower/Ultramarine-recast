package com.voxelutopia.ultramarine.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.voxelutopia.ultramarine.world.block.ExtendedBlockHit;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow public ServerPlayer player;

    @WrapOperation(method = "handleUseItemOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 ultramarine$validateExtendedHit(Vec3 location, Vec3 center, Operation<Vec3> original,
                                                 @Local(argsOnly = true) ServerboundUseItemOnPacket packet) {
        BlockHitResult hit = packet.getHitResult();
        return ExtendedBlockHit.validationDelta(this.player.level().getBlockState(hit.getBlockPos()),
                this.player.level(), hit.getBlockPos(), location, original.call(location, center), CollisionContext.of(this.player));
    }
}
