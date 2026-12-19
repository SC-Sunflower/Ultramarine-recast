package com.voxelutopia.ultramarine.data.storage;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ItemHandlerHelper {
    private ItemHandlerHelper() {
    }

    public static void giveItemToPlayer(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack remainder = stack.copy();
        if (!player.getInventory().add(remainder) && !remainder.isEmpty()) {
            player.drop(remainder, false);
        }
    }

    public static ItemStack copyWithCount(ItemStack original, int count) {
        if (count <= 0 || original.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = original.copy();
        copy.setCount(count);
        return copy;
    }
}
