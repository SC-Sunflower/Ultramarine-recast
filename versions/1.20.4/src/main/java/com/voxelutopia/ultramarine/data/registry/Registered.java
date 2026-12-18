package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public record Registered<T>(ResourceLocation id, T value, ResourceKey<T> key) implements java.util.function.Supplier<T> {
    @Override
    public T get() {
        return value;
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceKey<T> getKey() {
        return key;
    }

}
