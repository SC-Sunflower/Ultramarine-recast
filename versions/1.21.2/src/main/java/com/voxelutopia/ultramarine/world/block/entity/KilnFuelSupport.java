package com.voxelutopia.ultramarine.world.block.entity;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.FuelValues;

public final class KilnFuelSupport {
    private KilnFuelSupport() {
    }

    public static boolean isFuel(FuelValues fuelValues, ItemStack stack) {
        return burnDuration(fuelValues, stack) > 0;
    }

    public static int burnDuration(FuelValues fuelValues, ItemStack stack) {
        return stack.isEmpty() ? 0 : fuelValues.burnDuration(stack);
    }
}
