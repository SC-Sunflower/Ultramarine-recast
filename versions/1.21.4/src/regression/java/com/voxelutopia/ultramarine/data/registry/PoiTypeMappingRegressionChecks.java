package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class PoiTypeMappingRegressionChecks {
    private PoiTypeMappingRegressionChecks() {
    }

    public static int run() {
        var expectedPoi = PoiTypeRegistry.COOKING_POI.getKey();
        var hamperStates = BlockRegistry.FOOD_HAMPER.get().getStateDefinition().getPossibleStates();
        require(!hamperStates.isEmpty(), "food hamper exposes block states for POI registration");
        int checks = 1;
        for (var state : hamperStates) {
            var poi = PoiTypes.forState(state);
            require(poi.isPresent(), "every food hamper state is discoverable as a point of interest");
            require(poi.orElseThrow().is(expectedPoi), "food hamper states map to the cooking POI");
            checks += 2;
        }
        return checks;
    }

}
