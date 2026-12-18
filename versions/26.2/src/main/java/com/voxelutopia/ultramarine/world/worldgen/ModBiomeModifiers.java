package com.voxelutopia.ultramarine.world.worldgen;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModBiomeModifiers {
    private static final ResourceKey<PlacedFeature> OVERWORLD_JADE_ORE = key("overworld_jade_ore_placed");
    private static final ResourceKey<PlacedFeature> OVERWORLD_MAGNESITE_ORE = key("overworld_magnesite_ore_placed");
    private static final ResourceKey<PlacedFeature> OVERWORLD_HEMATITE_ORE = key("overworld_hematite_ore_placed");
    private static final ResourceKey<PlacedFeature> NETHER_COBALT_ORE = key("nether_cobalt_ore_placed");

    private ModBiomeModifiers() {
    }

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
                GenerationStep.Decoration.UNDERGROUND_ORES, OVERWORLD_JADE_ORE);
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
                GenerationStep.Decoration.UNDERGROUND_ORES, OVERWORLD_MAGNESITE_ORE);
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
                GenerationStep.Decoration.UNDERGROUND_ORES, OVERWORLD_HEMATITE_ORE);
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_NETHER),
                GenerationStep.Decoration.UNDERGROUND_ORES, NETHER_COBALT_ORE);
    }

    private static ResourceKey<PlacedFeature> key(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath("ultramarine", name));
    }
}
