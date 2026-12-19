package com.voxelutopia.ultramarine.data.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityDimensions;

import com.voxelutopia.ultramarine.world.entity.SeatEntity;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import java.util.function.Supplier;

public class EntityTypeRegistry {
    public static final Registered<EntityType<SeatEntity>> SEAT =
            register("seat", () -> FabricEntityTypeBuilder
                    .<SeatEntity>create(MobCategory.MISC, SeatEntity::new)
                    .dimensions(EntityDimensions.scalable(0.1f, 0.1f)).build());
    public static final Registered<EntityType<TravellingMerchant>> TRAVELLING_MERCHANT =
            register("travelling_merchant", () -> FabricEntityTypeBuilder
                    .<TravellingMerchant>create(MobCategory.CREATURE, TravellingMerchant::new)
                    .dimensions(EntityDimensions.scalable(0.6f, 2.0f)).build());

    private static <T extends Entity> Registered<EntityType<T>> register(String name, Supplier<EntityType<T>> type) {
        return RegistrySupport.register(Registry.ENTITY_TYPE, name, type);
    }
}
