package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Ultramarine;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public class PoiTypeRegistry {

    public static final ResourceKey<PoiType> COOKING_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,
            ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "cooking_poi"));
    public static final ResourceKey<PoiType> TRADE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,
            ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "trade_poi"));

    public static void registerAll() {
        PointOfInterestHelper.register(COOKING_POI.location(), 1, 1, BlockRegistry.FOOD_HAMPER.get());
        PointOfInterestHelper.register(TRADE_POI.location(), 1, 5, BlockRegistry.TEAHOUSE_FLAG.get());

        // Valid POI sections in older saves are not automatically rescanned for new mappings.
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            var pois = level.getPoiManager();
            // findBlocks uses the section palette to skip sections without either block.
            chunk.findBlocks(state -> state.is(BlockRegistry.FOOD_HAMPER.get()) || state.is(BlockRegistry.TEAHOUSE_FLAG.get()),
                    (pos, state) -> {
                        if (pois.getType(pos).isEmpty()) {
                            pois.add(pos.immutable(), PoiTypes.forState(state).orElseThrow());
                        }
                    });
        });
    }
}
