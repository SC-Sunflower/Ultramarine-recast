package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Ultramarine;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;

import java.util.function.Supplier;

public class PoiTypeRegistry {

    private static final ResourceLocation COOKING_POI_ID = ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "cooking_poi");
    private static final ResourceLocation TRADE_POI_ID = ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "trade_poi");

    public static final PoiTypeRegister POI_TYPES = new PoiTypeRegister();
    public static final PoiTypeHolder COOKING_POI = new PoiTypeHolder(COOKING_POI_ID,
            () -> PointOfInterestHelper.register(COOKING_POI_ID, 1, 1, BlockRegistry.FOOD_HAMPER.get()));
    public static final PoiTypeHolder TRADE_POI = new PoiTypeHolder(TRADE_POI_ID,
            () -> PointOfInterestHelper.register(TRADE_POI_ID, 1, 5, BlockRegistry.TEAHOUSE_FLAG.get()));

    public static final class PoiTypeRegister {
        public void registerAll() {
            COOKING_POI.get();
            TRADE_POI.get();
        }
    }

    public static final class PoiTypeHolder {
        private final ResourceKey<PoiType> key;
        private final Supplier<PoiType> registration;
        private PoiType value;

        private PoiTypeHolder(ResourceLocation id, Supplier<PoiType> registration) {
            this.key = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id);
            this.registration = registration;
        }

        public PoiType get() {
            if (value == null) value = registration.get();
            return value;
        }

        public ResourceKey<PoiType> getKey() {
            return key;
        }
    }

}
