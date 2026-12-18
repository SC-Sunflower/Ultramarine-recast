package com.voxelutopia.ultramarine.data.registry;

import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public final class PoiTypeRegistry {
    public static PoiType COOKING_POI;
    public static PoiType TRADE_POI;

    private PoiTypeRegistry() { }

    public static void registerModPOI() {
        COOKING_POI = PoiHelper.register(
                Identifier.fromNamespaceAndPath("ultramarine", "cooking_poi"), 1, 1, BlockRegistry.FOOD_HAMPER.get());
        TRADE_POI = PoiHelper.register(
                Identifier.fromNamespaceAndPath("ultramarine", "trade_poi"), 1, 5, BlockRegistry.TEAHOUSE_FLAG.get());
    }
}
