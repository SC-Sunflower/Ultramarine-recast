package com.voxelutopia.ultramarine.data;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.RandomSource;

public class ModFoods {
   public static final float RAW_MEAT_HUNGER_CHANCE = 0.8F;
   public static final float FISH_HUNGER_CHANCE = 0.6F;
   public static final float FISH_POISON_CHANCE = 0.4F;
   public static FoodProperties MOONCAKE;
   public static FoodProperties MUNG_BEAN_CAKE;
   public static FoodProperties RAW_MEAT;
   public static FoodProperties COOKED_MEAT;
   public static FoodProperties BAOZI;
   public static FoodProperties FISH;

   public static void applyFoodEffects(FoodProperties food, Player player) {
      RandomSource random = player.getRandom();
      if (food == RAW_MEAT && random.nextFloat() < 0.8F) {
         player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0));
      } else if (food == FISH) {
         if (random.nextFloat() < 0.6F) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 0));
         }
         if (random.nextFloat() < 0.4F) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
         }
      }
   }

   public static void registerModFoods() {
      MOONCAKE = new Builder().nutrition(2).saturationModifier(0.1F).build();
      MUNG_BEAN_CAKE = new Builder().nutrition(2).saturationModifier(0.1F).build();
      RAW_MEAT = new Builder().nutrition(2).saturationModifier(0.2F).build();
      COOKED_MEAT = new Builder().nutrition(4).saturationModifier(0.5F).build();
      BAOZI = new Builder().nutrition(2).saturationModifier(1.0F).build();
      FISH = new Builder()
         .nutrition(2)
         .saturationModifier(0.2F)
         
         
         .build();
   }
}
