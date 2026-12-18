package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ItemIdContext {
    private static final ThreadLocal<ResourceKey<Item>> CURRENT = new ThreadLocal<>();

    private ItemIdContext() {
    }

    public static Scope enter(ResourceKey<?> key) {
        ResourceKey<Item> previous = CURRENT.get();
        ResourceKey<Item> current = key.isFor(Registries.ITEM) ? cast(key) : previous;
        if (current != null) CURRENT.set(current);
        return new Scope(previous);
    }

    public static Item.Properties properties() {
        Item.Properties properties = new Item.Properties();
        ResourceKey<Item> key = CURRENT.get();
        return key == null ? properties : properties.setId(key);
    }

    @SuppressWarnings("unchecked")
    private static ResourceKey<Item> cast(ResourceKey<?> key) {
        return (ResourceKey<Item>) key;
    }

    public static final class Scope implements AutoCloseable {
        private final ResourceKey<Item> previous;

        private Scope(ResourceKey<Item> previous) {
            this.previous = previous;
        }

        @Override
        public void close() {
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
    }
}
