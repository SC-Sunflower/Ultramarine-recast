package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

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
            boolean isBlock = registry.key().equals(Registries.BLOCK);
            boolean isItem = registry.key().equals(Registries.ITEM);
            if (isBlock) {
                BlockRegistrationContext.enter(ResourceKey.create(Registries.BLOCK, id));
            }
            if (isItem) {
                BlockRegistrationContext.enterItem(ResourceKey.create(Registries.ITEM, id));
            }
            try {
                value = factory.get();
            } finally {
                if (isBlock) {
                    BlockRegistrationContext.exit();
                }
                if (isItem) {
                    BlockRegistrationContext.exitItem();
                }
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
