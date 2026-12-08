package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public final class DeferredRegister<T> {
    private final Registry<T> registry;
    private final String namespace;
    private final List<DeferredHolder<T, ? extends T>> entries = new ArrayList<>();

    @SuppressWarnings("unchecked")
    private DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registry = (Registry<T>) BuiltInRegistries.REGISTRY.getOptional(registryKey.location())
                .orElseThrow(() -> new IllegalArgumentException("Unknown built-in registry " + registryKey.location()));
        this.namespace = namespace;
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        return new DeferredRegister<>(registryKey, namespace);
    }

    public <I extends T> DeferredHolder<T, I> register(String path, Supplier<? extends I> factory) {
        DeferredHolder<T, I> holder = new DeferredHolder<>(registry, ResourceLocation.fromNamespaceAndPath(namespace, path), factory);
        entries.add(holder);
        return holder;
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return List.copyOf(entries);
    }

    public void registerAll() {
        entries.forEach(DeferredHolder::get);
    }
}
