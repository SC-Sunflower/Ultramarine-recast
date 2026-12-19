package com.voxelutopia.ultramarine.data.storage;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

public class SlotItemHandler extends Slot {
    private static final Container EMPTY_INVENTORY = new Container() {
        @Override
        public int getContainerSize() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @NotNull
        @Override
        public ItemStack getItem(int index) {
            return ItemStack.EMPTY;
        }

        @NotNull
        @Override
        public ItemStack removeItem(int index, int count) {
            return ItemStack.EMPTY;
        }

        @NotNull
        @Override
        public ItemStack removeItemNoUpdate(int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public void setItem(int index, @NotNull ItemStack stack) {
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(@NotNull Player player) {
            return false;
        }

        @Override
        public void clearContent() {
        }
    };
    private final SlottedStackStorage storage;
    private final int index;

    public SlotItemHandler(SlottedStackStorage storage, int index, int xPosition, int yPosition, Slot.Section section) {
        super(EMPTY_INVENTORY, index, xPosition, yPosition, section);
        this.storage = storage;
        this.index = index;
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return !stack.isEmpty() && this.storage.isItemValid(this.index, ItemVariant.of(stack), stack.getCount());
    }

    @NotNull
    @Override
    public ItemStack getItem() {
        return this.storage.getStackInSlot(this.index);
    }

    @Override
    public void set(@NotNull ItemStack stack) {
        this.storage.setStackInSlot(this.index, stack);
        this.setChanged();
    }

    @Override
    public void setChanged() {
        // Vanilla merges stacks in place and can notify the slot without calling set().
        if (this.storage instanceof BlockEntity blockEntity) {
            blockEntity.setChanged();
        } else if (this.storage instanceof ItemStackHandler handler) {
            handler.onContentsChanged(this.index);
        }
    }

    @Override
    public int getMaxStackSize() {
        return this.storage.getSlotLimit(this.index);
    }

    @Override
    public int getMaxStackSize(@NotNull ItemStack stack) {
        return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
    }

    @Override
    public boolean mayPickup(@NotNull Player player) {
        return !this.storage.getStackInSlot(this.index).isEmpty();
    }

    @NotNull
    @Override
    public ItemStack remove(int amount) {
        ItemStack held = this.storage.getStackInSlot(this.index).copy();
        ItemStack removed = held.split(amount);
        this.storage.setStackInSlot(this.index, held);
        return removed;
    }

    public SlottedStackStorage getItemHandler() {
        return this.storage;
    }

    public int getSlotIndex() {
        return this.index;
    }
}
