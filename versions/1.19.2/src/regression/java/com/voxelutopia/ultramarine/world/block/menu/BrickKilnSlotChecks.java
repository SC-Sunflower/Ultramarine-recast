package com.voxelutopia.ultramarine.world.block.menu;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class BrickKilnSlotChecks {
    public static void run() {
        var slots = BrickKilnMenu.clientSlots();
        var inventory = slots.get(0).container;
        require(inventory.getContainerSize() == 4, "Kiln client inventory size");
        for (int i = 0; i < 4; i++) {
            var slot = slots.get(i);
            var stack = new ItemStack(i == 2 ? Items.COAL : Items.CLAY_BALL, 3);
            if (i == 3) {
                require(!slot.mayPlace(stack), "Output must reject manual insertion");
                slot.set(stack);
            } else {
                require(slot.safeInsert(stack).isEmpty(), "Kiln insertion failed");
            }
            require(slot.hasItem() && inventory.getItem(i) == slot.getItem(), "Kiln slot and inventory disagree");
            require(slot.remove(1).getCount() == 1 && inventory.getItem(i).getCount() == 2, "Partial removal failed");
            slot.set(ItemStack.EMPTY);
            require(!slot.hasItem() && inventory.getItem(i).isEmpty(), "Stale kiln stack");
        }
    }
}
