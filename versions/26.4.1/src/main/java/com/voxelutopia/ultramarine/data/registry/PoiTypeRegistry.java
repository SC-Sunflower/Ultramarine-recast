package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Block;

import java.util.Set;

public final class PoiTypeRegistry {
    public static PoiType COOKING_POI;
    public static PoiType TRADE_POI;

    private PoiTypeRegistry() { }

    public static void registerModPOI() {
        COOKING_POI = register("cooking_poi", BlockRegistry.FOOD_HAMPER.get(), 1);
        TRADE_POI = register("trade_poi", BlockRegistry.TEAHOUSE_FLAG.get(), 5);
    }

    private static PoiType register(String name, Block block, int validRange) {
        var key = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Identifier.fromNamespaceAndPath("ultramarine", name));
        return PoiTypes.register(key, Set.copyOf(block.getStateDefinition().getPossibleStates()), 1, validRange).value();
    }
}
