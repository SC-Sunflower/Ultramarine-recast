package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import com.voxelutopia.ultramarine.world.block.BlockIdContext;

import java.util.function.Supplier;

public final class DeferredHolder<R, T> implements Supplier<T> {
    private final Registry<R> registry;
    private final ResourceLocation id;
    private final Supplier<? extends T> factory;
    private T value;

    DeferredHolder(Registry<R> registry, ResourceLocation id, Supplier<? extends T> factory) {
        this.registry = registry;
        this.id = id;
        this.factory = factory;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get() {
        if (value == null) {
            try (BlockIdContext.Scope ignoredBlockId = BlockIdContext.enter(this.getKey());
                 ItemIdContext.Scope ignoredItemId = ItemIdContext.enter(this.getKey())) {
                value = factory.get();
            }
            Registry.register(registry, id, (R) value);
        }
        return value;
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceKey<R> getKey() {
        return ResourceKey.create(registry.key(), id);
    }
}
