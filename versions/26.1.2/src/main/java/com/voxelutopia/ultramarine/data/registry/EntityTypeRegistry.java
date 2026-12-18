package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.world.entity.SeatEntity;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;


public class EntityTypeRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Ultramarine.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SeatEntity>> SEAT =
            register("seat", key -> EntityType.Builder
                    .<SeatEntity>of(SeatEntity::new, MobCategory.MISC).sized(0.1f, 0.1f).build(key));
    public static final DeferredHolder<EntityType<?>, EntityType<TravellingMerchant>> TRAVELLING_MERCHANT =
            register("travelling_merchant", key -> EntityType.Builder
                    .of(TravellingMerchant::new, MobCategory.CREATURE).sized(0.6f, 2.0f).build(key));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, java.util.function.Function<ResourceKey<EntityType<?>>, EntityType<T>> factory) {
        return ENTITIES.register(name, () -> factory.apply(ResourceKey.create(Registries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(Ultramarine.MOD_ID, name))));
    }
}
