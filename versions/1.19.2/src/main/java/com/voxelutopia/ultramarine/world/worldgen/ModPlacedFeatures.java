package com.voxelutopia.ultramarine.world.worldgen;

import com.voxelutopia.ultramarine.Ultramarine;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class ModPlacedFeatures {

    public static final ResourceKey<PlacedFeature> OVERWORLD_JADE_ORE_PLACED_KEY = key("overworld_jade_ore_placed");
    public static final ResourceKey<PlacedFeature> OVERWORLD_MAGNESITE_ORE_PLACED_KEY = key("overworld_magnesite_ore_placed");
    public static final ResourceKey<PlacedFeature> OVERWORLD_HEMATITE_ORE_PLACED_KEY = key("overworld_hematite_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_COBALT_ORE_PLACED_KEY = key("nether_cobalt_ore_placed");

    public static ResourceKey<PlacedFeature> key(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(Ultramarine.MOD_ID, name));
    }
}
