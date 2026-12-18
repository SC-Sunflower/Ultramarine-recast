package com.voxelutopia.ultramarine.world.item;

import com.voxelutopia.ultramarine.data.ModFoods;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public class BaseFood extends Item {
    public BaseFood(FoodProperties food, Item.Properties properties) {
        super(properties.food(food, createConsumable(food)));
    }

    private static Consumable createConsumable(FoodProperties food) {
        Consumable.Builder builder = Consumable.builder();
        if (food == ModFoods.RAW_MEAT) {
            builder.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0), 0.8F));
        } else if (food == ModFoods.FISH) {
            builder.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0), 0.6F))
                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 200, 0), 0.4F));
        }
        return builder.build();
    }
}
