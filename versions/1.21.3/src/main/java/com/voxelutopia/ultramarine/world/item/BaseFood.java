package com.voxelutopia.ultramarine.world.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class BaseFood extends Item {
   public BaseFood(FoodProperties food, Item.Properties properties) {
      super(properties.food(food, createConsumable(food)));
   }
   private static net.minecraft.world.item.component.Consumable createConsumable(FoodProperties food) {
      var builder = net.minecraft.world.item.component.Consumable.builder();
      if (food == com.voxelutopia.ultramarine.data.ModFoods.RAW_MEAT) {
         builder.onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(
               new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HUNGER, 300, 0), com.voxelutopia.ultramarine.data.ModFoods.RAW_MEAT_HUNGER_CHANCE));
      } else if (food == com.voxelutopia.ultramarine.data.ModFoods.FISH) {
         builder.onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(
               new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HUNGER, 300, 0), com.voxelutopia.ultramarine.data.ModFoods.FISH_HUNGER_CHANCE));
         builder.onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(
               new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 200, 0), com.voxelutopia.ultramarine.data.ModFoods.FISH_POISON_CHANCE));
      }
      return builder.build();
   }

}
