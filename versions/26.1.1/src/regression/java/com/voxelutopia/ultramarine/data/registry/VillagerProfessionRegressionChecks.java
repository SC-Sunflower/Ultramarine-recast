package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Assertions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public final class VillagerProfessionRegressionChecks {
    private VillagerProfessionRegressionChecks() {
    }

    public static int run() {
        var poi = PoiTypeRegistry.COOKING_POI;
        var profession = VillagerProfessionRegistry.COOK.get();
        var poiKey = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getResourceKey(poi).orElseThrow();
        var professionKey = BuiltInRegistries.VILLAGER_PROFESSION.getResourceKey(profession).orElseThrow();
        var poiHolder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.get(poiKey.identifier()).orElseThrow();

        Assertions.require(poiKey.identifier().equals(Identifier.fromNamespaceAndPath("ultramarine", "cooking_poi")),
                "cooking workstation POI is registered under its expected key");
        Assertions.require(poi.matchingStates().contains(BlockRegistry.FOOD_HAMPER.get().defaultBlockState()),
                "food hamper default state is recognized as the cook workstation");
        Assertions.require(professionKey.identifier().equals(VillagerProfessionRegistry.COOK.getId()),
                "cook profession is registered under its expected key");
        Assertions.require(profession.heldJobSite().test(poiHolder)
                        && profession.acquirableJobSite().test(poiHolder),
                "cook profession accepts the cooking workstation POI");
        int checks = 4;
        for (var state : BlockRegistry.FOOD_HAMPER.get().getStateDefinition().getPossibleStates()) {
            Assertions.require(PoiTypes.forState(state).orElseThrow().is(poiKey),
                    "food hamper state is indexed as the cooking workstation POI: " + state);
            checks++;
        }
        return checks;
    }
}
