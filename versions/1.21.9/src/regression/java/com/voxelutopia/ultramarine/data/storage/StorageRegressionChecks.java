package com.voxelutopia.ultramarine.data.storage;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import static com.voxelutopia.ultramarine.Assertions.require;
import com.voxelutopia.ultramarine.Assertions;

public final class StorageRegressionChecks {
    private StorageRegressionChecks() {
    }

    public static int run() {
        ItemStackHandler handler = new ItemStackHandler(1);
        Assertions.expectThrows(IndexOutOfBoundsException.class, "negative kiln slot index is rejected", () -> handler.getSlot(-1));
        Assertions.expectThrows(IndexOutOfBoundsException.class, "slot index past capacity is rejected", () -> handler.getSlot(1));

        HolderLookup.Provider provider = RegistryAccess.EMPTY;
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        output.putInt("Size", 2);
        ValueOutput overflow = output.childrenList("Items").addChild();
        overflow.putInt("Slot", 1);
        overflow.store(ItemStack.MAP_CODEC, new ItemStack(Items.DIAMOND));
        CompoundTag inventory = output.buildResult();
        handler.setStackInSlot(0, new ItemStack(Items.EMERALD, 3));
        Assertions.expectThrows(IllegalArgumentException.class, "overflow inventory data is rejected", () -> handler.deserializeNBT(inventory, provider));
        require(handler.getStackInSlot(0).getCount() == 3,
                "invalid inventory data is rejected before existing contents are changed");

        SlotItemHandler menuSlot = new SlotItemHandler(handler, 0, 0, 0);
        menuSlot.set(new ItemStack(Items.DIAMOND, 5));
        require(menuSlot.getItem().getCount() == 5, "menu slot writes directly into its backing storage");
        ItemStack removed = menuSlot.remove(2);
        require(removed.getCount() == 2 && menuSlot.getItem().getCount() == 3,
                "menu slot extraction conserves the remaining stack");
        return 5;
    }

}
