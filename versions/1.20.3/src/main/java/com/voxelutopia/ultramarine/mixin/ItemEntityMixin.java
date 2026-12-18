package com.voxelutopia.ultramarine.mixin;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Shadow
    private int age;

    @Inject(method = "tick", at = @At("HEAD"))
    private void ultramarine$convertFiredBrickInWater(CallbackInfo callback) {
        ItemEntity entity = (ItemEntity) (Object) this;
        if (entity.level().isClientSide() || age < 5999 || !entity.isInWater()) {
            return;
        }

        ItemStack stack = entity.getItem();
        if (!stack.is(ItemRegistry.FIRED_BRICK.get())) {
            return;
        }

        entity.setItem(new ItemStack(ItemRegistry.CYAN_BRICK.get(), stack.getCount()));
        entity.level().playSound(null, entity, SoundEvents.LAVA_EXTINGUISH, SoundSource.NEUTRAL, 0.5F, 1.0F);
        age -= 6000;
    }
}
