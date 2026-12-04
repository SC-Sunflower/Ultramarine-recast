package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Ultramarine;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;

public class PoiTypeRegistry {
    public static final Registered<PoiType> COOKING_POI = register("cooking_poi", 1, BlockRegistry.FOOD_HAMPER.get());
    public static final Registered<PoiType> TRADE_POI = register("trade_poi", 5, BlockRegistry.TEAHOUSE_FLAG.get());

    private static Registered<PoiType> register(String name, int searchDistance, Block block) {
        ResourceLocation id = new ResourceLocation(Ultramarine.MOD_ID, name);
        PoiType value = PointOfInterestHelper.register(id, 1, searchDistance, block);
        ResourceKey<PoiType> key = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getResourceKey(value).orElseThrow();
        return new Registered<>(id, value, key);
    }
}
