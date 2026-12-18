package com.voxelutopia.ultramarine.data;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.player.Player;

public class ModFoods {

    public static final FoodProperties MOONCAKE = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties MUNG_BEAN_CAKE = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties RAW_MEAT = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F)
            .build();
    public static final FoodProperties COOKED_MEAT = (new FoodProperties.Builder()).nutrition(4).saturationModifier(0.5F).build();
    public static final FoodProperties BAOZI = (new FoodProperties.Builder()).nutrition(2).saturationModifier(1.0F).build();
    public static final FoodProperties FISH = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F)
            .build();

    public static final float RAW_MEAT_HUNGER_CHANCE = 0.8F;
    public static final float FISH_HUNGER_CHANCE = 0.6F;
    public static final float FISH_POISON_CHANCE = 0.4F;

    public static void applyFoodEffects(FoodProperties food, Player player) {
        if (player.level().isClientSide()) return;
        if (food == RAW_MEAT && player.getRandom().nextFloat() < RAW_MEAT_HUNGER_CHANCE) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0));
        } else if (food == FISH) {
            if (player.getRandom().nextFloat() < FISH_HUNGER_CHANCE) player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0));
            if (player.getRandom().nextFloat() < FISH_POISON_CHANCE) player.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
        }
    }
}
