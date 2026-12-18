package com.voxelutopia.ultramarine.data.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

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
            boolean blockEntry = registry.key().equals(Registries.BLOCK);
            boolean itemEntry = registry.key().equals(Registries.ITEM);
            ResourceKey<Block> previousBlockKey = blockEntry
                    ? BlockRegistrationContext.enter(ResourceKey.create(Registries.BLOCK, id))
                    : null;
            ResourceKey<Item> previousItemKey = itemEntry
                    ? BlockRegistrationContext.enterItem(ResourceKey.create(Registries.ITEM, id))
                    : null;
            try {
                value = factory.get();
            } finally {
                if (blockEntry) {
                    BlockRegistrationContext.exit(previousBlockKey);
                }
                if (itemEntry) {
                    BlockRegistrationContext.exitItem(previousItemKey);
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
