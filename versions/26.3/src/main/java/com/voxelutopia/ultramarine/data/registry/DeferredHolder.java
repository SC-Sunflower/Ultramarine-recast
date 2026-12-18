package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.world.block.BlockConstruction;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;

public final class DeferredHolder<R, T> implements Supplier<T> {
    private final Registry<R> registry;
    private final Identifier id;
    private final Supplier<? extends T> factory;
    private T value;

    DeferredHolder(Registry<R> registry, Identifier id, Supplier<? extends T> factory) {
        this.registry = registry;
        this.id = id;
        this.factory = factory;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get() {
        if (value == null) {
            value = registry == BuiltInRegistries.BLOCK
                    ? (T) BlockConstruction.create(id.getPath(), () -> (Block) factory.get())
                    : factory.get();
            Registry.register(registry, id, (R) value);
        }
        return value;
    }

    public Identifier getId() {
        return id;
    }

    public ResourceKey<R> getKey() {
        return ResourceKey.create(registry.key(), id);
    }
}
