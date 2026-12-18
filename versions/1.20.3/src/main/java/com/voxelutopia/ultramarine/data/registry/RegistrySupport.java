package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Ultramarine;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

final class RegistrySupport {
    private RegistrySupport() {
    }

    static <T extends R, R> Registered<T> register(Registry<R> registry, String name, Supplier<T> factory) {
        ResourceLocation id = new ResourceLocation(Ultramarine.MOD_ID, name);
        T value = Registry.register(registry, id, factory.get());
        @SuppressWarnings("unchecked")
        ResourceKey<T> key = (ResourceKey<T>) (ResourceKey<?>) registry.getResourceKey(value).orElseThrow();
        return new Registered<>(id, value, key);
    }
}
