package com.voxelutopia.ultramarine.data;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.Consumable;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class FoodAndToolRegressionChecks {
    private FoodAndToolRegressionChecks() {
    }

    public static int run() {
        require(ModFoods.RAW_MEAT.nutrition() == 2, "raw meat keeps its nutrition");
        require(close(ModFoods.RAW_MEAT.saturation(), 0.8F), "raw meat keeps its saturation points");
        checkEffect(ModFoods.consumableFor(ModFoods.RAW_MEAT), 1, 0.8F, "raw meat keeps its hunger effect chance");

        require(ModFoods.FISH.nutrition() == 2, "fish keeps its nutrition");
        require(close(ModFoods.FISH.saturation(), 0.8F), "fish keeps its saturation points");
        checkEffect(ModFoods.consumableFor(ModFoods.FISH), 2, 0.6F, "fish keeps both effects");

        ToolMaterial porcelain = ModTiers.BLUE_AND_WHITE_PORCELAIN;
        require(porcelain.durability() == 16, "porcelain tools keep their durability");
        require(close(porcelain.speed(), 14.0F), "porcelain tools keep their mining speed");
        require(close(porcelain.attackDamageBonus(), 5.0F), "porcelain tools keep their material damage bonus");
        require(porcelain.enchantmentValue() == 24, "porcelain tools keep their enchantability");
        require("porcelain_repair".equals(porcelain.repairItems().location().getPath()), "porcelain tools keep their repair item tag");
        return 17;
    }

    private static void checkEffect(Consumable consumable, int expectedCount, float expectedProbability, String message) {
        require(consumable != null, message + " is defined");
        require(consumable.onConsumeEffects().size() == expectedCount, message + " has the expected effect count");
        require(consumable.onConsumeEffects().get(0) instanceof ApplyStatusEffectsConsumeEffect, message + " uses status effects");
        ApplyStatusEffectsConsumeEffect effect = (ApplyStatusEffectsConsumeEffect) consumable.onConsumeEffects().get(0);
        require(close(effect.probability(), expectedProbability), message + " keeps its probability");
    }

    private static boolean close(float actual, float expected) {
        return Math.abs(actual - expected) < 0.0001F;
    }

}
