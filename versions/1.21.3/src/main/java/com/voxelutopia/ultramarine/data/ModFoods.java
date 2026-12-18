package com.voxelutopia.ultramarine.data;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public class ModFoods {

    public static final FoodProperties MOONCAKE = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties MUNG_BEAN_CAKE = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties RAW_MEAT = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build();
    public static final Consumable RAW_MEAT_CONSUMABLE = Consumable.builder()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0), 0.8F))
            .build();
    public static final FoodProperties COOKED_MEAT = (new FoodProperties.Builder()).nutrition(4).saturationModifier(0.5F).build();
    public static final FoodProperties BAOZI = (new FoodProperties.Builder()).nutrition(2).saturationModifier(1.0F).build();
    public static final FoodProperties FISH = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build();
    public static final Consumable FISH_CONSUMABLE = Consumable.builder()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0), 0.6F))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 200, 0), 0.4F))
            .build();

    public static Consumable consumableFor(FoodProperties food) {
        if (food == RAW_MEAT) {
            return RAW_MEAT_CONSUMABLE;
        }
        if (food == FISH) {
            return FISH_CONSUMABLE;
        }
        return null;
    }
}
