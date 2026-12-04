package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.voxelutopia.ultramarine.world.entity.SeatEntity;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import java.util.function.Supplier;

public class EntityTypeRegistry {
public static final Registered<EntityType<SeatEntity>> SEAT =
            register("seat", () -> EntityType.Builder
                    .<SeatEntity>of(SeatEntity::new, MobCategory.MISC).sized(0.1f, 0.1f).build("seat"));
    public static final Registered<EntityType<TravellingMerchant>> TRAVELLING_MERCHANT =
            register("travelling_merchant", () -> EntityType.Builder
                    .of(TravellingMerchant::new, MobCategory.CREATURE).sized(0.6f, 2.0f).build("travelling_merchant"));

    private static <T extends Entity> Registered<EntityType<T>> register(String name, Supplier<EntityType<T>> type) {
        return RegistrySupport.register(BuiltInRegistries.ENTITY_TYPE, name, type);
    }
}
