package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

public final class BlockRegistrationContext {
    private static final ThreadLocal<ResourceKey<Block>> CURRENT = new ThreadLocal<>();
    private static final ThreadLocal<ResourceKey<Item>> CURRENT_ITEM = new ThreadLocal<>();

    private BlockRegistrationContext() {
    }

    public static ResourceKey<Block> currentKey() {
        return CURRENT.get();
    }

    public static ResourceKey<Item> currentItemKey() {
        return CURRENT_ITEM.get();
    }

    static ResourceKey<Block> enter(ResourceKey<Block> key) {
        ResourceKey<Block> previous = CURRENT.get();
        CURRENT.set(key);
        return previous;
    }

    static void exit(ResourceKey<Block> previous) {
        if (previous == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(previous);
        }
    }

    static ResourceKey<Item> enterItem(ResourceKey<Item> key) {
        ResourceKey<Item> previous = CURRENT_ITEM.get();
        CURRENT_ITEM.set(key);
        return previous;
    }

    static void exitItem(ResourceKey<Item> previous) {
        if (previous == null) {
            CURRENT_ITEM.remove();
        } else {
            CURRENT_ITEM.set(previous);
        }
    }
}
