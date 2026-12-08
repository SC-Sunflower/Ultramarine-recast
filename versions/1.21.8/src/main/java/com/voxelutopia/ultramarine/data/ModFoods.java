package com.voxelutopia.ultramarine.data;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

import java.util.List;

public final class ModFoods {
    public static final FoodProperties MOONCAKE = food(2, 0.1F);
    public static final FoodProperties MUNG_BEAN_CAKE = food(2, 0.1F);
    public static final FoodProperties RAW_MEAT = food(2, 0.2F);
    public static final FoodProperties COOKED_MEAT = food(4, 0.5F);
    public static final FoodProperties BAOZI = food(2, 1.0F);
    public static final FoodProperties FISH = food(2, 0.2F);

    public static final Consumable PLAIN_CONSUMABLE = Consumable.builder().build();
    public static final Consumable RAW_MEAT_CONSUMABLE = Consumable.builder()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0), 0.8F))
            .build();
    public static final Consumable FISH_CONSUMABLE = Consumable.builder()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0), 0.6F))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 200, 0), 0.4F))
            .build();

    private ModFoods() {
    }

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties(nutrition, saturation, false);
    }

    public static List<ConsumeEffect> consumeEffects(FoodProperties food) {
        if (food == RAW_MEAT) {
            return RAW_MEAT_CONSUMABLE.onConsumeEffects();
        }
        if (food == FISH) {
            return FISH_CONSUMABLE.onConsumeEffects();
        }
        return PLAIN_CONSUMABLE.onConsumeEffects();
    }

    public static ItemUseAnimation useAnimation() {
        return ItemUseAnimation.EAT;
    }
}
