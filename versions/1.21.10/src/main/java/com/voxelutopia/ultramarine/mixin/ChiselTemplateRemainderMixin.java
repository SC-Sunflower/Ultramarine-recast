package com.voxelutopia.ultramarine.mixin;

import com.voxelutopia.ultramarine.world.item.ChiselTemplate;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ChiselTemplateRemainderMixin {
    @Inject(method = "getCraftingRemainder", at = @At("HEAD"), cancellable = true)
    private void ultramarine$keepChiselTemplate(CallbackInfoReturnable<ItemStack> callback) {
        if ((Object) this instanceof ChiselTemplate) {
            callback.setReturnValue(new ItemStack((Item) (Object) this));
        }
    }
}
