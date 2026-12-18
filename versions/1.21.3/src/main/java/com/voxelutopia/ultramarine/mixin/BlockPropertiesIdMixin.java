package com.voxelutopia.ultramarine.mixin;

import com.voxelutopia.ultramarine.data.registry.BlockRegistrationContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Block.class)
public abstract class BlockPropertiesIdMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static BlockBehaviour.Properties ultramarine$setRegisteredBlockId(BlockBehaviour.Properties properties) {
        var blockKey = BlockRegistrationContext.currentKey();
        return blockKey == null ? properties : properties.setId(blockKey);
    }
}
