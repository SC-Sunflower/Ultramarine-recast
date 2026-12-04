package com.voxelutopia.ultramarine.data.storage;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.voxelutopia.ultramarine.Assertions;

public final class StorageRegressionChecks {
    private StorageRegressionChecks() {
    }

    public static int run() {
        ItemStackHandler handler = new ItemStackHandler(1);
        HolderLookup.Provider provider = RegistryAccess.EMPTY;
        CompoundTag inventory = new CompoundTag();
        ListTag items = new ListTag();
        CompoundTag overflow = (CompoundTag) new ItemStack(Items.DIAMOND).save(provider);
        overflow.putInt("Slot", 1);
        items.add(overflow);
        inventory.put("Items", items);
        handler.setStackInSlot(0, new ItemStack(Items.EMERALD, 3));
        Assertions.expectThrows(IllegalArgumentException.class, "overflow inventory data is rejected", () -> handler.deserializeNBT(inventory, provider));
        if (handler.getStackInSlot(0).getCount() != 3) {
            throw new AssertionError("invalid inventory data is rejected before existing contents are changed");
        }
        return 2;
    }
}
