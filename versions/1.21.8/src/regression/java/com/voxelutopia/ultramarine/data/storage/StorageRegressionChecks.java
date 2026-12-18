package com.voxelutopia.ultramarine.data.storage;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import static com.voxelutopia.ultramarine.Assertions.require;
import com.voxelutopia.ultramarine.Assertions;

public final class StorageRegressionChecks {
    private StorageRegressionChecks() {
    }

    public static int run() {
        ItemStackHandler handler = new ItemStackHandler(1);
        Assertions.expectThrows(IndexOutOfBoundsException.class, "negative kiln slot index is rejected", () -> handler.getSlot(-1));
        Assertions.expectThrows(IndexOutOfBoundsException.class, "slot index past capacity is rejected", () -> handler.getSlot(1));

        CompoundTag inventory = new CompoundTag();
        inventory.putInt("Size", 2);
        ListTag items = new ListTag();
        HolderLookup.Provider provider = RegistryAccess.EMPTY;
        CompoundTag overflow = (CompoundTag) ItemStack.CODEC.encodeStart(
                provider.createSerializationContext(NbtOps.INSTANCE), new ItemStack(Items.DIAMOND)).result().orElseThrow();
        overflow.putInt("Slot", 1);
        items.add(overflow);
        inventory.put("Items", items);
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

        ItemStackHandler restored = new ItemStackHandler(1);
        restored.deserializeNBT(handler.serializeNBT(provider), provider);
        require(restored.getStackInSlot(0).getItem() == Items.DIAMOND
                        && restored.getStackInSlot(0).getCount() == 3,
                "inventory data round-trips through the 1.21.8 item codec");

        restored.deserializeNBT(new CompoundTag(), provider);
        require(restored.getStackInSlot(0).isEmpty(),
                "missing inventory item data restores empty slots");
        return 7;
    }

}
