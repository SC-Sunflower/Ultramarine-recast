package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.trading.TradeSet;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class VillagerTradeSetRegressionChecks {
    private VillagerTradeSetRegressionChecks() {
    }

    public static int run() {
        for (int level = 1; level <= 5; level++) {
            ResourceKey<TradeSet> key = VillagerProfessionRegistry.COOK.get().getTrades(level);
            String expectedId = "ultramarine:cook/level_" + level;
            require(key != null && expectedId.equals(key.identifier().toString()),
                    "cook profession points at trade set " + expectedId);
            String resource = "data/ultramarine/trade_set/cook/level_" + level + ".json";
            require(VillagerTradeSetRegressionChecks.class.getClassLoader().getResource(resource) != null,
                    "cook profession trade set exists at " + resource);
        }
        return 10;
    }

}
