package com.voxelutopia.ultramarine.world.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.effect.MobEffectInstance;
import com.voxelutopia.ultramarine.data.ModFoods;

public class BaseFood extends Item {
   public BaseFood(FoodProperties food, Item.Properties properties) {
      super(properties.food(food, createConsumable(food)));
   }

   private static Consumable createConsumable(FoodProperties food) {
      if (food == ModFoods.RAW_MEAT) {
         return Consumable.builder().onConsume(new ApplyStatusEffectsConsumeEffect(
               new MobEffectInstance(net.minecraft.world.effect.MobEffects.HUNGER, 300, 0), ModFoods.RAW_MEAT_HUNGER_CHANCE)).build();
      }
      if (food == ModFoods.FISH) {
         return Consumable.builder()
               .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.HUNGER, 300, 0), ModFoods.FISH_HUNGER_CHANCE))
               .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 200, 0), ModFoods.FISH_POISON_CHANCE))
               .build();
      }
      return Consumable.builder().build();
   }
}
