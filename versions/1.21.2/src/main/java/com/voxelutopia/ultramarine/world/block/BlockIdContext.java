package com.voxelutopia.ultramarine.world.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class BlockIdContext {
    private static final ThreadLocal<ResourceKey<Block>> CURRENT = new ThreadLocal<>();

    private BlockIdContext() {
    }

    public static Scope enter(ResourceKey<?> key) {
        ResourceKey<Block> previous = CURRENT.get();
        ResourceKey<Block> current = key.isFor(Registries.BLOCK) ? cast(key) : previous;
        if (current != null) CURRENT.set(current);
        return new Scope(previous);
    }

    public static BlockBehaviour.Properties properties() {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
        ResourceKey<Block> key = CURRENT.get();
        return key == null ? properties : properties.setId(key);
    }

    @SuppressWarnings("unchecked")
    private static ResourceKey<Block> cast(ResourceKey<?> key) {
        return (ResourceKey<Block>) key;
    }

    public static final class Scope implements AutoCloseable {
        private final ResourceKey<Block> previous;

        private Scope(ResourceKey<Block> previous) {
            this.previous = previous;
        }

        @Override
        public void close() {
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
    }
}
