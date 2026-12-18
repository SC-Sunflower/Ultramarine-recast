package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

public final class BlockRegistrationContext {
    private static final ThreadLocal<ResourceKey<Block>> CURRENT_BLOCK_KEY = new ThreadLocal<>();
    private static final ThreadLocal<ResourceKey<Item>> CURRENT_ITEM_KEY = new ThreadLocal<>();

    private BlockRegistrationContext() {
    }

    static void enter(ResourceKey<Block> key) {
        CURRENT_BLOCK_KEY.set(key);
    }

    static void exit() {
        CURRENT_BLOCK_KEY.remove();
    }

    static void enterItem(ResourceKey<Item> key) {
        CURRENT_ITEM_KEY.set(key);
    }

    static void exitItem() {
        CURRENT_ITEM_KEY.remove();
    }

    public static ResourceKey<Block> currentKey() {
        return CURRENT_BLOCK_KEY.get();
    }

    public static ResourceKey<Item> currentItemKey() {
        return CURRENT_ITEM_KEY.get();
    }
}
