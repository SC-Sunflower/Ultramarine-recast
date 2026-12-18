package com.voxelutopia.ultramarine.mixin;

import com.voxelutopia.ultramarine.data.registry.BlockRegistrationContext;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Item.class)
public abstract class ItemPropertiesIdMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static Item.Properties ultramarine$setRegisteredItemId(Item.Properties properties) {
        var itemKey = BlockRegistrationContext.currentItemKey();
        return itemKey == null ? properties : properties.setId(itemKey);
    }
}
