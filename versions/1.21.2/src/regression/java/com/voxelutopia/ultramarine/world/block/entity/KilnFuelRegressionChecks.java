package com.voxelutopia.ultramarine.world.block.entity;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.FuelValues;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class KilnFuelRegressionChecks {
    private KilnFuelRegressionChecks() {
    }

    public static int run() {
        RegistryAccess registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        FuelValues fuels = FuelValues.vanillaBurnTimes(registries, FeatureFlags.DEFAULT_FLAGS);
        ItemStack fuel = new ItemStack(Items.COAL);
        ItemStack nonFuel = new ItemStack(Items.STONE);

        require(KilnFuelSupport.isFuel(fuels, fuel), "registered coal fuel is accepted by the kiln consumer");
        require(!KilnFuelSupport.isFuel(fuels, nonFuel), "non-fuel stone is rejected by the kiln consumer");
        require(KilnFuelSupport.burnDuration(fuels, fuel) > 0, "the kiln preserves the registry burn duration");
        return 3;
    }

}
